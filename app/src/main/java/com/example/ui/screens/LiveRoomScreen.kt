package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.GiftCatalogItem
import com.example.data.LunaConstants
import com.example.data.RoomMessage
import com.example.data.RoomSeat
import com.example.data.UserProfile
import com.example.data.VoiceRoom
import com.example.ui.components.AnimatedRoomBackgroundLayer
import com.example.ui.components.RoomJoinAnnouncementRow
import com.example.ui.components.VipAnimatedAvatar
import com.example.ui.theme.CrystalCyan
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipGoldLight
import kotlinx.coroutines.delay

@Composable
fun LiveRoomScreen(
    room: VoiceRoom,
    currentUser: UserProfile,
    seats: List<RoomSeat>,
    messages: List<RoomMessage>,
    micLevel: Float,
    agoraConfigured: Boolean,
    onBack: () -> Unit,
    onToggleSeat: (RoomSeat) -> Unit,
    onToggleMute: (RoomSeat) -> Unit,
    onChangeBackground: (String) -> Unit,
    onSendChat: (String) -> Unit,
    onPlayMiniGame: (gameName: String, outcome: String) -> Unit,
    onSendGift: (recipientId: String, recipientName: String, GiftCatalogItem, onAnim: (GiftCatalogItem) -> Unit) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var chatInput by remember { mutableStateOf("") }
    var showBgPicker by remember { mutableStateOf(false) }
    var showGamesDialog by remember { mutableStateOf(false) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var activeGiftCelebration by remember { mutableStateOf<GiftCatalogItem?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(activeGiftCelebration) {
        if (activeGiftCelebration != null) {
            delay(2600L)
            activeGiftCelebration = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedRoomBackgroundLayer(theme = room.backgroundTheme)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            // Top Room Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("leave_room_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Leave room", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = room.title,
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Host: ${room.hostName} • ${room.listenerCount} listening" +
                            if (agoraConfigured) " • Agora RTC" else " • Live Mic",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }
                IconButton(
                    onClick = { showBgPicker = true },
                    modifier = Modifier.testTag("room_background_picker_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = "Animated room backgrounds", tint = VipGoldLight)
                }
            }

            Spacer(Modifier.height(10.dp))

            // 8-Seat Mic Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                items(seats, key = { it.seatIndex }) { seat ->
                    val isMine = seat.occupantId == currentUser.userId
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                val hasMic = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (!hasMic && seat.occupantId.isBlank()) {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                                onToggleSeat(seat)
                            }
                            .padding(4.dp)
                    ) {
                        if (seat.occupantId.isNotBlank()) {
                            Box(contentAlignment = Alignment.Center) {
                                if (seat.speaking || (isMine && !seat.muted && micLevel > 0.15f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(CircleShape)
                                            .border(2.5.dp, CrystalCyan, CircleShape)
                                    )
                                }
                                VipAnimatedAvatar(
                                    displayName = seat.occupantName,
                                    avatarUrl = seat.occupantAvatar,
                                    vipLevel = seat.occupantVipLevel,
                                    animatedFrame = seat.occupantFrame,
                                    online = false,
                                    size = 46.dp
                                )
                                if (seat.muted) {
                                    Icon(
                                        imageVector = Icons.Filled.MicOff,
                                        contentDescription = "Muted",
                                        tint = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(RosePrimary)
                                            .padding(2.dp)
                                    )
                                }
                            }
                            Text(
                                text = seat.occupantName,
                                color = Color.White,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Mic, contentDescription = "Take seat", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(20.dp))
                            }
                            Text(
                                text = "Seat ${seat.seatIndex + 1}",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Live Room Chat & Join Announcements
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black.copy(alpha = 0.25f))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    when (msg.type) {
                        "ENTRY" -> RoomJoinAnnouncementRow(msg = msg)
                        "GIFT" -> {
                            Surface(
                                color = RosePrimary.copy(alpha = 0.32f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "🎁 ${msg.senderName} ${msg.text}",
                                    color = VipGoldLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        "GAME" -> {
                            Surface(
                                color = RoyalPurple.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "${msg.senderName}: ${msg.text}",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = "${msg.senderName}: ${msg.text}",
                                color = Color.White,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Bottom Action Bar: Chat input, Mute button (if seated), Mini-Games, Gifts
            val mySeat = seats.firstOrNull { it.occupantId == currentUser.userId }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    placeholder = { Text("Say hi (no URLs/@)...", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = RosePrimary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.35f)
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (chatInput.isNotBlank()) {
                            onSendChat(chatInput)
                            chatInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(RosePrimary)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send room message", tint = Color.White)
                }
                if (mySeat != null) {
                    IconButton(
                        onClick = { onToggleMute(mySeat) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (mySeat.muted) Color.DarkGray else CrystalCyan)
                    ) {
                        Icon(
                            imageVector = if (mySeat.muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = "Toggle mic",
                            tint = Color.White
                        )
                    }
                }
                IconButton(
                    onClick = { showGamesDialog = true },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(RoyalPurple)
                ) {
                    Icon(Icons.Filled.Casino, contentDescription = "Mini games", tint = Color.White)
                }
                IconButton(
                    onClick = { showGiftSheet = true },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(VipGold)
                        .testTag("room_gift_button")
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = "Send gift", tint = Color.Black)
                }
            }
        }

        // Animated Gift Celebration Overlay
        AnimatedVisibility(
            visible = activeGiftCelebration != null,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            activeGiftCelebration?.let { gift ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.horizontalGradient(listOf(RosePrimary, RoyalPurple, VipGold))
                        )
                        .padding(horizontal = 28.dp, vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(gift.emoji, fontSize = 52.sp)
                        Text(
                            text = "${gift.name} Sent!",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "+${gift.diamondsEarned} Diamonds to host",
                            color = VipGoldLight,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }

    if (showBgPicker) {
        val isVip5Plus = currentUser.vipLevel >= 5L
        AlertDialog(
            onDismissRequest = { showBgPicker = false },
            title = { Text("Animated Room Backgrounds") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isVip5Plus) "VIP 5+ Unlocked: All animated backgrounds available!"
                        else "Requires VIP 5+ badge or explicit Admin unlock.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    LunaConstants.ROOM_BACKGROUNDS.forEach { bg ->
                        val unlocked = bg == "DEFAULT" || isVip5Plus || bg in currentUser.unlockedRoomBackgrounds
                        Button(
                            onClick = {
                                onChangeBackground(bg)
                                if (unlocked) showBgPicker = false
                            },
                            enabled = unlocked,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (room.backgroundTheme == bg) RosePrimary else RoyalPurple
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (unlocked) bg else "$bg 🔒 (VIP 5+ / Admin)")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showBgPicker = false }) { Text("Close") } }
        )
    }

    if (showGamesDialog) {
        AlertDialog(
            onDismissRequest = { showGamesDialog = false },
            title = { Text("Party Mini-Games") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val roll = (1..6).random()
                            onPlayMiniGame("Ludo Dice", "rolled a $roll! 🎯")
                            showGamesDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("🎲 Roll Ludo Dice") }
                    Button(
                        onClick = {
                            val prize = listOf("Lucky Star ⭐", "Golden Mic 🎤", "Party Crown 👑", "Rose Bouquet 🌹").random()
                            onPlayMiniGame("Lucky Spin", "spun $prize!")
                            showGamesDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("🎡 Spin Lucky Wheel") }
                    Button(
                        onClick = {
                            val prompt = listOf("Sing 5 seconds!", "Share a funny story!", "Compliment the host!").random()
                            onPlayMiniGame("Truth or Dare", "drew: $prompt")
                            showGamesDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VipGold),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("🔥 Truth or Dare", color = Color.Black) }
                }
            },
            confirmButton = { TextButton(onClick = { showGamesDialog = false }) { Text("Close") } }
        )
    }

    if (showGiftSheet) {
        AlertDialog(
            onDismissRequest = { showGiftSheet = false },
            title = { Text("Send Gift (Balance: ${currentUser.coins} Coins)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LunaConstants.GIFT_CATALOG.forEach { gift ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFFFF4F8),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSendGift(room.hostId, room.hostName, gift) { sent ->
                                        activeGiftCelebration = sent
                                    }
                                    showGiftSheet = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(gift.emoji, fontSize = 24.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(gift.name, fontWeight = FontWeight.Bold)
                                        Text("+${gift.diamondsEarned} Diamonds for host", fontSize = 11.sp, color = RoyalPurple)
                                    }
                                }
                                Text("${gift.coins} Coins", fontWeight = FontWeight.ExtraBold, color = RosePrimary)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showGiftSheet = false }) { Text("Close") } }
        )
    }
}
