package com.lunaparty.shared.viewmodel

import android.app.Activity
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lunaparty.shared.core.AntiSpamFilter
import com.lunaparty.shared.core.AuthAccountSession
import com.lunaparty.shared.core.BillingUiState
import com.lunaparty.shared.core.GooglePlayBillingManager
import com.lunaparty.shared.core.GoogleSignInAttempt
import com.lunaparty.shared.core.LiveMicAudioEngine
import com.lunaparty.shared.core.MediaStorageHelper
import com.lunaparty.shared.core.SessionAuthManager
import com.lunaparty.shared.core.VoiceGenderVerifier
import com.lunaparty.shared.core.VoicePackAudioManager
import com.lunaparty.shared.core.VoiceVerificationResult
import com.lunaparty.shared.data.Agency
import com.lunaparty.shared.data.AppRuntimeConfig
import com.lunaparty.shared.data.CoinPackage
import com.lunaparty.shared.data.Conversation
import com.lunaparty.shared.data.GiftCatalogItem
import com.lunaparty.shared.data.LunaConstants
import com.lunaparty.shared.data.LunaRepository
import com.lunaparty.shared.data.LunaRoomDatabase
import com.lunaparty.shared.data.MomentComment
import com.lunaparty.shared.data.MomentPost
import com.lunaparty.shared.data.PaymentSettings
import com.lunaparty.shared.data.PrivateMessage
import com.lunaparty.shared.data.ProfileVisitor
import com.lunaparty.shared.data.Reseller
import com.lunaparty.shared.data.RoomMessage
import com.lunaparty.shared.data.RoomSeat
import com.lunaparty.shared.data.SupabaseClientFactory
import com.lunaparty.shared.data.TopUpRequest
import com.lunaparty.shared.data.UserMatch
import com.lunaparty.shared.data.UserProfile
import com.lunaparty.shared.data.VerificationLog
import com.lunaparty.shared.data.VoicePack
import com.lunaparty.shared.data.VoiceRoom
import com.lunaparty.shared.data.WithdrawalRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface AuthGateState {
    data object Loading : AuthGateState
    data object Unauthenticated : AuthGateState
    data class OnboardingRequired(val session: AuthAccountSession) : AuthGateState
    data class Banned(val profile: UserProfile) : AuthGateState
    data class Authenticated(val profile: UserProfile) : AuthGateState
}

@OptIn(ExperimentalCoroutinesApi::class)
class LunaViewModel(
    private val appContext: Context,
    val runtimeConfig: AppRuntimeConfig,
    private val isAdminAppMode: Boolean
) : ViewModel() {

    private lateinit var authManager: SessionAuthManager
    private val db = LunaRoomDatabase.getInstance(appContext)
    private val api = SupabaseClientFactory.create(runtimeConfig) {
        if (::authManager.isInitialized) authManager.cachedAccessToken else null
    }
    val repository = LunaRepository(db, api)

    init {
        authManager = SessionAuthManager(appContext, runtimeConfig, api)
    }

    val voicePackPlayer = VoicePackAudioManager(appContext)
    val liveMicEngine = LiveMicAudioEngine()

    private var pendingGooglePackage: CoinPackage? = null
    val billingManager = GooglePlayBillingManager(appContext) { productId, token ->
        viewModelScope.launch {
            val user = currentUserState.value ?: return@launch
            val pkg = coinPackagesState.value.firstOrNull { it.googleProductId == productId }
                ?: pendingGooglePackage
            if (pkg != null) {
                repository.completeGooglePlayCoinTopUp(user, pkg, token)
                emitMessage("Credited ${pkg.coins} Coins via Google Play!")
            }
        }
    }

    val billingState: StateFlow<BillingUiState> = billingManager.state

    private val _sessionUid = MutableStateFlow<String?>(null)
    private val _pendingSession = MutableStateFlow<AuthAccountSession?>(null)
    private val _isAuthLoading = MutableStateFlow(true)
    private val _isSigningIn = MutableStateFlow(false)
    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    private val _voiceVerificationState = MutableStateFlow<VoiceVerificationResult?>(null)
    val voiceVerificationState: StateFlow<VoiceVerificationResult?> = _voiceVerificationState.asStateFlow()

    private val _isRecordingVoice = MutableStateFlow(false)
    val isRecordingVoice: StateFlow<Boolean> = _isRecordingVoice.asStateFlow()

    private val _activeRoomId = MutableStateFlow<String?>(null)
    private val _activeConversationId = MutableStateFlow<String?>(null)
    private val _activeMomentIdForComments = MutableStateFlow<String?>(null)

    val paymentSettingsState: StateFlow<PaymentSettings> = repository.observePaymentSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PaymentSettings())

    val currentUserState: StateFlow<UserProfile?> = _sessionUid
        .flatMapLatest { uid -> if (uid.isNullOrBlank()) flowOf(null) else repository.observeUser(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val usersState: StateFlow<List<UserProfile>> = repository.observeUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val momentsState: StateFlow<List<MomentPost>> = repository.observeMoments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeMomentCommentsState: StateFlow<List<MomentComment>> = _activeMomentIdForComments
        .flatMapLatest { id -> if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeMomentComments(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val roomsState: StateFlow<List<VoiceRoom>> = repository.observeRooms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeRoomState: StateFlow<VoiceRoom?> = _activeRoomId
        .flatMapLatest { id -> if (id.isNullOrBlank()) flowOf(null) else repository.observeRoom(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeRoomSeatsState: StateFlow<List<RoomSeat>> = _activeRoomId
        .flatMapLatest { id -> if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeRoomSeats(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeRoomMessagesState: StateFlow<List<RoomMessage>> = _activeRoomId
        .flatMapLatest { id -> if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeRoomMessages(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val conversationsState: StateFlow<List<Conversation>> = _sessionUid
        .flatMapLatest { uid -> if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeConversations(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeConversationMessagesState: StateFlow<List<PrivateMessage>> = _activeConversationId
        .flatMapLatest { id -> if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observePrivateMessages(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matchesState: StateFlow<List<UserMatch>> = _sessionUid
        .flatMapLatest { uid -> if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeMatches(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val coinPackagesState: StateFlow<List<CoinPackage>> = repository.observeCoinPackages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val resellersState: StateFlow<List<Reseller>> = repository.observeResellers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topUpRequestsState: StateFlow<List<TopUpRequest>> = repository.observeTopUpRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val agenciesState: StateFlow<List<Agency>> = repository.observeAgencies()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val withdrawalsState: StateFlow<List<WithdrawalRequest>> = repository.observeWithdrawals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val voicePacksState: StateFlow<List<VoicePack>> = repository.observeVoicePacks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val verificationLogsState: StateFlow<List<VerificationLog>> = repository.observeVerificationLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visitorsState: StateFlow<List<ProfileVisitor>> = _sessionUid
        .flatMapLatest { uid -> if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeVisitors(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var syncJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureOperationalCatalogSeeded()
            repository.syncFromCloud(null)
            billingManager.startConnection(LunaConstants.DEFAULT_COIN_PACKAGES)

            val saved = authManager.loadSavedSession()
            if (saved != null) {
                handleSignedInSession(saved)
            }
            _isAuthLoading.value = false
        }

        if (repository.isCloudConnected) {
            syncJob = viewModelScope.launch {
                while (isActive) {
                    delay(4500L)
                    repository.syncFromCloud(_sessionUid.value)
                    _activeRoomId.value?.let { repository.syncRoomDetails(it) }
                    _activeConversationId.value?.let { repository.syncConversationMessages(it) }
                }
            }
        }
    }

    fun computeAuthGateState(user: UserProfile?, pending: AuthAccountSession?, loading: Boolean): AuthGateState {
        if (loading) return AuthGateState.Loading
        if (user != null) {
            return if (user.banned) AuthGateState.Banned(user) else AuthGateState.Authenticated(user)
        }
        if (pending != null) return AuthGateState.OnboardingRequired(pending)
        return AuthGateState.Unauthenticated
    }

    val isAuthLoading: StateFlow<Boolean> = _isAuthLoading.asStateFlow()
    val isSigningIn: StateFlow<Boolean> = _isSigningIn.asStateFlow()
    val pendingSessionState: StateFlow<AuthAccountSession?> = _pendingSession.asStateFlow()

    fun emitMessage(msg: String?) {
        _uiMessage.value = msg
    }

    fun signInWithGoogle(
        activityContext: Context,
        onNeedsSystemGooglePicker: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSigningIn.value = true
            when (val attempt = authManager.attemptGoogleSignIn(activityContext)) {
                is GoogleSignInAttempt.Success -> {
                    handleSignedInSession(attempt.session)
                }
                GoogleSignInAttempt.NeedsSystemAccountPicker -> {
                    onNeedsSystemGooglePicker()
                }
                is GoogleSignInAttempt.Failed -> {
                    emitMessage(attempt.message)
                }
            }
            _isSigningIn.value = false
        }
    }

    fun completeSystemGoogleAccountSignIn(accountEmail: String) {
        viewModelScope.launch {
            _isSigningIn.value = true
            val res = authManager.completeGoogleAccountFromSystemPicker(accountEmail)
            res.onSuccess { session ->
                handleSignedInSession(session)
            }.onFailure { err ->
                emitMessage(err.message ?: "Google Sign-In failed.")
            }
            _isSigningIn.value = false
        }
    }

    fun signInWithEmail(email: String, password: String, displayName: String, isSignUp: Boolean) {
        viewModelScope.launch {
            _isSigningIn.value = true
            val res = authManager.signInWithEmail(email, password, displayName, isSignUp)
            res.onSuccess { session ->
                handleSignedInSession(session)
            }.onFailure { err ->
                emitMessage(err.message ?: "Sign-In failed.")
            }
            _isSigningIn.value = false
        }
    }

    private suspend fun handleSignedInSession(session: AuthAccountSession) {
        repository.syncFromCloud(session.uid)
        val existing = repository.getUser(session.uid)
        if (existing != null) {
            _sessionUid.value = existing.userId
            _pendingSession.value = null
        } else if (isAdminAppMode) {
            // Standalone Admin App has NO gender restriction or voice verification barrier
            val adminProfile = UserProfile(
                id = session.uid,
                userId = session.uid,
                displayName = session.displayName.ifBlank { LunaConstants.OWNER_RESELLER_NAME },
                avatarUrl = session.photoUrl,
                gender = "ADMIN",
                age = 24L,
                bio = "Platform Administrator & Official Reseller",
                vipLevel = 10L,
                activeBadge = "OFFICIAL",
                badges = listOf("OFFICIAL", "CREATOR", "RESELLER", "VIP"),
                animatedAvatarFrame = "ROYAL_AURA",
                unlockedRoomBackgrounds = LunaConstants.ROOM_BACKGROUNDS,
                voiceVerified = true,
                coins = 50000L
            )
            repository.saveUserProfile(adminProfile)
            _sessionUid.value = adminProfile.userId
            _pendingSession.value = null
        } else {
            _pendingSession.value = session
            _sessionUid.value = null
        }
    }

    fun runVoiceGenderVerification(selectedGender: String) {
        val pending = _pendingSession.value ?: return
        viewModelScope.launch {
            _isRecordingVoice.value = true
            _voiceVerificationState.value = null
            val result = VoiceGenderVerifier.recordAndVerify(selectedGender)
            _voiceVerificationState.value = result
            _isRecordingVoice.value = false

            repository.recordVerificationLog(
                VerificationLog(
                    userId = pending.uid,
                    userName = pending.displayName,
                    selectedGender = selectedGender,
                    detectedGender = result.detectedGender,
                    estimatedPitchHz = result.estimatedPitchHz,
                    aiSummary = result.aiSummary,
                    passed = result.passed
                )
            )
        }
    }

    fun finalizeUserOnboarding(
        displayName: String,
        selectedGender: String,
        age: Long,
        bio: String
    ) {
        val pending = _pendingSession.value ?: return
        val verif = _voiceVerificationState.value
        if (verif == null || !verif.passed) {
            emitMessage("Please complete live voice gender verification matching $selectedGender first.")
            return
        }
        viewModelScope.launch {
            val profile = UserProfile(
                id = pending.uid,
                userId = pending.uid,
                displayName = displayName.trim().ifBlank { pending.displayName },
                avatarUrl = pending.photoUrl,
                gender = selectedGender.uppercase(),
                age = age.coerceIn(18L, 80L),
                bio = bio.trim().ifBlank { "Hey! Join me on LunaParty." },
                vipLevel = 1L,
                voiceVerified = true,
                coins = 300L
            )
            repository.saveUserProfile(profile)
            _sessionUid.value = profile.userId
            _pendingSession.value = null
            _voiceVerificationState.value = null
        }
    }

    fun signOut() {
        viewModelScope.launch {
            liveMicEngine.stopMicCapture()
            voicePackPlayer.stop()
            authManager.clearSession()
            _sessionUid.value = null
            _pendingSession.value = null
            _activeRoomId.value = null
            _activeConversationId.value = null
            _voiceVerificationState.value = null
        }
    }

    // Discovery & Profiles
    fun persistPickedMedia(uri: Uri, prefix: String = "media"): Pair<String, String> =
        MediaStorageHelper.persistPickedMedia(appContext, uri, prefix)

    fun updateMyProfile(displayName: String, bio: String, avatarUrl: String, age: Long) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            repository.saveUserProfile(
                me.copy(
                    displayName = displayName.trim().ifBlank { me.displayName },
                    bio = bio.trim(),
                    avatarUrl = avatarUrl.trim(),
                    age = age.coerceIn(18L, 80L)
                )
            )
            emitMessage("Profile updated.")
        }
    }

    fun updateFullProfile(updatedProfile: UserProfile) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            repository.saveUserProfile(
                me.copy(
                    displayName = updatedProfile.displayName.trim().ifBlank { me.displayName },
                    age = updatedProfile.age.coerceIn(18L, 80L),
                    bio = updatedProfile.bio.trim(),
                    avatarUrl = updatedProfile.avatarUrl.trim(),
                    coverPhotos = updatedProfile.coverPhotos,
                    privateAlbum = updatedProfile.privateAlbum,
                    profileTags = updatedProfile.profileTags,
                    voiceIntroUrl = updatedProfile.voiceIntroUrl,
                    heightCm = updatedProfile.heightCm.trim(),
                    weightKg = updatedProfile.weightKg.trim(),
                    fieldOfWork = updatedProfile.fieldOfWork.trim(),
                    occupation = updatedProfile.occupation.trim(),
                    nationality = updatedProfile.nationality.trim().ifBlank { "Pakistan" },
                    currentAddress = updatedProfile.currentAddress.trim().ifBlank { "Pakistan" },
                    birthday = updatedProfile.birthday.trim()
                )
            )
            emitMessage("Profile updated!")
        }
    }

    fun addGalleryPhoto(uriString: String, isPrivateAlbum: Boolean) {
        val me = currentUserState.value ?: return
        if (uriString.isBlank()) return
        viewModelScope.launch {
            val updated = if (isPrivateAlbum) {
                me.copy(privateAlbum = (me.privateAlbum + uriString).distinct().take(12))
            } else {
                me.copy(coverPhotos = (me.coverPhotos + uriString).distinct().take(10))
            }
            repository.saveUserProfile(updated)
            emitMessage(if (isPrivateAlbum) "Added to Private album." else "Cover photo added.")
        }
    }

    fun removeGalleryPhoto(uriString: String, isPrivateAlbum: Boolean) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            val updated = if (isPrivateAlbum) {
                me.copy(privateAlbum = me.privateAlbum.filterNot { it == uriString })
            } else {
                me.copy(coverPhotos = me.coverPhotos.filterNot { it == uriString })
            }
            repository.saveUserProfile(updated)
        }
    }

    fun addProfileTag(tag: String) {
        val me = currentUserState.value ?: return
        val cleaned = tag.trim().take(24)
        if (cleaned.isBlank() || me.profileTags.size >= 10) return
        viewModelScope.launch {
            repository.saveUserProfile(me.copy(profileTags = (me.profileTags + cleaned).distinct().take(10)))
        }
    }

    fun removeProfileTag(tag: String) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            repository.saveUserProfile(me.copy(profileTags = me.profileTags.filterNot { it == tag }))
        }
    }

    fun saveVoiceIntro(fileUri: String) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            repository.saveUserProfile(me.copy(voiceIntroUrl = fileUri))
            emitMessage("Voice intro saved!")
        }
    }

    fun followAndMatch(target: UserProfile) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            repository.toggleFollowAndMatch(me, target)
            emitMessage("Matched with ${target.displayName}!")
        }
    }

    fun visitProfile(target: UserProfile) {
        val me = currentUserState.value ?: return
        viewModelScope.launch { repository.recordProfileVisit(target.userId, me) }
    }

    fun setRelationship(partnerName: String, status: String) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            repository.setRelationship(me, partnerName, status)
            emitMessage("Relationship updated: $status with $partnerName")
        }
    }

    // Moments
    fun publishMoment(caption: String, mediaUrl: String, mediaType: String, durationSec: Long) {
        val me = currentUserState.value ?: return
        val check = AntiSpamFilter.validateMessage(caption)
        if (!check.allowed) {
            emitMessage(check.reason)
            return
        }
        viewModelScope.launch {
            repository.createMoment(me, caption, mediaUrl, mediaType, durationSec)
            emitMessage("Moment posted!")
        }
    }

    fun likeMoment(moment: MomentPost) {
        viewModelScope.launch { repository.likeMoment(moment) }
    }

    fun openMomentComments(momentId: String?) {
        _activeMomentIdForComments.value = momentId
    }

    fun commentOnMoment(moment: MomentPost, text: String) {
        val me = currentUserState.value ?: return
        val check = AntiSpamFilter.validateMessage(text)
        if (!check.allowed) {
            emitMessage(check.reason)
            return
        }
        viewModelScope.launch { repository.addMomentComment(moment, me, text) }
    }

    // Rooms & Live Voice
    fun createRoom(title: String, category: String, bgTheme: String, onCreated: (String) -> Unit) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            val id = repository.createVoiceRoom(me, title, category, bgTheme)
            onCreated(id)
        }
    }

    fun enterRoom(roomId: String) {
        val me = currentUserState.value ?: return
        _activeRoomId.value = roomId
        viewModelScope.launch {
            val resolvedPack = voicePackPlayer.resolveVoicePack(me, voicePacksState.value)
            repository.joinRoomAndAnnounce(roomId, me, resolvedPack?.assetFileName ?: "")
            voicePackPlayer.playVoicePack(resolvedPack)
        }
    }

    fun leaveRoom() {
        liveMicEngine.stopMicCapture()
        voicePackPlayer.stop()
        _activeRoomId.value = null
    }

    fun toggleSeat(roomId: String, seatIndex: Long) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            repository.takeOrLeaveSeat(roomId, seatIndex, me)
        }
    }

    fun startOrStopMicOnSeat(roomId: String, seatIndex: Long, enable: Boolean) {
        if (enable) {
            liveMicEngine.startMicCapture(viewModelScope) { speaking ->
                viewModelScope.launch(Dispatchers.IO) {
                    repository.setSeatMicState(roomId, seatIndex, muted = false, speaking = speaking)
                }
            }
        } else {
            liveMicEngine.stopMicCapture()
            viewModelScope.launch(Dispatchers.IO) {
                repository.setSeatMicState(roomId, seatIndex, muted = true, speaking = false)
            }
        }
    }

    fun changeRoomBackground(room: VoiceRoom, theme: String) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            repository.updateRoomBackground(room, me, theme).onFailure {
                emitMessage(it.message)
            }.onSuccess {
                emitMessage("Room theme set to $theme")
            }
        }
    }

    fun sendRoomChat(roomId: String, text: String) {
        val me = currentUserState.value ?: return
        val check = AntiSpamFilter.validateMessage(text)
        if (!check.allowed) {
            emitMessage(check.reason)
            return
        }
        viewModelScope.launch { repository.sendRoomChatMessage(roomId, me, text) }
    }

    fun sendRoomGift(roomId: String, recipientId: String, gift: GiftCatalogItem) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            repository.sendRoomGift(roomId, me, recipientId, gift).onFailure {
                emitMessage(it.message)
            }.onSuccess {
                emitMessage("Sent ${gift.emoji} ${gift.name}!")
            }
        }
    }

    // Messages (30 Coins per private message)
    fun openChatWithUser(other: UserProfile, onOpened: (String) -> Unit) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            val cid = repository.openOrCreateConversation(me, other.userId, other.displayName, other.avatarUrl)
            _activeConversationId.value = cid
            repository.markConversationRead(cid, me.userId)
            onOpened(cid)
        }
    }

    fun openResellerChat(reseller: Reseller, onOpened: (String) -> Unit) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            val cid = repository.openResellerRechargeChat(me, reseller)
            _activeConversationId.value = cid
            repository.markConversationRead(cid, me.userId)
            onOpened(cid)
        }
    }

    fun selectConversation(conversationId: String?) {
        _activeConversationId.value = conversationId
        val me = currentUserState.value
        if (conversationId != null && me != null) {
            viewModelScope.launch {
                repository.syncConversationMessages(conversationId)
                repository.markConversationRead(conversationId, me.userId)
            }
        }
    }

    fun sendPrivateMessage(conversationId: String, otherUserId: String, text: String) {
        val me = currentUserState.value ?: return
        val check = AntiSpamFilter.validateMessage(text)
        if (!check.allowed) {
            emitMessage(check.reason)
            return
        }
        viewModelScope.launch {
            repository.sendPrivateMessageWithCoinCost(conversationId, me, otherUserId, text).onFailure {
                emitMessage(it.message)
            }
        }
    }

    fun toggleFavoriteConversation(convo: Conversation) {
        val me = currentUserState.value ?: return
        viewModelScope.launch { repository.toggleFavoriteConversation(convo, me.userId) }
    }

    // Google Play Card Billing & Offline Bank IBAN / SadaPay Recharge
    fun startGooglePlayCoinCheckout(activity: Activity, pkg: CoinPackage) {
        pendingGooglePackage = pkg
        billingManager.queryCoinProducts(coinPackagesState.value)
        billingManager.launchPurchase(activity, pkg)
    }

    fun clearBillingStatus() {
        billingManager.clearStatus()
    }

    fun submitOfflineTransferReceipt(pkg: CoinPackage, method: String, referenceCode: String) {
        val me = currentUserState.value ?: return
        if (referenceCode.trim().length < 4) {
            emitMessage("Please enter a valid bank/SadaPay transaction ID or receipt reference.")
            return
        }
        viewModelScope.launch {
            repository.submitOfflineTransferRequest(me, pkg, method, referenceCode)
            emitMessage("Offline transfer submitted for ${pkg.coins} Coins. Admin/Reseller will credit upon verification.")
        }
    }

    // Agency & Withdrawals
    fun createOrJoinAgency(agencyName: String?, existing: Agency?) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            repository.createOrJoinAgency(me, agencyName, existing)
            emitMessage("Agency membership updated!")
        }
    }

    fun submitWithdrawal(diamonds: Long, payoutMethod: String, accountInfo: String) {
        val me = currentUserState.value ?: return
        viewModelScope.launch {
            repository.submitWithdrawal(me, diamonds, payoutMethod, accountInfo).onFailure {
                emitMessage(it.message)
            }.onSuccess {
                emitMessage("Withdrawal request submitted!")
            }
        }
    }

    // Admin Controls (Standalone Admin App)
    fun adminUpdatePaymentSettings(iban: String, sadaPay: String, holderName: String, notice: String) {
        viewModelScope.launch {
            repository.updatePaymentSettings(iban, sadaPay, holderName, notice)
            emitMessage("Live IBAN & SadaPay settings updated!")
        }
    }

    fun adminBanUser(user: UserProfile, ban: Boolean) {
        viewModelScope.launch {
            repository.adminBanUser(user, ban)
            emitMessage("${user.displayName} ${if (ban) "banned" else "unbanned"}.")
        }
    }

    fun adminAdjustWallet(user: UserProfile, coinDelta: Long, diamondDelta: Long) {
        viewModelScope.launch {
            repository.adminAdjustWallet(user, coinDelta, diamondDelta)
            emitMessage("Wallet updated for ${user.displayName}.")
        }
    }

    fun adminUpdatePrivileges(
        user: UserProfile,
        vipLevel: Long,
        activeBadge: String,
        frame: String,
        unlockedBgs: List<String>,
        customVoiceUrl: String
    ) {
        viewModelScope.launch {
            repository.adminUpdateUserPrivileges(user, vipLevel, activeBadge, frame, unlockedBgs, customVoiceUrl)
            emitMessage("Updated VIP/Badges/Voice for ${user.displayName}.")
        }
    }

    fun adminDeleteMoment(momentId: String) {
        viewModelScope.launch {
            repository.deleteMoment(momentId)
            emitMessage("Moment removed.")
        }
    }

    fun adminSaveCoinPackage(pkg: CoinPackage) {
        viewModelScope.launch {
            repository.upsertCoinPackage(pkg)
            emitMessage("Saved coin bundle (${pkg.coins} Coins = PKR ${pkg.pricePkr}).")
        }
    }

    fun adminDeleteCoinPackage(id: String) {
        viewModelScope.launch { repository.deleteCoinPackage(id) }
    }

    fun adminApproveTopUp(req: TopUpRequest, approve: Boolean) {
        viewModelScope.launch {
            if (approve) repository.approveOfflineTopUp(req) else repository.rejectOfflineTopUp(req)
            emitMessage("Top-up ${if (approve) "approved" else "rejected"}.")
        }
    }

    fun adminUpdateWithdrawal(req: WithdrawalRequest, status: String) {
        viewModelScope.launch { repository.updateWithdrawalStatus(req, status) }
    }

    fun adminSaveReseller(reseller: Reseller) {
        viewModelScope.launch {
            repository.upsertReseller(reseller)
            emitMessage("Saved reseller ${reseller.displayName}.")
        }
    }

    fun adminDeleteReseller(id: String) {
        viewModelScope.launch { repository.deleteReseller(id) }
    }

    fun adminSaveVoicePack(pack: VoicePack) {
        viewModelScope.launch {
            repository.upsertVoicePack(pack)
            emitMessage("Saved voice pack ${pack.title}.")
        }
    }

    override fun onCleared() {
        syncJob?.cancel()
        liveMicEngine.stopMicCapture()
        voicePackPlayer.stop()
        billingManager.destroy()
        super.onCleared()
    }
}

class LunaViewModelFactory(
    private val context: Context,
    private val runtimeConfig: AppRuntimeConfig,
    private val isAdminAppMode: Boolean
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return LunaViewModel(context.applicationContext, runtimeConfig, isAdminAppMode) as T
    }
}
