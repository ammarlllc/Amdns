package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.VoicePackAudioManager
import com.example.core.attemptAutoSignIn
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.signOutUser
import com.example.data.LunaConstants
import com.example.data.LunaRepository
import com.example.data.UserProfile
import com.example.data.VoiceRoom
import com.example.ui.components.AnimatedGoldCrystalTabIcon
import com.example.ui.components.PastelCreamBackground
import com.example.ui.components.tabIconForIndex
import com.example.ui.screens.AdminPortalScreen
import com.example.ui.screens.AgencyScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BannedAccountScreen
import com.example.ui.screens.CreditsScreen
import com.example.ui.screens.HomeDiscoveryScreen
import com.example.ui.screens.LiveRoomScreen
import com.example.ui.screens.MeDashboardScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.MomentsScreen
import com.example.ui.screens.OnboardingVoiceVerificationScreen
import com.example.ui.screens.PrivateChatDetailScreen
import com.example.ui.screens.RechargeScreen
import com.example.ui.screens.RoomsScreen
import com.example.ui.theme.CardBorderPink
import com.example.ui.theme.CardWhite
import com.example.ui.theme.LunaPartyTheme
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextBerry
import com.example.ui.theme.TextMutedPlum
import com.example.ui.theme.VipGold
import com.example.viewmodel.LunaViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

sealed interface LunaOverlay {
    data object None : LunaOverlay
    data class LiveRoom(val room: VoiceRoom) : LunaOverlay
    data class PrivateChat(val partner: UserProfile) : LunaOverlay
    data object Recharge : LunaOverlay
    data object Agency : LunaOverlay
    data object Credits : LunaOverlay
    data object AdminPortal : LunaOverlay
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure Firebase App Check before Firebase AI / Firestore / setContent
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            LunaPartyTheme {
                LunaPartyApp()
            }
        }
    }
}

@Composable
fun LunaPartyApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val firebaseUser by Firebase.auth.authStateFlow()
        .collectAsState(initial = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    val currentUser = firebaseUser
    if (currentUser == null) {
        AuthScreen(onAuthSuccess = {})
        return
    }

    key(currentUser.uid) {
        val viewModel: LunaViewModel = viewModel(
            key = currentUser.uid,
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val db = FirebaseFirestore.getInstance(
                        app.getString(R.string.firestore_database_id)
                    )
                    LunaViewModel(
                        repository = LunaRepository(db),
                        currentUserId = currentUser.uid,
                        voicePackAudioManager = VoicePackAudioManager(app)
                    )
                }
            }
        )

        val profileState by viewModel.currentUserState.collectAsStateWithLifecycle()
        val isAdminState by viewModel.isAdminState.collectAsStateWithLifecycle()
        val isAdmin = (isAdminState as? UiState.Success)?.data == true
        val isVerifyingVoice by viewModel.isVerifyingVoice.collectAsStateWithLifecycle()
        val voiceAmplitude by viewModel.voiceAmplitude.collectAsStateWithLifecycle()
        val verificationError by viewModel.verificationError.collectAsStateWithLifecycle()

        when (val pState = profileState) {
            is UiState.Loading -> {
                PastelCreamBackground {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = RosePrimary)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Entering LunaParty...",
                                style = MaterialTheme.typography.titleMedium.copy(color = TextBerry)
                            )
                        }
                    }
                }
            }

            is UiState.Error -> {
                PastelCreamBackground {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.border(1.dp, CardBorderPink, RoundedCornerShape(24.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Connection Issue", style = MaterialTheme.typography.titleLarge.copy(color = TextBerry))
                                Spacer(Modifier.height(8.dp))
                                Text(pState.message, color = TextMutedPlum, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { signOutUser(credentialManager, scope) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("Switch Account")
                                }
                            }
                        }
                    }
                }
            }

            is UiState.Success -> {
                val profile = pState.data
                if (profile == null) {
                    OnboardingVoiceVerificationScreen(
                        defaultDisplayName = currentUser.displayName.orEmpty(),
                        isAdmin = isAdmin,
                        isVerifying = isVerifyingVoice,
                        voiceAmplitude = voiceAmplitude,
                        verificationError = verificationError,
                        onVerifyAndCreate = { name, gender, age, bio ->
                            viewModel.verifyAndCreateAccount(name, gender, age, bio)
                        },
                        onContinueAsAdmin = { name ->
                            viewModel.createAdminAccountWithoutGenderLock(name)
                        },
                        onSignOut = { signOutUser(credentialManager, scope) }
                    )
                } else if (profile.banned) {
                    BannedAccountScreen(onSignOut = { signOutUser(credentialManager, scope) })
                } else {
                    LunaMainShell(
                        viewModel = viewModel,
                        currentUser = profile,
                        isAdmin = isAdmin,
                        onSignOut = { signOutUser(credentialManager, scope) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LunaMainShell(
    viewModel: LunaViewModel,
    currentUser: UserProfile,
    isAdmin: Boolean,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeOverlay by remember { mutableStateOf<LunaOverlay>(LunaOverlay.None) }
    var showEventCenterDialog by remember { mutableStateOf(false) }
    var showLeaderboardDialog by remember { mutableStateOf(false) }

    val allUsersState by viewModel.discoveryUsersState.collectAsStateWithLifecycle()
    val momentsState by viewModel.momentsState.collectAsStateWithLifecycle()
    val roomsState by viewModel.roomsState.collectAsStateWithLifecycle()
    val conversationsState by viewModel.conversationsState.collectAsStateWithLifecycle()
    val coinPackagesState by viewModel.coinPackagesState.collectAsStateWithLifecycle()
    val resellersState by viewModel.resellersState.collectAsStateWithLifecycle()
    val topUpHistoryState by viewModel.topUpHistoryState.collectAsStateWithLifecycle()
    val agenciesState by viewModel.agenciesState.collectAsStateWithLifecycle()
    val withdrawalsState by viewModel.withdrawalsState.collectAsStateWithLifecycle()
    val voicePacksState by viewModel.voicePacksState.collectAsStateWithLifecycle()
    val visitorsState by viewModel.visitorsState.collectAsStateWithLifecycle()

    val activeRoomSeats by viewModel.activeRoomSeats.collectAsStateWithLifecycle()
    val activeRoomMessages by viewModel.activeRoomMessages.collectAsStateWithLifecycle()
    val activePrivateMessages by viewModel.activePrivateMessages.collectAsStateWithLifecycle()
    val activeMomentComments by viewModel.activeMomentComments.collectAsStateWithLifecycle()
    val micLevel by viewModel.liveMicAudioEngine.micLevel.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    // Admin streams
    val adminUsers by viewModel.adminAllUsers.collectAsStateWithLifecycle()
    val adminMoments by viewModel.adminAllMoments.collectAsStateWithLifecycle()
    val adminTopUps by viewModel.adminAllTopUps.collectAsStateWithLifecycle()
    val adminWithdrawals by viewModel.adminAllWithdrawals.collectAsStateWithLifecycle()
    val adminLogs by viewModel.adminVerificationLogs.collectAsStateWithLifecycle()

    val allUsers = (allUsersState as? UiState.Success)?.data ?: emptyList()
    val moments = (momentsState as? UiState.Success)?.data ?: emptyList()
    val rooms = (roomsState as? UiState.Success)?.data ?: emptyList()
    val conversations = (conversationsState as? UiState.Success)?.data ?: emptyList()
    val packages = (coinPackagesState as? UiState.Success)?.data ?: LunaConstants.DEFAULT_COIN_PACKAGES
    val resellers = (resellersState as? UiState.Success)?.data ?: LunaConstants.DEFAULT_RESELLERS
    val topUps = (topUpHistoryState as? UiState.Success)?.data ?: emptyList()
    val agencies = (agenciesState as? UiState.Success)?.data ?: emptyList()
    val withdrawals = (withdrawalsState as? UiState.Success)?.data ?: emptyList()
    val voicePacks = (voicePacksState as? UiState.Success)?.data ?: LunaConstants.DEFAULT_VOICE_PACKS
    val visitors = (visitorsState as? UiState.Success)?.data ?: emptyList()

    val totalUnread = remember(conversations, currentUser.userId) {
        conversations.sumOf { (it.unreadCounts[currentUser.userId] ?: 0L).toInt() }
    }

    LaunchedEffect(activeOverlay) {
        viewModel.setAdminModeRequested(activeOverlay is LunaOverlay.AdminPortal && isAdmin)
    }

    LaunchedEffect(actionMessage) {
        if (!actionMessage.isNullOrBlank()) {
            delay(3600L)
            viewModel.clearActionMessage()
        }
    }

    val openChatWithUserId: (String) -> Unit = { targetId ->
        val partner = allUsers.firstOrNull { it.userId == targetId }
            ?: UserProfile(id = targetId, userId = targetId, displayName = if (targetId == LunaConstants.OWNER_RESELLER_ID) LunaConstants.OWNER_RESELLER_NAME else "Luna User")
        viewModel.openConversationWith(targetId)
        activeOverlay = LunaOverlay.PrivateChat(partner)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val overlay = activeOverlay) {
            is LunaOverlay.LiveRoom -> {
                val liveRoom = rooms.firstOrNull { it.id == overlay.room.id } ?: overlay.room
                LiveRoomScreen(
                    room = liveRoom,
                    currentUser = currentUser,
                    seats = activeRoomSeats,
                    messages = activeRoomMessages,
                    micLevel = micLevel,
                    agoraConfigured = viewModel.liveMicAudioEngine.agoraConfigured,
                    onBack = {
                        viewModel.leaveActiveRoom()
                        activeOverlay = LunaOverlay.None
                    },
                    onToggleSeat = { seat -> viewModel.toggleSeat(liveRoom.id, seat, currentUser) },
                    onToggleMute = { seat -> viewModel.toggleMySeatMute(liveRoom.id, seat) },
                    onChangeBackground = { theme -> viewModel.changeRoomBackground(liveRoom.id, theme, currentUser) },
                    onSendChat = { msg -> viewModel.sendRoomChat(liveRoom.id, currentUser, msg) },
                    onPlayMiniGame = { game, outcome -> viewModel.sendMiniGameEvent(liveRoom.id, currentUser, game, outcome) },
                    onSendGift = { recId, recName, gift, onAnim ->
                        viewModel.sendRoomGift(liveRoom.id, currentUser, recId, recName, gift, onAnim)
                    }
                )
            }

            is LunaOverlay.PrivateChat -> {
                PrivateChatDetailScreen(
                    currentUser = currentUser,
                    partner = overlay.partner,
                    messages = activePrivateMessages,
                    onBack = {
                        viewModel.closeConversation()
                        activeOverlay = LunaOverlay.None
                    },
                    onSendMessage = { text ->
                        viewModel.sendPrivateMessage(currentUser, overlay.partner, text)
                    },
                    onOpenRecharge = {
                        viewModel.closeConversation()
                        activeOverlay = LunaOverlay.Recharge
                    }
                )
            }

            is LunaOverlay.Recharge -> {
                RechargeScreen(
                    currentUser = currentUser,
                    packages = packages,
                    resellers = resellers,
                    topUpHistory = topUps,
                    onBack = { activeOverlay = LunaOverlay.None },
                    onPurchase = { pkg, method, ref -> viewModel.purchaseCoins(currentUser, pkg, method, ref) },
                    onContactReseller = { res ->
                        val partner = allUsers.firstOrNull { it.userId == res.resellerUserId }
                            ?: UserProfile(
                                id = res.resellerUserId,
                                userId = res.resellerUserId,
                                displayName = res.displayName,
                                avatarUrl = res.avatarUrl,
                                activeBadge = "RESELLER",
                                online = res.online
                            )
                        viewModel.openConversationWith(partner.userId)
                        activeOverlay = LunaOverlay.PrivateChat(partner)
                    }
                )
            }

            is LunaOverlay.Agency -> {
                AgencyScreen(
                    currentUser = currentUser,
                    agencies = agencies,
                    withdrawals = withdrawals,
                    onBack = { activeOverlay = LunaOverlay.None },
                    onCreateAgency = { name -> viewModel.createAgency(currentUser, name) },
                    onJoinAgency = { ag -> viewModel.joinAgency(ag) },
                    onSubmitWithdrawal = { diamonds, method, info ->
                        viewModel.submitWithdrawal(currentUser, diamonds, method, info)
                    }
                )
            }

            is LunaOverlay.Credits -> {
                CreditsScreen(onBack = { activeOverlay = LunaOverlay.None })
            }

            is LunaOverlay.AdminPortal -> {
                AdminPortalScreen(
                    users = adminUsers.ifEmpty { allUsers },
                    moments = adminMoments.ifEmpty { moments },
                    packages = packages,
                    resellers = resellers,
                    voicePacks = voicePacks,
                    topUps = adminTopUps,
                    withdrawals = adminWithdrawals,
                    verificationLogs = adminLogs,
                    onBack = { activeOverlay = LunaOverlay.None },
                    onInitializeCatalog = { viewModel.adminInitializeCatalog() },
                    onSetBanned = { uid, banned -> viewModel.adminSetBanned(uid, banned) },
                    onAdjustWallet = { uid, c, d -> viewModel.adminAdjustWallet(uid, c, d) },
                    onAssignPerks = { uid, vip, badge, badges, frame, bgs, url ->
                        viewModel.adminAssignPerks(uid, vip, badge, badges, frame, bgs, url)
                    },
                    onDeleteMoment = { id -> viewModel.adminDeleteMoment(id) },
                    onSavePackage = { id, c, p, tag, sort -> viewModel.adminSaveCoinPackage(id, c, p, tag, sort) },
                    onDeletePackage = { id -> viewModel.adminDeleteCoinPackage(id) },
                    onSaveReseller = { id, uid, name, disc, contact, online ->
                        viewModel.adminSaveReseller(id, uid, name, disc, contact, online)
                    },
                    onDeleteReseller = { id -> viewModel.adminDeleteReseller(id) },
                    onSaveVoicePack = { type, key, title, asset, url ->
                        viewModel.adminSaveVoicePack(type, key, title, asset, url)
                    },
                    onPreviewVoicePack = { pack -> viewModel.previewVoicePack(pack) },
                    onProcessTopUp = { req, approve -> viewModel.adminProcessTopUp(req, approve) },
                    onProcessWithdrawal = { req, approve -> viewModel.adminProcessWithdrawal(req, approve) }
                )
            }

            LunaOverlay.None -> {
                val navTitles = listOf("Home", "Moments", "Rooms", "Messages", "Me")
                Scaffold(
                    contentWindowInsets = WindowInsets.navigationBars,
                    bottomBar = {
                        NavigationBar(
                            containerColor = CardWhite,
                            tonalElevation = 8.dp
                        ) {
                            navTitles.forEachIndexed { idx, label ->
                                val isSelected = selectedTab == idx
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { selectedTab = idx },
                                    modifier = Modifier.testTag("bottom_tab_${label.lowercase()}"),
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = Color.Transparent
                                    ),
                                    icon = {
                                        if (idx == 3 && totalUnread > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = RosePrimary, contentColor = Color.White) {
                                                        Text(totalUnread.toString(), fontSize = 10.sp)
                                                    }
                                                }
                                            ) {
                                                AnimatedGoldCrystalTabIcon(
                                                    icon = tabIconForIndex(idx),
                                                    selected = isSelected,
                                                    contentDescription = label
                                                )
                                            }
                                        } else {
                                            AnimatedGoldCrystalTabIcon(
                                                icon = tabIconForIndex(idx),
                                                selected = isSelected,
                                                contentDescription = label
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) RosePrimary else TextMutedPlum,
                                            maxLines = 1
                                        )
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    PastelCreamBackground(
                        modifier = Modifier
                            .padding(innerPadding)
                            .statusBarsPadding()
                    ) {
                        when (selectedTab) {
                            0 -> HomeDiscoveryScreen(
                                currentUser = currentUser,
                                allUsers = allUsers,
                                onSayHi = { target ->
                                    viewModel.openConversationWith(target.userId)
                                    activeOverlay = LunaOverlay.PrivateChat(target)
                                },
                                onVideoChat = { target ->
                                    val existingRoom = rooms.firstOrNull { it.hostId == target.userId }
                                    if (existingRoom != null) {
                                        viewModel.joinRoom(existingRoom, currentUser)
                                        activeOverlay = LunaOverlay.LiveRoom(existingRoom)
                                    } else {
                                        viewModel.openConversationWith(target.userId)
                                        activeOverlay = LunaOverlay.PrivateChat(target)
                                    }
                                },
                                onSetRelationship = { target, status ->
                                    viewModel.setRelationship(currentUser, target, status)
                                },
                                onVisitProfile = { target ->
                                    viewModel.recordVisit(target.userId, currentUser)
                                }
                            )

                            1 -> MomentsScreen(
                                currentUser = currentUser,
                                moments = moments,
                                activeComments = activeMomentComments,
                                onPublishMoment = { caption, mediaUrl, mediaType, duration ->
                                    viewModel.publishMoment(currentUser, caption, mediaUrl, mediaType, duration)
                                },
                                onLikeMoment = { id -> viewModel.likeMoment(id) },
                                onOpenComments = { id -> viewModel.openMomentComments(id) },
                                onAddComment = { id, text -> viewModel.addMomentComment(id, currentUser, text) },
                                onChatAuthor = { authorId -> openChatWithUserId(authorId) }
                            )

                            2 -> RoomsScreen(
                                currentUser = currentUser,
                                rooms = rooms,
                                onEnterRoom = { room ->
                                    viewModel.joinRoom(room, currentUser)
                                    activeOverlay = LunaOverlay.LiveRoom(room)
                                },
                                onCreateRoom = { title, bio, category, bg ->
                                    viewModel.createAndJoinRoom(currentUser, title, bio, category, bg) { roomId ->
                                        val createdRoom = VoiceRoom(
                                            id = roomId,
                                            hostId = currentUser.userId,
                                            hostName = currentUser.displayName,
                                            hostVipLevel = currentUser.vipLevel,
                                            hostBadge = currentUser.activeBadge,
                                            title = title,
                                            hostBio = bio,
                                            category = category,
                                            backgroundTheme = bg,
                                            listenerCount = 1L
                                        )
                                        activeOverlay = LunaOverlay.LiveRoom(createdRoom)
                                    }
                                },
                                onOpenEventCenter = { showEventCenterDialog = true },
                                onOpenLeaderboard = { showLeaderboardDialog = true }
                            )

                            3 -> MessagesScreen(
                                currentUser = currentUser,
                                allUsers = allUsers,
                                conversations = conversations,
                                onOpenConversation = { convo, partner ->
                                    val partnerUid = convo.participantUids.firstOrNull { it != currentUser.userId } ?: ""
                                    val resolvedPartner = partner ?: UserProfile(
                                        id = partnerUid,
                                        userId = partnerUid,
                                        displayName = convo.participantNames[partnerUid] ?: "User",
                                        avatarUrl = convo.participantAvatars[partnerUid] ?: ""
                                    )
                                    viewModel.openExistingConversation(convo.id)
                                    activeOverlay = LunaOverlay.PrivateChat(resolvedPartner)
                                },
                                onToggleFavorite = { convo -> viewModel.toggleFavoriteConversation(convo) }
                            )

                            else -> MeDashboardScreen(
                                currentUser = currentUser,
                                isAdmin = isAdmin,
                                visitors = visitors,
                                onUpdateProfile = { name, bio, age, avatar ->
                                    viewModel.updateProfile(name, bio, age, avatar)
                                },
                                onOpenRecharge = { activeOverlay = LunaOverlay.Recharge },
                                onOpenAgency = { activeOverlay = LunaOverlay.Agency },
                                onOpenCredits = { activeOverlay = LunaOverlay.Credits },
                                onOpenEventCenter = { showEventCenterDialog = true },
                                onOpenAdminPortal = { activeOverlay = LunaOverlay.AdminPortal },
                                onSignOut = onSignOut
                            )
                        }
                    }
                }
            }
        }

        // Top Floating Action Feedback Toast/Banner
        AnimatedVisibility(
            visible = !actionMessage.isNullOrBlank(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Surface(
                color = TextBerry,
                shape = RoundedCornerShape(50),
                shadowElevation = 6.dp
            ) {
                Text(
                    text = actionMessage.orEmpty(),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }

    if (showEventCenterDialog) {
        AlertDialog(
            onDismissRequest = { showEventCenterDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Event, contentDescription = null, tint = RosePrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("LunaParty Event Center")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("✨ Royal Voice Carnival — Send VIP Crowns or Dream Castles in live rooms to climb the Host Diamond leaderboard!")
                    Text("👑 VIP 5+ Gala — Reach VIP 5 to unlock glowing particle avatar frames, animated room entry banners, & exclusive animated room backgrounds.")
                    Text("💎 Agency Bonus — Join or launch an agency in the Me tab to cash out earned Diamonds.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showEventCenterDialog = false }) { Text("Close") }
            }
        )
    }

    if (showLeaderboardDialog) {
        val topHosts = remember(allUsers) {
            allUsers.sortedByDescending { it.diamonds }.take(8)
        }
        AlertDialog(
            onDismissRequest = { showLeaderboardDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = VipGold)
                    Spacer(Modifier.width(8.dp))
                    Text("Top Diamond Hosts")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (topHosts.isEmpty()) {
                        Text("No host rankings yet. Join a voice room & send gifts!")
                    } else {
                        topHosts.forEachIndexed { idx, host ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("#${idx + 1} ${host.displayName}", fontWeight = FontWeight.SemiBold)
                                Text("💎 ${host.diamonds}", color = RoyalPurple, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLeaderboardDialog = false }) { Text("Close") }
            }
        )
    }
}
