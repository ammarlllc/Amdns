package com.lunaparty.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lunaparty.shared.data.AppRuntimeConfig
import com.lunaparty.shared.data.LunaConstants
import com.lunaparty.shared.ui.components.PastelCreamBackground
import com.lunaparty.shared.ui.components.rememberGoogleAccountPickerLauncher
import com.lunaparty.shared.ui.theme.CardBorderPink
import com.lunaparty.shared.ui.theme.CardWhite
import com.lunaparty.shared.ui.theme.LunaPartyTheme
import com.lunaparty.shared.ui.theme.RosePrimary
import com.lunaparty.shared.ui.theme.RoyalPurple
import com.lunaparty.shared.ui.theme.TextBerry
import com.lunaparty.shared.ui.theme.TextMutedPlum
import com.lunaparty.shared.viewmodel.LunaViewModel
import com.lunaparty.shared.viewmodel.LunaViewModelFactory
import kotlinx.coroutines.delay

class AdminMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val runtimeConfig = AppRuntimeConfig(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseAnonKey = BuildConfig.SUPABASE_ANON_KEY,
            googleWebClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID,
            agoraAppId = BuildConfig.AGORA_APP_ID
        )
        setContent {
            LunaPartyTheme {
                val vm: LunaViewModel = viewModel(
                    factory = LunaViewModelFactory(
                        context = applicationContext,
                        runtimeConfig = runtimeConfig,
                        isAdminAppMode = true
                    )
                )
                LunaAdminRoot(viewModel = vm)
            }
        }
    }
}

@Composable
private fun LunaAdminRoot(viewModel: LunaViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUserState.collectAsStateWithLifecycle()
    val isLoading by viewModel.isAuthLoading.collectAsStateWithLifecycle()
    val isSigningIn by viewModel.isSigningIn.collectAsStateWithLifecycle()
    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()

    val launchGoogleAccountPicker = rememberGoogleAccountPickerLauncher(
        onAccountPicked = { email -> viewModel.completeSystemGoogleAccountSignIn(email) },
        onPickerUnavailableOrCancelled = { msg -> if (!msg.isNullOrBlank()) viewModel.emitMessage(msg) }
    )

    val paymentSettings by viewModel.paymentSettingsState.collectAsStateWithLifecycle()
    val users by viewModel.usersState.collectAsStateWithLifecycle()
    val moments by viewModel.momentsState.collectAsStateWithLifecycle()
    val packages by viewModel.coinPackagesState.collectAsStateWithLifecycle()
    val resellers by viewModel.resellersState.collectAsStateWithLifecycle()
    val voicePacks by viewModel.voicePacksState.collectAsStateWithLifecycle()
    val topUps by viewModel.topUpRequestsState.collectAsStateWithLifecycle()
    val withdrawals by viewModel.withdrawalsState.collectAsStateWithLifecycle()
    val logs by viewModel.verificationLogsState.collectAsStateWithLifecycle()

    LaunchedEffect(uiMessage) {
        if (!uiMessage.isNullOrBlank()) {
            delay(3600L)
            viewModel.emitMessage(null)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLoading) {
            PastelCreamBackground {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = RoyalPurple)
                }
            }
        } else if (currentUser == null) {
            AdminLoginScreen(
                isSigningIn = isSigningIn,
                onGoogleSignIn = {
                    viewModel.signInWithGoogle(context) { launchGoogleAccountPicker() }
                },
                onEmailSignIn = { email, pass ->
                    viewModel.signInWithEmail(email, pass, "AMMAR H4CK3R", isSignUp = false)
                }
            )
        } else {
            AdminControlScreen(
                adminProfile = currentUser!!,
                paymentSettings = paymentSettings,
                users = users,
                moments = moments,
                packages = packages,
                resellers = resellers,
                voicePacks = voicePacks,
                topUps = topUps,
                withdrawals = withdrawals,
                verificationLogs = logs,
                isCloudConnected = viewModel.repository.isCloudConnected,
                onSavePaymentSettings = { iban, sadaPay, holder, notice ->
                    viewModel.adminUpdatePaymentSettings(iban, sadaPay, holder, notice)
                },
                onSavePackage = { pkg -> viewModel.adminSaveCoinPackage(pkg) },
                onDeletePackage = { id -> viewModel.adminDeleteCoinPackage(id) },
                onApproveTopUp = { req, ok -> viewModel.adminApproveTopUp(req, ok) },
                onUpdateWithdrawal = { wd, st -> viewModel.adminUpdateWithdrawal(wd, st) },
                onBanUser = { u, ban -> viewModel.adminBanUser(u, ban) },
                onAdjustWallet = { u, c, d -> viewModel.adminAdjustWallet(u, c, d) },
                onUpdatePrivileges = { u, vip, badge, frame, bgs, url ->
                    viewModel.adminUpdatePrivileges(u, vip, badge, frame, bgs, url)
                },
                onDeleteMoment = { id -> viewModel.adminDeleteMoment(id) },
                onSaveReseller = { res -> viewModel.adminSaveReseller(res) },
                onDeleteReseller = { id -> viewModel.adminDeleteReseller(id) },
                onSaveVoicePack = { pack -> viewModel.adminSaveVoicePack(pack) },
                onPreviewVoicePack = { pack -> viewModel.voicePackPlayer.playVoicePack(pack) },
                onSignOut = { viewModel.signOut() }
            )
        }

        AnimatedVisibility(
            visible = !uiMessage.isNullOrBlank(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Surface(color = TextBerry, shape = RoundedCornerShape(50), shadowElevation = 6.dp) {
                Text(
                    text = uiMessage.orEmpty(),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun AdminLoginScreen(
    isSigningIn: Boolean,
    onGoogleSignIn: () -> Unit,
    onEmailSignIn: (email: String, password: String) -> Unit
) {
    var email by remember { mutableStateOf(LunaConstants.ADMIN_EMAIL) }
    var password by remember { mutableStateOf("") }

    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .border(1.5.dp, CardBorderPink, RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(54.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("LunaAdmin", style = MaterialTheme.typography.headlineMedium.copy(color = TextBerry, fontWeight = FontWeight.ExtraBold))
                    Text(
                        text = "Standalone Admin Console • No gender restrictions • Live IBAN, SadaPay, Resellers, Users & MP3 Voice Controls",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))

                    Button(
                        onClick = onGoogleSignIn,
                        enabled = !isSigningIn,
                        colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        } else {
                            Text("Continue with Google", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = CardBorderPink)
                        Text("  ADMIN ACCOUNT  ", fontSize = 11.sp, color = TextMutedPlum, fontWeight = FontWeight.Bold)
                        HorizontalDivider(modifier = Modifier.weight(1f), color = CardBorderPink)
                    }
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Admin Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_email_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_password_input")
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { onEmailSignIn(email, password) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_sign_in_button")
                    ) {
                        Text("Enter Admin Console", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
