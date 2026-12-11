package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.LiveMicAudioEngine
import com.example.core.VoiceGenderVerifier
import com.example.core.VoicePackAudioManager
import com.example.core.VoiceVerificationResult
import com.example.data.Agency
import com.example.data.CoinPackage
import com.example.data.Conversation
import com.example.data.GiftCatalogItem
import com.example.data.LunaRepository
import com.example.data.MomentComment
import com.example.data.MomentPost
import com.example.data.PrivateMessage
import com.example.data.ProfileVisitor
import com.example.data.Reseller
import com.example.data.RoomMessage
import com.example.data.RoomSeat
import com.example.data.TopUpRequest
import com.example.data.UserMatch
import com.example.data.UserProfile
import com.example.data.VerificationLog
import com.example.data.VoicePack
import com.example.data.VoiceRoom
import com.example.data.WithdrawalRequest
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class LunaViewModel(
    private val repository: LunaRepository,
    val currentUserId: String,
    private val voicePackAudioManager: VoicePackAudioManager
) : ViewModel() {

    private val voiceGenderVerifier = VoiceGenderVerifier()
    val liveMicAudioEngine = LiveMicAudioEngine()

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Stream error ($label)", root)
                emit(UiState.Error(root.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val isAdminState: StateFlow<UiState<Boolean>> =
        repository.observeIsAdmin(currentUserId).toUiState("admin status")

    val currentUserState: StateFlow<UiState<UserProfile?>> =
        repository.observeCurrentUser(currentUserId).toUiState("profile")

    val discoveryUsersState: StateFlow<UiState<List<UserProfile>>> =
        repository.observeDiscoveryUsers().toUiState("discovery users")

    val momentsState: StateFlow<UiState<List<MomentPost>>> =
        repository.observeMoments().toUiState("moments")

    val roomsState: StateFlow<UiState<List<VoiceRoom>>> =
        repository.observeRooms().toUiState("rooms")

    val conversationsState: StateFlow<UiState<List<Conversation>>> =
        repository.observeConversations(currentUserId).toUiState("conversations")

    val matchesState: StateFlow<UiState<List<UserMatch>>> =
        repository.observeMatches(currentUserId).toUiState("matches")

    val coinPackagesState: StateFlow<UiState<List<CoinPackage>>> =
        repository.observeCoinPackages().toUiState("coin packages")

    val resellersState: StateFlow<UiState<List<Reseller>>> =
        repository.observeResellers().toUiState("resellers")

    val topUpHistoryState: StateFlow<UiState<List<TopUpRequest>>> =
        repository.observeTopUpHistory(currentUserId).toUiState("coin records")

    val agenciesState: StateFlow<UiState<List<Agency>>> =
        repository.observeAgencies().toUiState("agencies")

    val withdrawalsState: StateFlow<UiState<List<WithdrawalRequest>>> =
        repository.observeUserWithdrawals(currentUserId).toUiState("withdrawals")

    val voicePacksState: StateFlow<UiState<List<VoicePack>>> =
        repository.observeVoicePacks().toUiState("voice packs")

    val visitorsState: StateFlow<UiState<List<ProfileVisitor>>> =
        repository.observeVisitors(currentUserId).toUiState("visitors")

    // Admin Streams (only collected when Admin Portal is opened & user is Admin)
    private val _adminModeRequested = MutableStateFlow(false)
    val adminModeRequested: StateFlow<Boolean> = _adminModeRequested.asStateFlow()

    val adminAllUsers: StateFlow<List<UserProfile>> = _adminModeRequested.flatMapLatest { enabled ->
        if (enabled) repository.observeAllUsersAdmin() else flowOf(emptyList())
    }.catch { if (it is CancellationException) throw it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminAllMoments: StateFlow<List<MomentPost>> = _adminModeRequested.flatMapLatest { enabled ->
        if (enabled) repository.observeAllMomentsAdmin() else flowOf(emptyList())
    }.catch { if (it is CancellationException) throw it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminAllTopUps: StateFlow<List<TopUpRequest>> = _adminModeRequested.flatMapLatest { enabled ->
        if (enabled) repository.observeAllTopUpsAdmin() else flowOf(emptyList())
    }.catch { if (it is CancellationException) throw it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminAllWithdrawals: StateFlow<List<WithdrawalRequest>> = _adminModeRequested.flatMapLatest { enabled ->
        if (enabled) repository.observeAllWithdrawalsAdmin() else flowOf(emptyList())
    }.catch { if (it is CancellationException) throw it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminVerificationLogs: StateFlow<List<VerificationLog>> = _adminModeRequested.flatMapLatest { enabled ->
        if (enabled) repository.observeVerificationLogsAdmin() else flowOf(emptyList())
    }.catch { if (it is CancellationException) throw it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Active Room & Chat Selection
    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoomSeats: StateFlow<List<RoomSeat>> = _activeRoomId.flatMapLatest { id ->
        if (id != null) repository.observeRoomSeats(id) else flowOf(emptyList())
    }.catch { if (it is CancellationException) throw it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeRoomMessages: StateFlow<List<RoomMessage>> = _activeRoomId.flatMapLatest { id ->
        if (id != null) repository.observeRoomMessages(id) else flowOf(emptyList())
    }.catch { if (it is CancellationException) throw it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activePrivateMessages: StateFlow<List<PrivateMessage>> = _activeConversationId.flatMapLatest { id ->
        if (id != null) repository.observePrivateMessages(id, currentUserId) else flowOf(emptyList())
    }.catch { if (it is CancellationException) throw it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _activeMomentIdForComments = MutableStateFlow<String?>(null)
    val activeMomentComments: StateFlow<List<MomentComment>> = _activeMomentIdForComments.flatMapLatest { id ->
        if (id != null) repository.observeMomentComments(id) else flowOf(emptyList())
    }.catch { if (it is CancellationException) throw it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Transient UI Feedback & Voice Verification State
    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _voiceAmplitude = MutableStateFlow(0f)
    val voiceAmplitude: StateFlow<Float> = _voiceAmplitude.asStateFlow()

    private val _isVerifyingVoice = MutableStateFlow(false)
    val isVerifyingVoice: StateFlow<Boolean> = _isVerifyingVoice.asStateFlow()

    private val _verificationError = MutableStateFlow<String?>(null)
    val verificationError: StateFlow<String?> = _verificationError.asStateFlow()

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun clearVerificationError() {
        _verificationError.value = null
    }

    fun setAdminModeRequested(requested: Boolean) {
        _adminModeRequested.value = requested
    }

    // --- Onboarding & Automated Voice Gender Verification ---

    fun verifyAndCreateAccount(
        displayName: String,
        selectedGender: String,
        age: Long,
        bio: String
    ) {
        if (displayName.isBlank()) {
            _verificationError.value = "Please enter your display name."
            return
        }
        viewModelScope.launch {
            _isVerifyingVoice.value = true
            _verificationError.value = null
            try {
                val samples = voiceGenderVerifier.recordVoiceSample(durationMs = 3000L) { amp ->
                    _voiceAmplitude.value = amp
                }
                _voiceAmplitude.value = 0f
                val result: VoiceVerificationResult = voiceGenderVerifier.verifyVoiceGender(
                    selectedGender = selectedGender,
                    pcmSamples = samples
                )
                if (!result.passed) {
                    repository.logFailedVoiceAttempt(displayName, result)
                    _verificationError.value = result.aiSummary
                } else {
                    val createRes = repository.createVerifiedUserProfile(
                        displayName = displayName,
                        avatarUrl = "",
                        gender = selectedGender,
                        age = age,
                        bio = bio,
                        verificationResult = result
                    )
                    createRes.onFailure {
                        _verificationError.value = it.localizedMessage ?: "Account creation failed."
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Voice verification error", e)
                _verificationError.value = e.localizedMessage ?: "Voice verification failed. Please retry."
            } finally {
                _isVerifyingVoice.value = false
                _voiceAmplitude.value = 0f
            }
        }
    }

    fun createAdminAccountWithoutGenderLock(displayName: String) {
        viewModelScope.launch {
            val res = repository.createVerifiedUserProfile(
                displayName = displayName.ifBlank { "AMMAR H4CK3R" },
                avatarUrl = "",
                gender = "ADMIN",
                age = 24L,
                bio = "Official Platform Administrator",
                verificationResult = null
            )
            res.onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    // --- Profile & Social ---

    fun updateProfile(name: String, bio: String, age: Long, avatarUrl: String) {
        viewModelScope.launch {
            repository.updateOwnProfile(name, bio, age, avatarUrl)
                .onSuccess { _actionMessage.value = "Profile updated!" }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun recordVisit(targetUserId: String, currentUser: UserProfile) {
        viewModelScope.launch {
            repository.recordProfileVisit(targetUserId, currentUser)
        }
    }

    fun setRelationship(currentUser: UserProfile, partner: UserProfile, status: String) {
        viewModelScope.launch {
            repository.createOrUpdateRelationship(currentUser, partner, status)
                .onSuccess { _actionMessage.value = "Relationship updated: $status with ${partner.displayName}!" }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    // --- Moments ---

    fun publishMoment(author: UserProfile, caption: String, mediaUrl: String, mediaType: String, durationSec: Long) {
        viewModelScope.launch {
            repository.publishMoment(author, caption, mediaUrl, mediaType, durationSec)
                .onSuccess { _actionMessage.value = "Moment published!" }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun likeMoment(momentId: String) {
        viewModelScope.launch { repository.likeMoment(momentId) }
    }

    fun openMomentComments(momentId: String?) {
        _activeMomentIdForComments.value = momentId
    }

    fun addMomentComment(momentId: String, author: UserProfile, text: String) {
        viewModelScope.launch {
            repository.addMomentComment(momentId, author, text)
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    // --- Live Voice Rooms & Voice Packs ---

    fun joinRoom(room: VoiceRoom, currentUser: UserProfile) {
        _activeRoomId.value = room.id
        val packs = (voicePacksState.value as? UiState.Success)?.data ?: emptyList()
        val resolved = voicePackAudioManager.resolveEntryVoicePack(currentUser, packs)
        if (resolved != null) {
            voicePackAudioManager.playVoicePack(resolved) { status ->
                _actionMessage.value = status
            }
        }
        viewModelScope.launch {
            repository.enterRoom(room.id, currentUser, resolved?.label ?: "")
        }
    }

    fun leaveActiveRoom() {
        val roomId = _activeRoomId.value ?: return
        _activeRoomId.value = null
        liveMicAudioEngine.stopMicMonitoring()
        voicePackAudioManager.stop()
        viewModelScope.launch { repository.leaveRoom(roomId) }
    }

    fun createAndJoinRoom(host: UserProfile, title: String, bio: String, category: String, bgTheme: String, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            repository.createVoiceRoom(host, title, bio, category, bgTheme)
                .onSuccess { roomId ->
                    _activeRoomId.value = roomId
                    onCreated(roomId)
                }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun toggleSeat(roomId: String, seat: RoomSeat, user: UserProfile) {
        val occupy = seat.occupantId.isBlank()
        val isMine = seat.occupantId == user.userId
        if (!occupy && !isMine) return
        viewModelScope.launch {
            repository.takeOrLeaveSeat(roomId, seat.seatIndex, if (occupy) user else null, occupy)
                .onSuccess {
                    if (occupy) {
                        liveMicAudioEngine.startMicMonitoring(viewModelScope) { speaking ->
                            viewModelScope.launch {
                                repository.updateSeatMicState(roomId, seat.seatIndex, muted = false, speaking = speaking)
                            }
                        }
                    } else {
                        liveMicAudioEngine.stopMicMonitoring()
                    }
                }
        }
    }

    fun toggleMySeatMute(roomId: String, seat: RoomSeat) {
        val nextMuted = !seat.muted
        if (nextMuted) {
            liveMicAudioEngine.stopMicMonitoring()
        } else {
            liveMicAudioEngine.startMicMonitoring(viewModelScope) { speaking ->
                viewModelScope.launch {
                    repository.updateSeatMicState(roomId, seat.seatIndex, muted = false, speaking = speaking)
                }
            }
        }
        viewModelScope.launch {
            repository.updateSeatMicState(roomId, seat.seatIndex, muted = nextMuted, speaking = false)
        }
    }

    fun changeRoomBackground(roomId: String, theme: String, user: UserProfile) {
        val allowed = user.vipLevel >= 5L || theme in user.unlockedRoomBackgrounds || theme == "DEFAULT"
        if (!allowed) {
            _actionMessage.value = "Requires VIP 5+ or Admin unlock to apply $theme background!"
            return
        }
        viewModelScope.launch {
            repository.updateRoomBackground(roomId, theme)
                .onSuccess { _actionMessage.value = "Room background set to $theme" }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun sendRoomChat(roomId: String, sender: UserProfile, text: String) {
        viewModelScope.launch {
            repository.sendRoomMessage(roomId, sender, text, type = "CHAT")
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun sendMiniGameEvent(roomId: String, sender: UserProfile, gameName: String, outcome: String) {
        viewModelScope.launch {
            repository.sendRoomMessage(
                roomId = roomId,
                sender = sender,
                text = "🎲 [$gameName] $outcome",
                type = "GAME"
            )
        }
    }

    fun sendRoomGift(roomId: String, sender: UserProfile, recipientId: String, recipientName: String, gift: GiftCatalogItem, onGiftAnim: (GiftCatalogItem) -> Unit) {
        viewModelScope.launch {
            repository.sendGiftInRoom(roomId, sender, recipientId, recipientName, gift)
                .onSuccess { onGiftAnim(gift) }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun previewVoicePack(pack: VoicePack) {
        voicePackAudioManager.playVoicePack(
            VoicePackAudioManager.ResolvedVoicePack(
                label = pack.title,
                assetFileName = pack.assetFileName.takeIf { it.isNotBlank() },
                cloudUrl = pack.cloudAudioUrl.takeIf { it.isNotBlank() }
            )
        ) { status -> _actionMessage.value = status }
    }

    // --- Private Messages (30 Coins per message) ---

    fun openConversationWith(partnerUid: String) {
        val convoId = repository.deterministicConversationId(currentUserId, partnerUid)
        _activeConversationId.value = convoId
        viewModelScope.launch { repository.markConversationRead(convoId) }
    }

    fun openExistingConversation(conversationId: String) {
        _activeConversationId.value = conversationId
        viewModelScope.launch { repository.markConversationRead(conversationId) }
    }

    fun closeConversation() {
        _activeConversationId.value = null
    }

    fun sendPrivateMessage(sender: UserProfile, recipient: UserProfile, text: String) {
        viewModelScope.launch {
            repository.sendPrivateMessage(sender, recipient, text)
                .onSuccess { convoId ->
                    _activeConversationId.value = convoId
                }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun toggleFavoriteConversation(convo: Conversation) {
        viewModelScope.launch { repository.toggleConversationFavorite(convo) }
    }

    // --- Recharge, Agency & Withdrawals ---

    fun purchaseCoins(user: UserProfile, pkg: CoinPackage, method: String, refCode: String) {
        viewModelScope.launch {
            repository.submitCoinPurchase(user, pkg, method, refCode)
                .onSuccess { _actionMessage.value = it }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun createAgency(owner: UserProfile, name: String) {
        viewModelScope.launch {
            repository.createAgency(owner, name)
                .onSuccess { _actionMessage.value = "Agency '$name' created!" }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun joinAgency(agency: Agency) {
        viewModelScope.launch {
            repository.joinAgency(agency)
                .onSuccess { _actionMessage.value = "Joined ${agency.name}!" }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun submitWithdrawal(user: UserProfile, diamonds: Long, method: String, accountInfo: String) {
        viewModelScope.launch {
            repository.submitWithdrawalRequest(user, diamonds, method, accountInfo)
                .onSuccess { _actionMessage.value = "Withdrawal request submitted!" }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    // --- Admin Actions ---

    fun adminSetBanned(uid: String, banned: Boolean) {
        viewModelScope.launch {
            repository.adminSetBanned(uid, banned)
                .onSuccess { _actionMessage.value = if (banned) "User banned." else "User unbanned." }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun adminAdjustWallet(uid: String, coinsDelta: Long, diamondsDelta: Long) {
        viewModelScope.launch {
            repository.adminAdjustWallet(uid, coinsDelta, diamondsDelta)
                .onSuccess { _actionMessage.value = "Wallet updated!" }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun adminAssignPerks(
        uid: String,
        vipLevel: Long,
        activeBadge: String,
        badges: List<String>,
        frame: String,
        unlockedBgs: List<String>,
        customVoiceUrl: String
    ) {
        viewModelScope.launch {
            repository.adminAssignPerks(uid, vipLevel, activeBadge, badges, frame, unlockedBgs, customVoiceUrl)
                .onSuccess { _actionMessage.value = "VIP / Badges / Background perks saved!" }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun adminDeleteMoment(momentId: String) {
        viewModelScope.launch {
            repository.deleteMomentAdmin(momentId)
                .onSuccess { _actionMessage.value = "Moment deleted." }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun adminSaveCoinPackage(id: String?, coins: Long, pricePkr: Long, tag: String, sort: Long) {
        viewModelScope.launch {
            repository.adminSaveCoinPackage(id, coins, pricePkr, tag, sort)
                .onSuccess { _actionMessage.value = "Coin package saved!" }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun adminDeleteCoinPackage(id: String) {
        viewModelScope.launch { repository.adminDeleteCoinPackage(id) }
    }

    fun adminSaveReseller(id: String?, userId: String, name: String, discount: String, contact: String, online: Boolean) {
        viewModelScope.launch {
            repository.adminSaveReseller(id, userId, name, discount, contact, online)
                .onSuccess { _actionMessage.value = "Reseller saved!" }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun adminDeleteReseller(id: String) {
        viewModelScope.launch { repository.adminDeleteReseller(id) }
    }

    fun adminSaveVoicePack(targetType: String, targetKey: String, title: String, assetFile: String, cloudUrl: String) {
        viewModelScope.launch {
            repository.adminSaveVoicePack(targetType, targetKey, title, assetFile, cloudUrl)
                .onSuccess { _actionMessage.value = "Voice pack saved!" }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun adminProcessTopUp(req: TopUpRequest, approve: Boolean) {
        viewModelScope.launch {
            repository.adminProcessTopUp(req, approve)
                .onSuccess { _actionMessage.value = if (approve) "Top-up approved & coins credited!" else "Top-up rejected." }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun adminProcessWithdrawal(req: WithdrawalRequest, approve: Boolean) {
        viewModelScope.launch {
            repository.adminProcessWithdrawal(req, approve)
                .onSuccess { _actionMessage.value = if (approve) "Withdrawal approved!" else "Withdrawal rejected & refunded." }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun adminInitializeCatalog() {
        viewModelScope.launch {
            repository.adminInitializeDefaultCatalog()
                .onSuccess { _actionMessage.value = "Catalog initialized in Firestore!" }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    override fun onCleared() {
        super.onCleared()
        liveMicAudioEngine.stopMicMonitoring()
        voicePackAudioManager.stop()
    }

    companion object {
        private const val TAG = "LunaViewModel"
    }
}
