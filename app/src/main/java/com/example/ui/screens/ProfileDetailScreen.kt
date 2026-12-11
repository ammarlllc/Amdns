package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.lunaparty.shared.R as SharedR
import com.lunaparty.shared.core.VoiceIntroManager
import com.lunaparty.shared.data.MomentPost
import com.lunaparty.shared.data.UserMatch
import com.lunaparty.shared.data.UserProfile
import com.lunaparty.shared.data.VoiceRoom
import com.lunaparty.shared.ui.components.GenderAgePill
import com.lunaparty.shared.ui.components.VipAnimatedAvatar
import com.lunaparty.shared.ui.components.VipOrRoleBadge
import com.lunaparty.shared.ui.theme.CardBorderPink
import com.lunaparty.shared.ui.theme.CardWhite
import com.lunaparty.shared.ui.theme.CrystalCyan
import com.lunaparty.shared.ui.theme.OnlineGreen
import com.lunaparty.shared.ui.theme.RosePrimary
import com.lunaparty.shared.ui.theme.RoseSoftContainer
import com.lunaparty.shared.ui.theme.RoyalPurple
import com.lunaparty.shared.ui.theme.TextBerry
import com.lunaparty.shared.ui.theme.TextMutedPlum
import com.lunaparty.shared.ui.theme.VipGold
import com.lunaparty.shared.ui.theme.VipGoldDark
import com.lunaparty.shared.ui.theme.VipGoldLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileDetailScreen(
    profileUser: UserProfile,
    currentUser: UserProfile,
    userMoments: List<MomentPost>,
    userMatches: List<UserMatch>,
    userRoom: VoiceRoom?,
    onBack: () -> Unit,
    onPersistMedia: (Uri, String) -> Pair<String, String>,
    onSaveFullProfile: (UserProfile) -> Unit,
    onAddCoverPhoto: (String) -> Unit,
    onRemoveCoverPhoto: (String) -> Unit,
    onAddPrivateAlbumPhoto: (String) -> Unit,
    onRemovePrivateAlbumPhoto: (String) -> Unit,
    onAddTag: (String) -> Unit,
    onRemoveTag: (String) -> Unit,
    onSaveVoiceIntro: (String) -> Unit,
    onEnterMyRoom: () -> Unit,
    onOpenAgency: () -> Unit,
    onStartChat: () -> Unit,
    onFollowMatch: () -> Unit,
    onSetRelationship: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler { onBack() }
    val isOwnProfile = profileUser.userId == currentUser.userId
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val listState = rememberLazyListState()
    val showStickyTopBar by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 380 }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCoverIndex by remember { mutableIntStateOf(0) }
    var showEditSheet by remember { mutableStateOf(false) }
    var showAddTagDialog by remember { mutableStateOf(false) }
    var showVoiceIntroDialog by remember { mutableStateOf(false) }
    var previewPhotoUri by remember { mutableStateOf<String?>(null) }
    var showRelationshipDialog by remember { mutableStateOf(false) }

    val voiceManager = remember { VoiceIntroManager() }
    var isPlayingIntro by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { voiceManager.release() }
    }

    val coverGallery = remember(profileUser.coverPhotos, profileUser.avatarUrl) {
        val list = profileUser.coverPhotos.toMutableList()
        if (profileUser.avatarUrl.isNotBlank() && profileUser.avatarUrl !in list) {
            list.add(0, profileUser.avatarUrl)
        }
        list.toList()
    }
    val activeHeroPhoto = coverGallery.getOrNull(selectedCoverIndex.coerceIn(0, (coverGallery.size - 1).coerceAtLeast(0)))

    val coverPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val (persisted, _) = onPersistMedia(uri, "cover")
            onAddCoverPhoto(persisted)
        }
    }

    val privateAlbumPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val (persisted, _) = onPersistMedia(uri, "album")
            onAddPrivateAlbumPhoto(persisted)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding()
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = if (isOwnProfile) 28.dp else 88.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Hero Cover Section (Matches SUGO Reference)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                ) {
                    if (!activeHeroPhoto.isNullOrBlank()) {
                        AsyncImage(
                            model = activeHeroPhoto,
                            contentDescription = "${profileUser.displayName} cover",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = SharedR.drawable.img_welcome_hero),
                            contentDescription = "Default profile cover",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Top & Bottom Scrim
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x66000000),
                                        Color.Transparent,
                                        Color(0x99000000)
                                    )
                                )
                            )
                    )

                    // Top Hero Overlay Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0x55000000))
                                .testTag("profile_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(profileUser.userId))
                                    onNotify("Profile ID copied: ${profileUser.userId}")
                                },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x55000000))
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "Share profile ID", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            if (isOwnProfile) {
                                IconButton(
                                    onClick = { showEditSheet = true },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x55000000))
                                        .testTag("profile_edit_button")
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    // Bottom Hero Controls: Voice Intro Pill + Thumbnail Strip
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        val hasVoiceIntro = profileUser.voiceIntroUrl.isNotBlank()
                        if (isOwnProfile || hasVoiceIntro) {
                            Surface(
                                color = Color(0x99111111),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clickable {
                                        if (hasVoiceIntro && !isOwnProfile) {
                                            if (isPlayingIntro) {
                                                voiceManager.stopPlaying()
                                                isPlayingIntro = false
                                            } else {
                                                isPlayingIntro = true
                                                voiceManager.play(
                                                    uriOrPath = profileUser.voiceIntroUrl,
                                                    onFinished = { isPlayingIntro = false },
                                                    onError = {
                                                        isPlayingIntro = false
                                                        onNotify("Voice intro unavailable on this device.")
                                                    }
                                                )
                                            }
                                        } else if (hasVoiceIntro && isOwnProfile) {
                                            showVoiceIntroDialog = true
                                        } else {
                                            showVoiceIntroDialog = true
                                        }
                                    }
                                    .testTag("voice_intro_pill")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingIntro) Icons.Filled.Stop else Icons.Filled.GraphicEq,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            isPlayingIntro -> "Playing Voice Intro..."
                                            hasVoiceIntro -> "Play Voice Intro >"
                                            else -> "Add Voice Intro >"
                                        },
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isOwnProfile) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0x99181818))
                                            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                            .clickable {
                                                coverPhotoPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Add cover photo", tint = Color.White)
                                    }
                                }
                            }
                            itemsIndexed(coverGallery) { idx, photo ->
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(
                                            width = if (idx == selectedCoverIndex) 2.dp else 1.dp,
                                            color = if (idx == selectedCoverIndex) Color.White else Color.White.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedCoverIndex = idx }
                                ) {
                                    AsyncImage(
                                        model = photo,
                                        contentDescription = "Cover photo ${idx + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Identity & VIP Crest Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = profileUser.displayName,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = TextBerry,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(6.dp))
                            val flag = if (profileUser.nationality.contains("Pakistan", ignoreCase = true)) "🇵🇰" else "🌍"
                            Text(flag, fontSize = 18.sp)
                        }

                        Spacer(Modifier.height(6.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (profileUser.gender != "ADMIN") {
                                GenderAgePill(gender = profileUser.gender, age = profileUser.age)
                            }
                            if (profileUser.roomLevelBadge <= 3L) {
                                Surface(color = Color(0xFF2DD4BF), shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = "New",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Surface(color = Color(0xFF60A5FA), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "▲ ${profileUser.roomLevelBadge}",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Surface(color = Color(0xFFE5E7EB), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "☆ ${profileUser.honorPoints}",
                                    color = TextBerry,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            VipOrRoleBadge(vipLevel = profileUser.vipLevel, activeBadge = "")
                        }
                    }

                    Spacer(Modifier.width(10.dp))
                    VipAnimatedAvatar(
                        displayName = profileUser.displayName,
                        avatarUrl = profileUser.avatarUrl,
                        vipLevel = profileUser.vipLevel,
                        animatedFrame = profileUser.animatedAvatarFrame.ifBlank { if (profileUser.vipLevel >= 3L) "ROSE_CRYSTAL" else "" },
                        online = profileUser.online,
                        size = 64.dp
                    )
                }
            }

            // 3. Profile / Honor / Moment / Relationships Tabs
            item {
                val tabTitles = listOf("Profile", "Honor", "Moment ${userMoments.size}", "Relationships")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    tabTitles.forEachIndexed { idx, title ->
                        val active = selectedTab == idx
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { selectedTab = idx }
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = title,
                                fontSize = 14.sp,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (active) TextBerry else TextMutedPlum,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(34.dp)
                                    .height(2.5.dp)
                                    .background(if (active) TextBerry else Color.Transparent, RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }
                HorizontalDivider(color = Color(0xFFF1ECEF))
            }

            // 4. Tab Content
            when (selectedTab) {
                0 -> {
                    // Shortcut Cards ("My room" + "Families")
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.horizontalGradient(listOf(Color(0xFFF3E8FF), Color(0xFFFCE7F3))))
                                    .clickable(onClick = onEnterMyRoom)
                                    .padding(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
                                    Image(
                                        painter = painterResource(id = SharedR.drawable.img_room_cover),
                                        contentDescription = "My room",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = if (isOwnProfile) "My room" else "Party room",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = TextBerry
                                        )
                                        Text(
                                            text = "👤 ${userRoom?.listenerCount ?: 0}",
                                            fontSize = 11.sp,
                                            color = TextMutedPlum
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.horizontalGradient(listOf(Color(0xFFE0F2FE), Color(0xFFF0F9FF))))
                                    .clickable(onClick = onOpenAgency)
                                    .padding(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF3B82F6)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.HomeWork, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Families",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = TextBerry
                                        )
                                        Text(
                                            text = "🪙 Earn Coins",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = VipGoldDark
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Private album section
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Private album", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextBerry)
                                Text("${profileUser.privateAlbum.size} >", fontSize = 13.sp, color = TextMutedPlum)
                            }
                            Spacer(Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (isOwnProfile) {
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFF5F3F7))
                                                .clickable {
                                                    privateAlbumPicker.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = "Add private album photo", tint = TextMutedPlum)
                                        }
                                    }
                                }
                                items(profileUser.privateAlbum) { photo ->
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { previewPhotoUri = photo }
                                    ) {
                                        AsyncImage(
                                            model = photo,
                                            contentDescription = "Private photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        if (isOwnProfile) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(3.dp)
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0x99000000))
                                                    .clickable { onRemovePrivateAlbumPhoto(photo) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Filled.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(11.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = Color(0xFFF3EFF5), modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                    }

                    // Profile Tags Section
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Profile Tags", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextBerry)
                                Text("${profileUser.profileTags.size}/10 >", fontSize = 13.sp, color = TextMutedPlum)
                            }
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                profileUser.profileTags.forEach { tag ->
                                    Surface(
                                        color = Color(0xFFF5F3F7),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text("💌 $tag", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextBerry)
                                            if (isOwnProfile) {
                                                Spacer(Modifier.width(5.dp))
                                                Icon(
                                                    Icons.Filled.Close,
                                                    contentDescription = "Remove $tag",
                                                    tint = TextMutedPlum,
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clickable { onRemoveTag(tag) }
                                                )
                                            }
                                        }
                                    }
                                }
                                if (isOwnProfile && profileUser.profileTags.size < 10) {
                                    Surface(
                                        color = Color(0xFFF5F3F7),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.clickable { showAddTagDialog = true }
                                    ) {
                                        Text(
                                            text = "+ Add a tag",
                                            fontSize = 12.sp,
                                            color = TextMutedPlum,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = Color(0xFFF3EFF5), modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                    }

                    // Information Section (Exact SUGO List)
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Information", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextBerry)
                                if (isOwnProfile) {
                                    TextButton(onClick = { showEditSheet = true }) {
                                        Text("Edit", color = RosePrimary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            if (profileUser.bio.isNotBlank()) {
                                Text(
                                    text = profileUser.bio,
                                    fontSize = 13.sp,
                                    color = TextMutedPlum
                                )
                            }

                            // ID with copy button
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = TextMutedPlum, modifier = Modifier.size(19.dp))
                                Spacer(Modifier.width(12.dp))
                                Text("ID ${profileUser.userId}", fontSize = 14.sp, color = TextBerry, fontWeight = FontWeight.Medium)
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    Icons.Filled.ContentCopy,
                                    contentDescription = "Copy ID",
                                    tint = TextMutedPlum,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable {
                                            clipboard.setText(AnnotatedString(profileUser.userId))
                                            onNotify("ID copied: ${profileUser.userId}")
                                        }
                                )
                            }

                            InfoDetailRow(Icons.Filled.Height, "Height", profileUser.heightCm.ifBlank { "Not set" })
                            InfoDetailRow(Icons.Filled.MonitorWeight, "Weight", profileUser.weightKg.ifBlank { "Not set" })
                            InfoDetailRow(Icons.Filled.Work, "Field", profileUser.fieldOfWork.ifBlank { "Not set" })
                            InfoDetailRow(Icons.Filled.Badge, "Occupation", profileUser.occupation.ifBlank { "Not set" })
                            InfoDetailRow(Icons.Filled.Public, "Nationality", profileUser.nationality.ifBlank { "Pakistan" })
                            InfoDetailRow(Icons.Filled.LocationOn, "Current Address", profileUser.currentAddress.ifBlank { "Pakistan" })
                            InfoDetailRow(Icons.Filled.Cake, "Birthday", profileUser.birthday.ifBlank { "Not set" })
                        }
                    }
                }

                1 -> {
                    // HONOR TAB
                    item {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8EB)),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, VipGold, RoundedCornerShape(18.dp))
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = VipGoldDark, modifier = Modifier.size(34.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text("VIP Level ${profileUser.vipLevel}", fontWeight = FontWeight.ExtraBold, color = TextBerry, fontSize = 16.sp)
                                        Text("Honor Points: ${profileUser.honorPoints}", fontSize = 12.sp, color = TextMutedPlum)
                                    }
                                }
                            }

                            if (profileUser.activeBadge.isNotBlank() || profileUser.badges.isNotEmpty()) {
                                Text("Earned Badges", fontWeight = FontWeight.Bold, color = TextBerry)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    (listOf(profileUser.activeBadge) + profileUser.badges).filter { it.isNotBlank() }.distinct().forEach { badge ->
                                        VipOrRoleBadge(vipLevel = 0L, activeBadge = badge)
                                    }
                                }
                            }

                            Text("Unlocked Animated Room Themes", fontWeight = FontWeight.Bold, color = TextBerry)
                            val bgs = if (profileUser.vipLevel >= 5L) listOf("ROSE_GALAXY", "GOLDEN_PALACE", "AURORA_DREAM", "NEON_CLUB")
                            else profileUser.unlockedRoomBackgrounds
                            if (bgs.isEmpty()) {
                                Text("Reach VIP 5 or receive Admin grants to unlock animated room themes.", fontSize = 13.sp, color = TextMutedPlum)
                            } else {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    bgs.forEach { bg ->
                                        Surface(color = Color(0xFFF3EBFF), shape = RoundedCornerShape(50)) {
                                            Text(bg, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalPurple, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // MOMENT TAB
                    if (userMoments.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("No Moments shared yet.", color = TextMutedPlum)
                            }
                        }
                    } else {
                        items(userMoments, key = { it.id }) { post ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardWhite),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                                    .border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    if (post.caption.isNotBlank()) {
                                        Text(post.caption, color = TextBerry, fontSize = 14.sp)
                                        Spacer(Modifier.height(8.dp))
                                    }
                                    if (post.mediaType == "PHOTO" && post.mediaUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = post.mediaUrl,
                                            contentDescription = "Moment photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(180.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Spacer(Modifier.height(8.dp))
                                    }
                                    Text(
                                        text = "❤️ ${post.likesCount}  •  💬 ${post.commentsCount}",
                                        fontSize = 12.sp,
                                        color = TextMutedPlum
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    // RELATIONSHIPS TAB
                    item {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (profileUser.relationshipStatus.isNotBlank()) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = RoseSoftContainer),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = RosePrimary)
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(profileUser.relationshipStatus, fontWeight = FontWeight.ExtraBold, color = RosePrimary)
                                            Text("Partner: ${profileUser.relationshipPartnerName}", fontSize = 13.sp, color = TextBerry)
                                        }
                                    }
                                }
                            } else {
                                Text("No active CP / Bestie relationship set yet.", color = TextMutedPlum, fontSize = 13.sp)
                            }

                            if (!isOwnProfile) {
                                OutlinedButton(
                                    onClick = { showRelationshipDialog = true },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Request CP / Bestie / Couple Badge")
                                }
                            }

                            Text("Matches (${userMatches.size})", fontWeight = FontWeight.Bold, color = TextBerry)
                            if (userMatches.isEmpty()) {
                                Text("No matches yet.", fontSize = 13.sp, color = TextMutedPlum)
                            } else {
                                userMatches.forEach { m ->
                                    val otherName = if (m.userAId == profileUser.userId) m.userBName else m.userAName
                                    Surface(
                                        color = Color(0xFFFDF7FA),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().border(1.dp, CardBorderPink, RoundedCornerShape(14.dp))
                                    ) {
                                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Star, contentDescription = null, tint = VipGold)
                                            Spacer(Modifier.width(8.dp))
                                            Text(otherName, fontWeight = FontWeight.SemiBold, color = TextBerry)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Top Header when scrolled (Matches Screenshot 2)
        if (showStickyTopBar) {
            Surface(
                color = Color.White,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextBerry)
                    }
                    VipAnimatedAvatar(
                        displayName = profileUser.displayName,
                        avatarUrl = profileUser.avatarUrl,
                        vipLevel = profileUser.vipLevel,
                        animatedFrame = profileUser.animatedAvatarFrame,
                        online = false,
                        size = 32.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = profileUser.displayName,
                        fontWeight = FontWeight.Bold,
                        color = TextBerry,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(onClick = {
                        clipboard.setText(AnnotatedString(profileUser.userId))
                        onNotify("ID copied: ${profileUser.userId}")
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = "Share", tint = TextBerry)
                    }
                    if (isOwnProfile) {
                        IconButton(onClick = { showEditSheet = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = TextBerry)
                        }
                    }
                }
            }
        }

        // Bottom Bar when viewing ANOTHER user's profile
        if (!isOwnProfile) {
            Surface(
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onFollowMatch,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = RosePrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Match", color = RosePrimary, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onStartChat,
                        colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Icon(Icons.Filled.ChatBubble, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Message", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Full Edit Profile Dialog
    if (showEditSheet) {
        FullEditProfileDialog(
            user = profileUser,
            onDismiss = { showEditSheet = false },
            onPersistMedia = onPersistMedia,
            onSave = { updated ->
                onSaveFullProfile(updated)
                showEditSheet = false
            }
        )
    }

    // Add Profile Tag Dialog
    if (showAddTagDialog) {
        var customTag by remember { mutableStateOf("") }
        val presets = listOf("Romance", "Music", "Gaming", "Voice Chat", "Night Owl", "Travel", "Anime", "Movies")
        AlertDialog(
            onDismissRequest = { showAddTagDialog = false },
            title = { Text("Add Profile Tag") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = customTag,
                        onValueChange = { customTag = it.take(24) },
                        label = { Text("Custom Tag") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        presets.forEach { p ->
                            Surface(
                                color = Color(0xFFF3EBFF),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.clickable {
                                    onAddTag(p)
                                    showAddTagDialog = false
                                }
                            ) {
                                Text(p, fontSize = 12.sp, color = RoyalPurple, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customTag.isNotBlank()) {
                            onAddTag(customTag)
                            showAddTagDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddTagDialog = false }) { Text("Cancel") } }
        )
    }

    // Voice Intro Recorder Dialog
    if (showVoiceIntroDialog) {
        var isRecording by remember { mutableStateOf(false) }
        var recordedUri by remember { mutableStateOf(profileUser.voiceIntroUrl) }
        val micPermLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                voiceManager.startRecording(context, profileUser.userId).onSuccess {
                    isRecording = true
                }.onFailure {
                    onNotify("Could not start voice recording.")
                }
            } else {
                onNotify("Microphone permission is needed for Voice Intro.")
            }
        }

        AlertDialog(
            onDismissRequest = {
                if (isRecording) voiceManager.stopRecording(discard = true)
                voiceManager.stopPlaying()
                showVoiceIntroDialog = false
            },
            title = { Text("Voice Intro") },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isRecording) "Recording... Speak naturally to introduce yourself!"
                        else "Record a quick voice clip visitors can play on your profile.",
                        fontSize = 13.sp,
                        color = TextMutedPlum
                    )
                    Button(
                        onClick = {
                            if (isRecording) {
                                val saved = voiceManager.stopRecording(discard = false)
                                isRecording = false
                                if (saved != null) recordedUri = saved
                            } else {
                                val hasMic = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasMic) {
                                    voiceManager.startRecording(context, profileUser.userId).onSuccess {
                                        isRecording = true
                                    }
                                } else {
                                    micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isRecording) RoyalPurple else RosePrimary),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isRecording) "Stop Recording" else "Start Recording")
                    }
                    if (recordedUri.isNotBlank() && !isRecording) {
                        OutlinedButton(
                            onClick = {
                                voiceManager.play(
                                    uriOrPath = recordedUri,
                                    onFinished = {},
                                    onError = { onNotify("Unable to preview recording.") }
                                )
                            },
                            shape = RoundedCornerShape(50)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Preview Clip")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isRecording) {
                            val saved = voiceManager.stopRecording(discard = false)
                            if (saved != null) recordedUri = saved
                        }
                        if (recordedUri.isNotBlank()) {
                            onSaveVoiceIntro(recordedUri)
                        }
                        showVoiceIntroDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    if (isRecording) voiceManager.stopRecording(discard = true)
                    showVoiceIntroDialog = false
                }) { Text("Cancel") }
            }
        )
    }

    if (showRelationshipDialog) {
        AlertDialog(
            onDismissRequest = { showRelationshipDialog = false },
            title = { Text("Relationship with ${profileUser.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("COUPLE" to "Couple 💞", "BESTIE" to "Bestie ✨", "CP" to "CP 👑").forEach { (code, title) ->
                        OutlinedButton(
                            onClick = {
                                onSetRelationship(code)
                                showRelationshipDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(title) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showRelationshipDialog = false }) { Text("Close") } }
        )
    }

    previewPhotoUri?.let { photo ->
        Dialog(onDismissRequest = { previewPhotoUri = null }) {
            Card(shape = RoundedCornerShape(20.dp)) {
                AsyncImage(
                    model = photo,
                    contentDescription = "Photo preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(360.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoDetailRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = TextMutedPlum, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            text = "$label $value",
            fontSize = 14.sp,
            color = TextBerry,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun FullEditProfileDialog(
    user: UserProfile,
    onDismiss: () -> Unit,
    onPersistMedia: (Uri, String) -> Pair<String, String>,
    onSave: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(user.displayName) }
    var age by remember { mutableStateOf(user.age.toString()) }
    var bio by remember { mutableStateOf(user.bio) }
    var avatarUrl by remember { mutableStateOf(user.avatarUrl) }
    var height by remember { mutableStateOf(user.heightCm) }
    var weight by remember { mutableStateOf(user.weightKg) }
    var field by remember { mutableStateOf(user.fieldOfWork) }
    var occupation by remember { mutableStateOf(user.occupation) }
    var nationality by remember { mutableStateOf(user.nationality) }
    var address by remember { mutableStateOf(user.currentAddress) }
    var birthday by remember { mutableStateOf(user.birthday) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val (persisted, _) = onPersistMedia(uri, "avatar")
            avatarUrl = persisted
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    VipAnimatedAvatar(name, avatarUrl, user.vipLevel, user.animatedAvatarFrame, online = false, size = 50.dp)
                    OutlinedButton(
                        onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        shape = RoundedCornerShape(50)
                    ) { Text("Change Avatar") }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = age, onValueChange = { age = it.filter { c -> c.isDigit() }.take(2) }, label = { Text("Age") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height (e.g. 170cm)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (e.g. 63kg)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = field, onValueChange = { field = it }, label = { Text("Field (e.g. Developer)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = occupation, onValueChange = { occupation = it }, label = { Text("Occupation") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nationality, onValueChange = { nationality = it }, label = { Text("Nationality") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Current Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = birthday, onValueChange = { birthday = it }, label = { Text("Birthday (e.g. 12/09)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        user.copy(
                            displayName = name,
                            age = age.toLongOrNull()?.coerceIn(18L, 80L) ?: user.age,
                            bio = bio,
                            avatarUrl = avatarUrl,
                            heightCm = height,
                            weightKg = weight,
                            fieldOfWork = field,
                            occupation = occupation,
                            nationality = nationality,
                            currentAddress = address,
                            birthday = birthday
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
            ) { Text("Save Profile") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
