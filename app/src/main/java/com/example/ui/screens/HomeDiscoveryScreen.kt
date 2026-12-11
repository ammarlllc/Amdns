package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.ui.components.GenderAgePill
import com.example.ui.components.VipAnimatedAvatar
import com.example.ui.components.VipOrRoleBadge
import com.example.ui.theme.CardBorderPink
import com.example.ui.theme.CardWhite
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.RoseSoftContainer
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextBerry
import com.example.ui.theme.TextMutedPlum

@Composable
fun HomeDiscoveryScreen(
    currentUser: UserProfile,
    allUsers: List<UserProfile>,
    onSayHi: (UserProfile) -> Unit,
    onVideoChat: (UserProfile) -> Unit,
    onSetRelationship: (UserProfile, String) -> Unit,
    onVisitProfile: (UserProfile) -> Unit
) {
    val tabs = listOf("Recommend", "New users", "Featured")
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showFilter by remember { mutableStateOf(false) }
    // Gender-based discovery: Male users primarily see Female profiles
    var genderFilter by remember(currentUser.gender) {
        mutableStateOf(if (currentUser.gender == "MALE") "FEMALE" else "ALL")
    }
    var relationshipTarget by remember { mutableStateOf<UserProfile?>(null) }

    val filteredUsers = remember(allUsers, currentUser, selectedTab, searchQuery, genderFilter) {
        allUsers
            .filter { it.userId != currentUser.userId && !it.banned }
            .filter { user ->
                when (genderFilter) {
                    "FEMALE" -> user.gender == "FEMALE"
                    "MALE" -> user.gender == "MALE"
                    "VIP5+" -> user.vipLevel >= 5L
                    else -> true
                }
            }
            .filter { user ->
                searchQuery.isBlank() ||
                    user.displayName.contains(searchQuery, ignoreCase = true) ||
                    user.bio.contains(searchQuery, ignoreCase = true)
            }
            .let { list ->
                when (selectedTab) {
                    1 -> list.sortedByDescending { it.createdAt?.seconds ?: 0L }
                    2 -> list.sortedByDescending { it.vipLevel }
                    else -> list.sortedWith(
                        compareByDescending<UserProfile> {
                            if (currentUser.gender == "MALE" && it.gender == "FEMALE") 1 else 0
                        }.thenByDescending { it.online }
                            .thenByDescending { it.vipLevel }
                    )
                }
            }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top tabs + search & filter icons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = RosePrimary,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        height = 3.dp,
                        color = RosePrimary
                    )
                },
                divider = {},
                modifier = Modifier.weight(1f)
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp,
                                color = if (selectedTab == idx) TextBerry else TextMutedPlum
                            )
                        }
                    )
                }
            }
            IconButton(
                onClick = { showSearch = !showSearch },
                modifier = Modifier.testTag("home_search_button")
            ) {
                Icon(Icons.Filled.Search, contentDescription = "Search users", tint = TextBerry)
            }
            IconButton(
                onClick = { showFilter = !showFilter },
                modifier = Modifier.testTag("home_filter_button")
            ) {
                Icon(Icons.Filled.FilterList, contentDescription = "Filter discovery", tint = TextBerry)
            }
        }

        AnimatedVisibility(visible = showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search username or bio...") },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        AnimatedVisibility(visible = showFilter) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL" to "All", "FEMALE" to "Female", "MALE" to "Male", "VIP5+" to "VIP 5+").forEach { (key, label) ->
                    FilterChip(
                        selected = genderFilter == key,
                        onClick = { genderFilter = key },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (filteredUsers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.border(1.dp, CardBorderPink, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No Live Users Found",
                            style = MaterialTheme.typography.titleLarge.copy(color = TextBerry)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Verified users joining LunaParty appear here in real time.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum)
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredUsers, key = { it.userId }) { user ->
                    DiscoveryUserCard(
                        user = user,
                        onVisit = { onVisitProfile(user) },
                        onSayHi = { onSayHi(user) },
                        onVideoChat = { onVideoChat(user) },
                        onRelationshipClick = { relationshipTarget = user }
                    )
                }
            }
        }
    }

    relationshipTarget?.let { partner ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { relationshipTarget = null },
            title = { Text("Relationship with ${partner.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Set a public profile relationship badge:")
                    listOf("COUPLE" to "Couple 💞", "BESTIE" to "Bestie ✨", "CP" to "CP 👑").forEach { (code, title) ->
                        OutlinedButton(
                            onClick = {
                                onSetRelationship(partner, code)
                                relationshipTarget = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(title)
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { relationshipTarget = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun DiscoveryUserCard(
    user: UserProfile,
    onVisit: () -> Unit,
    onSayHi: () -> Unit,
    onVideoChat: () -> Unit,
    onRelationshipClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorderPink, RoundedCornerShape(22.dp))
            .clickable(onClick = onVisit)
            .testTag("user_card_${user.userId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VipAnimatedAvatar(
                displayName = user.displayName,
                avatarUrl = user.avatarUrl,
                vipLevel = user.vipLevel,
                animatedFrame = user.animatedAvatarFrame,
                online = user.online,
                size = 60.dp
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = user.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextBerry,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    GenderAgePill(gender = user.gender, age = user.age)
                }

                Spacer(Modifier.height(4.dp))
                VipOrRoleBadge(vipLevel = user.vipLevel, activeBadge = user.activeBadge)

                if (user.relationshipStatus.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        color = RoseSoftContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "💞 ${user.relationshipStatus} ${user.relationshipPartnerName}",
                            color = RosePrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = TextMutedPlum,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "${"%.1f".format(user.distanceKm)} km",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMutedPlum)
                    )
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    text = user.bio.ifBlank { "Let's hang out in voice party!" },
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onSayHi,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Filled.WavingHand, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hi", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onVideoChat,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFE0EC), contentColor = RosePrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Video Chat", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = onRelationshipClick,
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFF5F0FF), RoundedCornerShape(50))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Set relationship",
                            tint = RoyalPurple,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}
