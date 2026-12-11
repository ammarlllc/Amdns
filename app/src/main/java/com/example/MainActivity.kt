package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BannedAccountScreen
import com.example.ui.screens.HomeDiscoveryScreen
import com.example.ui.screens.LiveRoomScreen
import com.example.ui.screens.MeDashboardScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.MomentsScreen
import com.example.ui.screens.OnboardingVoiceVerificationScreen
import com.example.ui.screens.PrivateChatDetailScreen
import com.example.ui.screens.ProfileDetailScreen
import com.example.ui.screens.RoomsScreen
import com.lunaparty.shared.data.AppRuntimeConfig
import com.lunaparty.shared.data.UserProfile
import com.lunaparty.shared.data.VoiceRoom
import com.lunaparty.shared.ui.components.AnimatedGoldCrystalTabIcon
import com.lunaparty.shared.ui.components.PastelCreamBackground
import com.lunaparty.shared.ui.components.rememberGoogleAccountPickerLauncher
import com.lunaparty.shared.ui.components.tabIconForIndex
import com.lunaparty.shared.ui.screens.AgencyScreen
import com.lunaparty.shared.ui.screens.CreditsScreen
import com.lunaparty.shared.ui.screens.RechargeScreen
import com.lunaparty.shared.ui.theme.CardWhite
import com.lunaparty.shared.ui.theme.LunaPartyTheme
import com.lunaparty.shared.ui.theme.RosePrimary
import com.lunaparty.shared.ui.theme.RoyalPurple
import com.lunaparty.shared.ui.theme.TextBerry
import com.lunaparty.shared.ui.theme.TextMutedPlum
import com.lunaparty.shared.ui.theme.VipGold
import com.lunaparty.shared.viewmodel.AuthGateState
import com.lunaparty.shared.viewmodel.LunaViewModel
import com.lunaparty.shared.viewmodel.LunaViewModelFactory
import kotlinx.coroutines.delay

sealed interface LunaOverlay {
    data object None : LunaOverlay
    data class LiveRoom(val room: VoiceRoom) : LunaOverlay
    data class PrivateChat(val conversationId: String, val partner: UserProfile) : LunaOverlay
    data class ProfileDetail(val targetUser: UserProfile) : LunaOverlay
    data object Recharge : LunaOverlay
    data object Agency : LunaOverlay
    data object Credits : LunaOverlay
}

class MainActivity : ComponentActivity() {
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
                        isAdminAppMode = false
                    )
                )
                LunaPartyUserApp(viewModel = vm)
            }
        }
    }
}

@Composable
fun LunaPartyUserApp(viewModel: LunaViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUserState.collectAsStateWithLifecycle()
    val pendingSession by viewModel.pendingSessionState.collectAsStateWithLifecycle()
    val isLoading by viewModel.isAuthLoading.collectAsStateWithLifecycle()
    val isSigningIn by viewModel.isSigningIn.collectAsStateWithLifecycle()
    val isRecordingVoice by viewModel.isRecordingVoice.collectAsStateWithLifecycle()
    val verificationResult by viewModel.voiceVerificationState.collectAsStateWithLifecycle()
    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()

    val launchGoogleAccountPicker = rememberGoogleAccountPickerLauncher(
        onAccountPicked = { email -> viewModel.completeSystemGoogleAccountSignIn(email) },
        onPickerUnavailableOrCancelled = { msg -> if (!msg.isNullOrBlank()) viewModel.emitMessage(msg) }
    )

    LaunchedEffect(uiMessage) {
        if (!uiMessage.isNullOrBlank()) {
            delay(3600L)
            viewModel.emitMessage(null)
        }
    }

    val gate = remember(currentUser, pendingSession, isLoading) {
        viewModel.computeAuthGateState(currentUser, pendingSession, isLoading)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (gate) {
            AuthGateState.Loading -> {
                PastelCreamBackground {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = RosePrimary)
                            Spacer(Modifier.height(12.dp))
                            Text("Entering LunaParty...", style = MaterialTheme.typography.titleMedium.copy(color = TextBerry))
                        }
                    }
                }
            }

            AuthGateState.Unauthenticated -> {
                AuthScreen(
                    isLoading = isSigningIn,
                    isGoogleConfigured = viewModel.runtimeConfig.isGoogleSignInConfigured,
                    onGoogleSignIn = {
                        viewModel.signInWithGoogle(context) { launchGoogleAccountPicker() }
                    },
                    onEmailSignIn = { email, pass, name, isSignUp ->
                        viewModel.signInWithEmail(email, pass, name, isSignUp)
                    }
                )
            }

            is AuthGateState.OnboardingRequired -> {
                OnboardingVoiceVerificationScreen(
                    defaultDisplayName = gate.session.displayName,
                    isRecordingVoice = isRecordingVoice,
                    verificationResult = verificationResult,
                    onRunVoiceVerification = { gender -> viewModel.runVoiceGenderVerification(gender) },
                    onFinalizeAccount = { name, gender, age, bio ->
                        viewModel.finalizeUserOnboarding(name, gender, age, bio)
                    },
                    onSignOut = { viewModel.signOut() }
                )
            }

            is AuthGateState.Banned -> {
                BannedAccountScreen(onSignOut = { viewModel.signOut() })
            }

            is AuthGateState.Authenticated -> {
                LunaMainShell(
                    viewModel = viewModel,
                    currentUser = gate.profile,
                    onSignOut = { viewModel.signOut() }
                )
            }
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
private fun LunaMainShell(
    viewModel: LunaViewModel,
    currentUser: UserProfile,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    var selectedTab by remember { mutableIntStateOf(0) }
    var activeOverlay by remember { mutableStateOf<LunaOverlay>(LunaOverlay.None) }
    var showEventCenterDialog by remember { mutableStateOf(false) }
    var showLeaderboardDialog by remember { mutableStateOf(false) }

    val allUsers by viewModel.usersState.collectAsStateWithLifecycle()
    val moments by viewModel.momentsState.collectAsStateWithLifecycle()
    val activeMomentComments by viewModel.activeMomentCommentsState.collectAsStateWithLifecycle()
    val rooms by viewModel.roomsState.collectAsStateWithLifecycle()
    val activeRoomSeats by viewModel.activeRoomSeatsState.collectAsStateWithLifecycle()
    val activeRoomMessages by viewModel.activeRoomMessagesState.collectAsStateWithLifecycle()
    val conversations by viewModel.conversationsState.collectAsStateWithLifecycle()
    val activePrivateMessages by viewModel.activeConversationMessagesState.collectAsStateWithLifecycle()
    val coinPackages by viewModel.coinPackagesState.collectAsStateWithLifecycle()
    val resellers by viewModel.resellersState.collectAsStateWithLifecycle()
    val topUpHistory by viewModel.topUpRequestsState.collectAsStateWithLifecycle()
    val agencies by viewModel.agenciesState.collectAsStateWithLifecycle()
    val withdrawals by viewModel.withdrawalsState.collectAsStateWithLifecycle()
    val visitors by viewModel.visitorsState.collectAsStateWithLifecycle()
    val paymentSettings by viewModel.paymentSettingsState.collectAsStateWithLifecycle()
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val matches by viewModel.matchesState.collectAsStateWithLifecycle()
    val rmsLevel by viewModel.liveMicEngine.rmsLevel.collectAsStateWithLifecycle()

    val totalUnread = remember(conversations, currentUser.userId) {
        conversations.sumOf { (it.unreadCounts[currentUser.userId] ?: 0L).toInt() }
    }

    when (val overlay = activeOverlay) {
        is LunaOverlay.LiveRoom -> {
            val liveRoom = rooms.firstOrNull { it.id == overlay.room.id } ?: overlay.room
            LiveRoomScreen(
                room = liveRoom,
                currentUser = currentUser,
                seats = activeRoomSeats,
                messages = activeRoomMessages,
                micLevel = rmsLevel,
                agoraConfigured = viewModel.runtimeConfig.isAgoraConfigured,
                onBack = {
                    viewModel.leaveRoom()
                    activeOverlay = LunaOverlay.None
                },
                onToggleSeat = { seat -> viewModel.toggleSeat(liveRoom.id, seat.seatIndex) },
                onToggleMute = { seat -> viewModel.startOrStopMicOnSeat(liveRoom.id, seat.seatIndex, enable = seat.muted) },
                onChangeBackground = { theme -> viewModel.changeRoomBackground(liveRoom, theme) },
                onSendChat = { msg -> viewModel.sendRoomChat(liveRoom.id, msg) },
                onPlayMiniGame = { game, outcome -> viewModel.sendRoomChat(liveRoom.id, "$game: $outcome") },
                onSendGift = { recId, gift, onAnim ->
                    viewModel.sendRoomGift(liveRoom.id, recId, gift)
                    onAnim(gift)
                }
            )
        }

        is LunaOverlay.PrivateChat -> {
            PrivateChatDetailScreen(
                currentUser = currentUser,
                partner = overlay.partner,
                paymentSettings = paymentSettings,
                messages = activePrivateMessages,
                onBack = {
                    viewModel.selectConversation(null)
                    activeOverlay = LunaOverlay.None
                },
                onSendMessage = { text ->
                    viewModel.sendPrivateMessage(overlay.conversationId, overlay.partner.userId, text)
                },
                onOpenRecharge = {
                    viewModel.selectConversation(null)
                    activeOverlay = LunaOverlay.Recharge
                },
                onNotify = { msg -> viewModel.emitMessage(msg) }
            )
        }

        is LunaOverlay.ProfileDetail -> {
            val liveTarget = if (overlay.targetUser.userId == currentUser.userId) currentUser
            else allUsers.firstOrNull { it.userId == overlay.targetUser.userId } ?: overlay.targetUser
            val userMoments = remember(moments, liveTarget.userId) {
                moments.filter { it.authorId == liveTarget.userId }
            }
            val userRoom = remember(rooms, liveTarget.userId) {
                rooms.firstOrNull { it.hostId == liveTarget.userId }
            }
            ProfileDetailScreen(
                profileUser = liveTarget,
                currentUser = currentUser,
                userMoments = userMoments,
                userMatches = matches,
                userRoom = userRoom,
                onBack = { activeOverlay = LunaOverlay.None },
                onPersistMedia = { uri, prefix -> viewModel.persistPickedMedia(uri, prefix) },
                onSaveFullProfile = { updated -> viewModel.updateFullProfile(updated) },
                onAddCoverPhoto = { uri -> viewModel.addGalleryPhoto(uri, isPrivateAlbum = false) },
                onRemoveCoverPhoto = { uri -> viewModel.removeGalleryPhoto(uri, isPrivateAlbum = false) },
                onAddPrivateAlbumPhoto = { uri -> viewModel.addGalleryPhoto(uri, isPrivateAlbum = true) },
                onRemovePrivateAlbumPhoto = { uri -> viewModel.removeGalleryPhoto(uri, isPrivateAlbum = true) },
                onAddTag = { tag -> viewModel.addProfileTag(tag) },
                onRemoveTag = { tag -> viewModel.removeProfileTag(tag) },
                onSaveVoiceIntro = { path -> viewModel.saveVoiceIntro(path) },
                onEnterMyRoom = {
                    if (userRoom != null) {
                        viewModel.enterRoom(userRoom.id)
                        activeOverlay = LunaOverlay.LiveRoom(userRoom)
                    } else if (liveTarget.userId == currentUser.userId) {
                        viewModel.createRoom("${currentUser.displayName}'s Party Room", "Chat", "DEFAULT") { roomId ->
                            val created = VoiceRoom(
                                id = roomId,
                                hostId = currentUser.userId,
                                hostName = currentUser.displayName,
                                hostVipLevel = currentUser.vipLevel,
                                hostBadge = currentUser.activeBadge,
                                title = "${currentUser.displayName}'s Party Room",
                                category = "Chat",
                                backgroundTheme = "DEFAULT"
                            )
                            viewModel.enterRoom(roomId)
                            activeOverlay = LunaOverlay.LiveRoom(created)
                        }
                    } else {
                        viewModel.emitMessage("${liveTarget.displayName} has no active room right now.")
                    }
                },
                onOpenAgency = { activeOverlay = LunaOverlay.Agency },
                onStartChat = {
                    viewModel.openChatWithUser(liveTarget) { cid ->
                        activeOverlay = LunaOverlay.PrivateChat(cid, liveTarget)
                    }
                },
                onFollowMatch = { viewModel.followAndMatch(liveTarget) },
                onSetRelationship = { status -> viewModel.setRelationship(liveTarget.displayName, status) },
                onNotify = { msg -> viewModel.emitMessage(msg) }
            )
        }

        is LunaOverlay.Recharge -> {
            RechargeScreen(
                currentUser = currentUser,
                paymentSettings = paymentSettings,
                packages = coinPackages,
                resellers = resellers,
                topUpHistory = topUpHistory,
                billingState = billingState,
                onBack = { activeOverlay = LunaOverlay.None },
                onGooglePlayCheckout = { pkg ->
                    if (activity != null) {
                        viewModel.startGooglePlayCoinCheckout(activity, pkg)
                    }
                },
                onSubmitOfflineTransfer = { pkg, method, ref ->
                    viewModel.submitOfflineTransferReceipt(pkg, method, ref)
                },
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
                    viewModel.openResellerChat(res) { convoId ->
                        activeOverlay = LunaOverlay.PrivateChat(convoId, partner)
                    }
                },
                onNotify = { msg -> viewModel.emitMessage(msg) },
                onClearBillingStatus = { viewModel.clearBillingStatus() }
            )
        }

        is LunaOverlay.Agency -> {
            AgencyScreen(
                currentUser = currentUser,
                agencies = agencies,
                withdrawals = withdrawals,
                onBack = { activeOverlay = LunaOverlay.None },
                onCreateAgency = { name -> viewModel.createOrJoinAgency(name, null) },
                onJoinAgency = { ag -> viewModel.createOrJoinAgency(null, ag) },
                onSubmitWithdrawal = { diamonds, method, info ->
                    viewModel.submitWithdrawal(diamonds, method, info)
                }
            )
        }

        is LunaOverlay.Credits -> {
            CreditsScreen(onBack = { activeOverlay = LunaOverlay.None })
        }

        LunaOverlay.None -> {
            val navTitles = listOf("Home", "Moments", "Rooms", "Messages", "Me")
            Scaffold(
                contentWindowInsets = WindowInsets.navigationBars,
                bottomBar = {
                    NavigationBar(containerColor = CardWhite, tonalElevation = 8.dp) {
                        navTitles.forEachIndexed { idx, label ->
                            val isSelected = selectedTab == idx
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { selectedTab = idx },
                                modifier = Modifier.testTag("bottom_tab_${label.lowercase()}"),
                                colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent),
                                icon = {
                                    if (idx == 3 && totalUnread > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = RosePrimary, contentColor = Color.White) {
                                                    Text(totalUnread.toString(), fontSize = 10.sp)
                                                }
                                            }
                                        ) {
                                            AnimatedGoldCrystalTabIcon(tabIconForIndex(idx), isSelected, label)
                                        }
                                    } else {
                                        AnimatedGoldCrystalTabIcon(tabIconForIndex(idx), isSelected, label)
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
                                viewModel.openChatWithUser(target) { cid ->
                                    activeOverlay = LunaOverlay.PrivateChat(cid, target)
                                }
                            },
                            onVideoChat = { target ->
                                val existingRoom = rooms.firstOrNull { it.hostId == target.userId }
                                if (existingRoom != null) {
                                    viewModel.enterRoom(existingRoom.id)
                                    activeOverlay = LunaOverlay.LiveRoom(existingRoom)
                                } else {
                                    viewModel.openChatWithUser(target) { cid ->
                                        activeOverlay = LunaOverlay.PrivateChat(cid, target)
                                    }
                                }
                            },
                            onSetRelationship = { partner, status ->
                                viewModel.setRelationship(partner.displayName, status)
                            },
                            onVisitProfile = { target ->
                                viewModel.visitProfile(target)
                                activeOverlay = LunaOverlay.ProfileDetail(target)
                            }
                        )

                        1 -> MomentsScreen(
                            currentUser = currentUser,
                            moments = moments,
                            activeComments = activeMomentComments,
                            onPersistMedia = { uri, prefix -> viewModel.persistPickedMedia(uri, prefix) },
                            onPublishMoment = { cap, media, type, dur -> viewModel.publishMoment(cap, media, type, dur) },
                            onLikeMoment = { post -> viewModel.likeMoment(post) },
                            onOpenComments = { id -> viewModel.openMomentComments(id) },
                            onAddComment = { post, text -> viewModel.commentOnMoment(post, text) },
                            onChatAuthor = { authorId ->
                                val target = allUsers.firstOrNull { it.userId == authorId }
                                if (target != null) {
                                    viewModel.openChatWithUser(target) { cid ->
                                        activeOverlay = LunaOverlay.PrivateChat(cid, target)
                                    }
                                }
                            }
                        )

                        2 -> RoomsScreen(
                            currentUser = currentUser,
                            rooms = rooms,
                            onEnterRoom = { room ->
                                viewModel.enterRoom(room.id)
                                activeOverlay = LunaOverlay.LiveRoom(room)
                            },
                            onCreateRoom = { title, cat, bg ->
                                viewModel.createRoom(title, cat, bg) { roomId ->
                                    val created = VoiceRoom(
                                        id = roomId,
                                        hostId = currentUser.userId,
                                        hostName = currentUser.displayName,
                                        hostVipLevel = currentUser.vipLevel,
                                        hostBadge = currentUser.activeBadge,
                                        title = title,
                                        category = cat,
                                        backgroundTheme = bg
                                    )
                                    viewModel.enterRoom(roomId)
                                    activeOverlay = LunaOverlay.LiveRoom(created)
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
                                val partnerUid = convo.participantUids.firstOrNull { it != currentUser.userId }.orEmpty()
                                val resolved = partner ?: UserProfile(
                                    id = partnerUid,
                                    userId = partnerUid,
                                    displayName = convo.participantNames[partnerUid] ?: "Member",
                                    avatarUrl = convo.participantAvatars[partnerUid] ?: ""
                                )
                                viewModel.selectConversation(convo.id)
                                activeOverlay = LunaOverlay.PrivateChat(convo.id, resolved)
                            },
                            onToggleFavorite = { convo -> viewModel.toggleFavoriteConversation(convo) }
                        )

                        else -> MeDashboardScreen(
                            currentUser = currentUser,
                            visitors = visitors,
                            onOpenProfileDetail = { activeOverlay = LunaOverlay.ProfileDetail(currentUser) },
                            onOpenRecharge = { activeOverlay = LunaOverlay.Recharge },
                            onOpenAgency = { activeOverlay = LunaOverlay.Agency },
                            onOpenCredits = { activeOverlay = LunaOverlay.Credits },
                            onOpenEventCenter = { showEventCenterDialog = true },
                            onSignOut = onSignOut
                        )
                    }
                }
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
            confirmButton = { TextButton(onClick = { showEventCenterDialog = false }) { Text("Close") } }
        )
    }

    if (showLeaderboardDialog) {
        val topHosts = remember(allUsers) { allUsers.sortedByDescending { it.diamonds }.take(8) }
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
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("#${idx + 1} ${host.displayName}", fontWeight = FontWeight.SemiBold)
                                Text("💎 ${host.diamonds}", color = RoyalPurple, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLeaderboardDialog = false }) { Text("Close") } }
        )
    }
}
