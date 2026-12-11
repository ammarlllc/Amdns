package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ProfileVisitor
import com.example.data.UserProfile
import com.example.ui.components.GenderAgePill
import com.example.ui.components.VipAnimatedAvatar
import com.example.ui.components.VipOrRoleBadge
import com.example.ui.theme.CardBorderPink
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.RoseSoftContainer
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextBerry
import com.example.ui.theme.TextMutedPlum
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipGoldDark
import com.example.ui.theme.VipGoldLight

@Composable
fun MeDashboardScreen(
    currentUser: UserProfile,
    isAdmin: Boolean,
    visitors: List<ProfileVisitor>,
    onUpdateProfile: (name: String, bio: String, age: Long, avatarUrl: String) -> Unit,
    onOpenRecharge: () -> Unit,
    onOpenAgency: () -> Unit,
    onOpenCredits: () -> Unit,
    onOpenEventCenter: () -> Unit,
    onOpenAdminPortal: () -> Unit,
    onSignOut: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showVisitorsDialog by remember { mutableStateOf(false) }
    var showVipInfoDialog by remember { mutableStateOf(false) }
    var showGameDialog by remember { mutableStateOf<String?>(null) }
    var showTasksDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Top Profile Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorderPink, RoundedCornerShape(26.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VipAnimatedAvatar(
                            displayName = currentUser.displayName,
                            avatarUrl = currentUser.avatarUrl,
                            vipLevel = currentUser.vipLevel,
                            animatedFrame = currentUser.animatedAvatarFrame,
                            online = currentUser.online,
                            size = 66.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = currentUser.displayName,
                                    style = MaterialTheme.typography.headlineSmall.copy(color = TextBerry)
                                )
                                if (currentUser.gender != "ADMIN") {
                                    GenderAgePill(gender = currentUser.gender, age = currentUser.age)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            VipOrRoleBadge(vipLevel = currentUser.vipLevel, activeBadge = currentUser.activeBadge)
                            if (currentUser.relationshipStatus.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Surface(color = RoseSoftContainer, shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = "💞 ${currentUser.relationshipStatus}: ${currentUser.relationshipPartnerName}",
                                        color = RosePrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showEditDialog = true }
                                    .padding(vertical = 2.dp)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, tint = RosePrimary, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "View or edit profile",
                                    color = RosePrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Stats Row: Following, Friends, Followers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatColumn("Following", currentUser.followingCount)
                        ProfileStatColumn("Friends", currentUser.friendsCount)
                        ProfileStatColumn("Followers", currentUser.followersCount)
                    }
                }
            }
        }

        // 2. Recharge + Gold VIP/SVIP + Aristocracy Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(106.dp)
                        .border(1.dp, CardBorderPink, RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenRecharge)
                        .testTag("me_recharge_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = "Coins", tint = VipGold)
                            Spacer(Modifier.width(6.dp))
                            Text("Recharge", fontWeight = FontWeight.Bold, color = TextBerry)
                        }
                        Text(
                            text = "${currentUser.coins} Coins",
                            style = MaterialTheme.typography.titleLarge.copy(color = RosePrimary)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .height(106.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(VipGoldLight, VipGold, VipGoldDark)))
                        .clickable { showVipInfoDialog = true }
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = "VIP", tint = Color.White)
                        Column {
                            Text("VIP / SVIP", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Text("Lv.${currentUser.vipLevel}", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .height(106.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { showVipInfoDialog = true }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_vip_banner),
                        contentDescription = "Aristocracy",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.42f))
                            .padding(12.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Text("Aristocracy", color = VipGoldLight, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }
        }

        // 3. General Tools Grid: Diamonds, Visitors (with badge counter), Tasks, Family
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorderPink, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("General Tools", style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ToolTile(
                            label = "Diamonds\n${currentUser.diamonds}",
                            icon = Icons.Filled.Diamond,
                            tint = DiamondCyan,
                            badgeCount = 0L,
                            onClick = onOpenAgency
                        )
                        ToolTile(
                            label = "Visitors",
                            icon = Icons.Filled.Visibility,
                            tint = RosePrimary,
                            badgeCount = currentUser.visitorsCount,
                            onClick = { showVisitorsDialog = true }
                        )
                        ToolTile(
                            label = "Tasks",
                            icon = Icons.Filled.CheckCircle,
                            tint = RoyalPurple,
                            badgeCount = 0L,
                            onClick = { showTasksDialog = true }
                        )
                        ToolTile(
                            label = "Family",
                            icon = Icons.Filled.Diversity3,
                            tint = VipGoldDark,
                            badgeCount = 0L,
                            onClick = onOpenAgency
                        )
                    }
                }
            }
        }

        // 4. Games Section: Car Tycoon & Ludo
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorderPink, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Games", style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            color = Color(0xFFFFF3E0),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showGameDialog = "Car Tycoon" }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.DirectionsCar, contentDescription = "Car Tycoon", tint = VipGoldDark)
                                Spacer(Modifier.width(8.dp))
                                Text("Car Tycoon", fontWeight = FontWeight.Bold, color = TextBerry)
                            }
                        }
                        Surface(
                            color = Color(0xFFF3EBFF),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showGameDialog = "Ludo" }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Casino, contentDescription = "Ludo", tint = RoyalPurple)
                                Spacer(Modifier.width(8.dp))
                                Text("Ludo", fontWeight = FontWeight.Bold, color = TextBerry)
                            }
                        }
                    }
                }
            }
        }

        // 5. Bottom Links: My Agency, Event Center, Credits, Admin Control Center, Sign Out
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorderPink, RoundedCornerShape(22.dp))
            ) {
                Column {
                    MenuLinkRow(
                        icon = Icons.Filled.Business,
                        tint = RoyalPurple,
                        title = "My Agency - Join & earn Diamonds",
                        testTag = "me_agency_link",
                        onClick = onOpenAgency
                    )
                    MenuLinkRow(
                        icon = Icons.Filled.Event,
                        tint = RosePrimary,
                        title = "Event Center",
                        testTag = "me_event_center_link",
                        onClick = onOpenEventCenter
                    )
                    MenuLinkRow(
                        icon = Icons.Filled.AutoAwesome,
                        tint = VipGoldDark,
                        title = "Credits",
                        testTag = "me_credits_link",
                        onClick = onOpenCredits
                    )
                    if (isAdmin) {
                        MenuLinkRow(
                            icon = Icons.Filled.AdminPanelSettings,
                            tint = RoyalPurple,
                            title = "Admin Control Portal",
                            testTag = "me_admin_portal_link",
                            onClick = onOpenAdminPortal
                        )
                    }
                    MenuLinkRow(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        tint = ErrorCrimson,
                        title = "Sign Out",
                        testTag = "me_sign_out_link",
                        onClick = onSignOut
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(currentUser.displayName) }
        var bio by remember { mutableStateOf(currentUser.bio) }
        var age by remember { mutableStateOf(currentUser.age.toString()) }
        var avatarUri by remember { mutableStateOf(currentUser.avatarUrl) }
        val photoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri: Uri? ->
            if (uri != null) avatarUri = uri.toString()
        }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Username") }, singleLine = true)
                    OutlinedTextField(value = age, onValueChange = { age = it.filter { c -> c.isDigit() }.take(2) }, label = { Text("Age") }, singleLine = true)
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") })
                    OutlinedButton(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Pick Avatar Photo")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(name, bio, age.toLongOrNull()?.coerceIn(18L, 99L) ?: 20L, avatarUri)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Cancel") } }
        )
    }

    if (showVisitorsDialog) {
        AlertDialog(
            onDismissRequest = { showVisitorsDialog = false },
            title = { Text("Profile Visitors (${currentUser.visitorsCount})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (visitors.isEmpty()) {
                        Text("No visitors recorded yet.")
                    } else {
                        visitors.take(10).forEach { v ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Groups, contentDescription = null, tint = RosePrimary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(v.visitorName, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showVisitorsDialog = false }) { Text("Close") } }
        )
    }

    if (showVipInfoDialog) {
        AlertDialog(
            onDismissRequest = { showVipInfoDialog = false },
            title = { Text("VIP 1–10+ & Aristocracy") },
            text = {
                Text(
                    "• VIP 1–5: Gold VIP badge & clean room join notices.\n" +
                        "• VIP 5+: Animated glowing particle avatar frames, animated room entry banners, exclusive animated room backgrounds, & VIP5+ MP3 entrance voiceover!\n" +
                        "• Admin can assign VIP tiers, custom badges, animated frames & custom room backgrounds."
                )
            },
            confirmButton = { TextButton(onClick = { showVipInfoDialog = false }) { Text("Got it") } }
        )
    }

    if (showTasksDialog) {
        AlertDialog(
            onDismissRequest = { showTasksDialog = false },
            title = { Text("Daily Tasks") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("✅ Verify Real Voice — Completed")
                    Text("🎤 Join a Live Voice Room — Earn Party XP")
                    Text("✨ Share a Moment — Boost Visibility")
                }
            },
            confirmButton = { TextButton(onClick = { showTasksDialog = false }) { Text("Close") } }
        )
    }

    showGameDialog?.let { game ->
        var lastResult by remember { mutableStateOf("Tap Play to roll!") }
        var score by remember { mutableIntStateOf(0) }
        AlertDialog(
            onDismissRequest = { showGameDialog = null },
            title = { Text(game) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Score: $score", style = MaterialTheme.typography.headlineSmall, color = RosePrimary)
                    Text(lastResult, color = TextMutedPlum)
                    Button(
                        onClick = {
                            val pts = (1..6).random() * if (game == "Car Tycoon") 25 else 1
                            score += pts
                            lastResult = if (game == "Car Tycoon") "Lap boost! +$pts Tycoon points 🏎️" else "Rolled a $pts! 🎲"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                    ) { Text("Play Round") }
                }
            },
            confirmButton = { TextButton(onClick = { showGameDialog = null }) { Text("Close") } }
        )
    }
}

@Composable
private fun ProfileStatColumn(label: String, value: Long) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), style = MaterialTheme.typography.titleLarge.copy(color = TextBerry))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = TextMutedPlum))
    }
}

@Composable
private fun ToolTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    badgeCount: Long,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = tint)
            }
            if (badgeCount > 0L) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(ErrorCrimson)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(badgeCount.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextBerry)
    }
}

@Composable
private fun MenuLinkRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, color = TextBerry), modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextMutedPlum)
    }
}
