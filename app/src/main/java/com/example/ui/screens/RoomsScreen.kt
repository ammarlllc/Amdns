package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserProfile
import com.example.data.VoiceRoom
import com.example.ui.theme.CardBorderPink
import com.example.ui.theme.CardWhite
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextBerry
import com.example.ui.theme.TextMutedPlum
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipGoldLight

@Composable
fun RoomsScreen(
    currentUser: UserProfile,
    rooms: List<VoiceRoom>,
    onEnterRoom: (VoiceRoom) -> Unit,
    onCreateRoom: (title: String, bio: String, category: String, bgTheme: String) -> Unit,
    onOpenEventCenter: () -> Unit,
    onOpenLeaderboard: () -> Unit
) {
    val topTabs = listOf("Recommend", "Video", "New")
    var selectedTopTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf("All") }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filteredRooms = remember(rooms, selectedTopTab, selectedCategory, searchQuery) {
        rooms
            .filter { room ->
                when (selectedTopTab) {
                    1 -> room.category == "Video"
                    else -> true
                }
            }
            .filter { room ->
                selectedCategory == "All" || room.category.equals(selectedCategory, ignoreCase = true)
            }
            .filter { room ->
                searchQuery.isBlank() ||
                    room.title.contains(searchQuery, ignoreCase = true) ||
                    room.hostName.contains(searchQuery, ignoreCase = true)
            }
            .let { list ->
                if (selectedTopTab == 2) list.sortedByDescending { it.createdAt?.seconds ?: 0L }
                else list.sortedByDescending { it.listenerCount }
            }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top tabs + Search, Globe, Create-Room, Leaderboard Trophy icons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TabRow(
                selectedTabIndex = selectedTopTab,
                containerColor = Color.Transparent,
                contentColor = RosePrimary,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTopTab]),
                        height = 3.dp,
                        color = RosePrimary
                    )
                },
                divider = {},
                modifier = Modifier.weight(1f)
            ) {
                topTabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTopTab == idx,
                        onClick = { selectedTopTab = idx },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTopTab == idx) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp,
                                color = if (selectedTopTab == idx) TextBerry else TextMutedPlum
                            )
                        }
                    )
                }
            }
            IconButton(onClick = { showSearch = !showSearch }, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Filled.Search, contentDescription = "Search rooms", tint = TextBerry)
            }
            IconButton(onClick = { selectedCategory = "All" }, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Filled.Public, contentDescription = "All regions", tint = RoyalPurple)
            }
            IconButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier
                    .size(38.dp)
                    .testTag("create_room_button")
            ) {
                Icon(Icons.Filled.AddCircleOutline, contentDescription = "Create Voice Room", tint = RosePrimary)
            }
            IconButton(onClick = onOpenLeaderboard, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = "Leaderboard", tint = VipGold)
            }
        }

        AnimatedVisibility(visible = showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search live voice rooms...") },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Event Center Banner
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                        .clickable(onClick = onOpenEventCenter)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_event_banner),
                            contentDescription = "Event Center Banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0x99301032), Color.Transparent)
                                    )
                                )
                                .padding(16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column {
                                Text(
                                    text = "EVENT CENTER",
                                    color = VipGoldLight,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Voice Party Carnival",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Win VIP frames & Diamonds",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Promotional Horizontal Slider Banner
            item {
                val promos = listOf(
                    Triple("VIP 5+ Animated Frames", "Unlock glowing room backgrounds & entry effects", Brush.horizontalGradient(listOf(VipGold, RosePrimary))),
                    Triple("Voice Pack Studio", "Official, Creator, Partner & Reseller MP3 entries", Brush.horizontalGradient(listOf(RoyalPurple, Color(0xFFEC4899)))),
                    Triple("Agency Diamonds", "Host parties, earn Diamonds & cash out anytime", Brush.horizontalGradient(listOf(Color(0xFF0EA5E9), RoyalPurple)))
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(promos) { (title, sub, brush) ->
                        Box(
                            modifier = Modifier
                                .width(248.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(brush)
                                .padding(14.dp)
                        ) {
                            Column {
                                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(Modifier.height(2.dp))
                                Text(sub, color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // Category Pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All", "Chat", "Families", "Friendship", "Trending")) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            if (filteredRooms.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CardBorderPink, RoundedCornerShape(22.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No Live Rooms Active", style = MaterialTheme.typography.titleLarge.copy(color = TextBerry))
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Start a live voice party room with the + button above!",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum)
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { showCreateDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text("Create Voice Room")
                            }
                        }
                    }
                }
            } else {
                items(filteredRooms, key = { it.id }) { room ->
                    RoomListCard(room = room, onClick = { onEnterRoom(room) })
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("${currentUser.displayName}'s Party Room") }
        var bio by remember { mutableStateOf("Chill vibes, music & open mic seats!") }
        var category by remember { mutableStateOf("Chat") }
        var bgTheme by remember { mutableStateOf("DEFAULT") }
        val allowedBgs = listOf("DEFAULT") +
            if (currentUser.vipLevel >= 5L) listOf("ROSE_GALAXY", "GOLDEN_PALACE", "AURORA_DREAM", "NEON_CLUB")
            else currentUser.unlockedRoomBackgrounds

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Live Voice Room") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Room Title") }, singleLine = true)
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Host Bio / Topic") }, singleLine = true)
                    Text("Category", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Chat", "Families", "Friendship", "Trending", "Video")) { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    Text("Animated Room Background (VIP 5+ or Admin Grant)", style = MaterialTheme.typography.labelSmall, color = TextMutedPlum)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(allowedBgs.distinct()) { bg ->
                            FilterChip(selected = bgTheme == bg, onClick = { bgTheme = bg }, label = { Text(bg) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateRoom(title, bio, category, bgTheme)
                        showCreateDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) {
                    Text("Go Live")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun RoomListCard(room: VoiceRoom, onClick: () -> Unit) {
    val infinite = rememberInfiniteTransition(label = "wavePulse")
    val waveAlpha by infinite.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), repeatMode = RepeatMode.Reverse),
        label = "waveAlpha"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorderPink, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("room_card_${room.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_room_cover),
                contentDescription = "${room.title} cover",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(82.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = room.title,
                        style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(color = VipGoldLight, shape = RoundedCornerShape(50)) {
                        Text(
                            text = "Lv.${room.roomLevel}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextBerry,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = room.hostBio,
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = Color(0xFFF3EBFF), shape = RoundedCornerShape(50)) {
                        Text(
                            text = room.category,
                            color = RoyalPurple,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = "Active listeners",
                            tint = RosePrimary.copy(alpha = waveAlpha),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${room.listenerCount}",
                            color = RosePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
