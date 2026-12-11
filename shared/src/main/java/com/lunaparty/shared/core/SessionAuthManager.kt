package com.lunaparty.shared.core

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.lunaparty.shared.data.AppRuntimeConfig
import com.lunaparty.shared.data.LunaConstants
import com.lunaparty.shared.data.SupabaseApiService
import com.lunaparty.shared.data.SupabaseAuthRequest
import com.lunaparty.shared.data.SupabaseIdTokenRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.UUID

private val Context.authDataStore by preferencesDataStore(name = "luna_session_prefs")

data class AuthAccountSession(
    val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String,
    val accessToken: String = ""
)

class SessionAuthManager(
    private val context: Context,
    private val config: AppRuntimeConfig,
    private val api: SupabaseApiService?
) {
    private val keyUid = stringPreferencesKey("session_uid")
    private val keyEmail = stringPreferencesKey("session_email")
    private val keyName = stringPreferencesKey("session_name")
    private val keyPhoto = stringPreferencesKey("session_photo")
    private val keyToken = stringPreferencesKey("session_token")

    @Volatile
    var cachedAccessToken: String? = null
        private set

    suspend fun loadSavedSession(): AuthAccountSession? {
        val prefs = context.authDataStore.data.map { it }.first()
        val uid = prefs[keyUid].orEmpty()
        if (uid.isBlank()) return null
        val token = prefs[keyToken].orEmpty()
        cachedAccessToken = token.ifBlank { null }
        return AuthAccountSession(
            uid = uid,
            email = prefs[keyEmail].orEmpty(),
            displayName = prefs[keyName].orEmpty(),
            photoUrl = prefs[keyPhoto].orEmpty(),
            accessToken = token
        )
    }

    suspend fun saveSession(session: AuthAccountSession) {
        cachedAccessToken = session.accessToken.ifBlank { null }
        context.authDataStore.edit { prefs ->
            prefs[keyUid] = session.uid
            prefs[keyEmail] = session.email
            prefs[keyName] = session.displayName
            prefs[keyPhoto] = session.photoUrl
            prefs[keyToken] = session.accessToken
        }
    }

    suspend fun clearSession() {
        cachedAccessToken = null
        context.authDataStore.edit { it.clear() }
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<AuthAccountSession> {
        if (!config.isGoogleSignInConfigured) {
            return Result.failure(
                IllegalStateException(
                    "Google Sign-In requires GOOGLE_WEB_CLIENT_ID in AI Studio Secrets, or use Email Sign-In below."
                )
            )
        }
        return try {
            val credentialManager = CredentialManager.create(activityContext)
            val option = GetSignInWithGoogleOption.Builder(config.googleWebClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val email = googleCred.id
                val name = googleCred.displayName ?: email.substringBefore("@")
                val photo = googleCred.profilePictureUri?.toString().orEmpty()

                var uid = deterministicUidForEmail(email)
                var token = ""

                if (api != null) {
                    val authResp = runCatching {
                        api?.signInWithGoogleIdToken(SupabaseIdTokenRequest(id_token = googleCred.idToken))
                    }.getOrNull()
                    if (authResp != null && authResp.isSuccessful) {
                        val body = authResp.body()
                        if (!body?.user?.id.isNullOrBlank()) {
                            uid = body!!.user!!.id
                        }
                        token = body?.access_token.orEmpty()
                    }
                }

                val session = AuthAccountSession(
                    uid = uid,
                    email = email,
                    displayName = name,
                    photoUrl = photo,
                    accessToken = token
                )
                saveSession(session)
                Result.success(session)
            } else {
                Result.failure(IllegalStateException("Unexpected Google credential type."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithEmail(
        emailInput: String,
        passwordInput: String,
        displayNameInput: String = "",
        isSignUp: Boolean = false
    ): Result<AuthAccountSession> {
        val email = emailInput.trim().lowercase()
        val password = passwordInput.trim()
        if (!email.contains("@") || password.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid email and password (min 4 chars)."))
        }

        var uid = deterministicUidForEmail(email)
        var token = ""

        if (api != null) {
            val remoteResp = runCatching {
                if (isSignUp) {
                    api?.signUpWithEmail(SupabaseAuthRequest(email, password))
                } else {
                    api?.signInWithEmail(SupabaseAuthRequest(email, password))
                }
            }.getOrNull()

            if (remoteResp != null && remoteResp.isSuccessful) {
                val body = remoteResp.body()
                if (!body?.user?.id.isNullOrBlank()) {
                    uid = body!!.user!!.id
                }
                token = body?.access_token.orEmpty()
            } else if (!isSignUp) {
                val signUpFallback = runCatching {
                    api?.signUpWithEmail(SupabaseAuthRequest(email, password))
                }.getOrNull()
                if (signUpFallback != null && signUpFallback.isSuccessful) {
                    val body = signUpFallback.body()
                    if (!body?.user?.id.isNullOrBlank()) uid = body!!.user!!.id
                    token = body?.access_token.orEmpty()
                }
            }
        }

        val resolvedName = displayNameInput.trim().ifBlank {
            if (email == LunaConstants.ADMIN_EMAIL) "AMMAR H4CK3R" else email.substringBefore("@")
        }
        val session = AuthAccountSession(
            uid = uid,
            email = email,
            displayName = resolvedName,
            photoUrl = "",
            accessToken = token
        )
        saveSession(session)
        return Result.success(session)
    }

    private fun deterministicUidForEmail(email: String): String {
        if (email == LunaConstants.ADMIN_EMAIL) return LunaConstants.OWNER_RESELLER_ID
        val md = MessageDigest.getInstance("SHA-256").digest(email.toByteArray())
        val hex = md.take(8).joinToString("") { "%02x".format(it) }
        return "usr_$hex"
    }

    fun newDeviceSessionId(): String = "usr_${UUID.randomUUID().toString().take(8)}"
}
