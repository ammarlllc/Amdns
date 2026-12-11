package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CoinPackage
import com.example.data.LunaConstants
import com.example.data.MomentPost
import com.example.data.Reseller
import com.example.data.TopUpRequest
import com.example.data.UserProfile
import com.example.data.VerificationLog
import com.example.data.VoicePack
import com.example.data.WithdrawalRequest
import com.example.ui.components.GenderAgePill
import com.example.ui.components.PastelCreamBackground
import com.example.ui.components.VipAnimatedAvatar
import com.example.ui.components.VipOrRoleBadge
import com.example.ui.theme.CardBorderPink
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextBerry
import com.example.ui.theme.TextMutedPlum
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipGoldDark
import com.example.ui.theme.VipGoldLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPortalScreen(
    users: List<UserProfile>,
    moments: List<MomentPost>,
    packages: List<CoinPackage>,
    resellers: List<Reseller>,
    voicePacks: List<VoicePack>,
    topUps: List<TopUpRequest>,
    withdrawals: List<WithdrawalRequest>,
    verificationLogs: List<VerificationLog>,
    onBack: () -> Unit,
    onInitializeCatalog: () -> Unit,
    onSetBanned: (uid: String, banned: Boolean) -> Unit,
    onAdjustWallet: (uid: String, coinsDelta: Long, diamondsDelta: Long) -> Unit,
    onAssignPerks: (
        uid: String,
        vipLevel: Long,
        activeBadge: String,
        badges: List<String>,
        frame: String,
        unlockedBgs: List<String>,
        customVoiceUrl: String
    ) -> Unit,
    onDeleteMoment: (String) -> Unit,
    onSavePackage: (id: String?, coins: Long, pricePkr: Long, tag: String, sort: Long) -> Unit,
    onDeletePackage: (String) -> Unit,
    onSaveReseller: (id: String?, userId: String, name: String, discount: String, contact: String, online: Boolean) -> Unit,
    onDeleteReseller: (String) -> Unit,
    onSaveVoicePack: (targetType: String, targetKey: String, title: String, assetFile: String, cloudUrl: String) -> Unit,
    onPreviewVoicePack: (VoicePack) -> Unit,
    onProcessTopUp: (TopUpRequest, approve: Boolean) -> Unit,
    onProcessWithdrawal: (WithdrawalRequest, approve: Boolean) -> Unit
) {
    BackHandler { onBack() }

    val tabs = listOf("Users & Logs", "Moments", "Economy", "Resellers & Audio")
    var selectedTab by remember { mutableIntStateOf(0) }
    var userSearch by remember { mutableStateOf("") }
    var showLogsOnly by remember { mutableStateOf(false) }

    var walletDialogUser by remember { mutableStateOf<UserProfile?>(null) }
    var perksDialogUser by remember { mutableStateOf<UserProfile?>(null) }
    var editingPackage by remember { mutableStateOf<CoinPackage?>(null) }
    var showAddPackage by remember { mutableStateOf(false) }
    var editingReseller by remember { mutableStateOf<Reseller?>(null) }
    var showAddReseller by remember { mutableStateOf(false) }
    var showAddVoicePack by remember { mutableStateOf(false) }

    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Admin Header
            Surface(color = CardWhite, shadowElevation = 2.dp) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("admin_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextBerry)
                        }
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = RoyalPurple)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Admin Control Center",
                                style = MaterialTheme.typography.titleLarge.copy(color = TextBerry)
                            )
                            Text(
                                text = "${users.size} users • ${moments.size} moments • ${topUps.count { it.status == "PENDING" }} pending IBAN",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMutedPlum)
                            )
                        }
                        OutlinedButton(
                            onClick = onInitializeCatalog,
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("admin_init_catalog_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sync Catalog", fontSize = 11.sp)
                        }
                    }

                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        edgePadding = 12.dp,
                        indicator = { tabPositions ->
                            SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = RoyalPurple
                            )
                        }
                    ) {
                        tabs.forEachIndexed { idx, title ->
                            Tab(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                text = {
                                    Text(
                                        text = title,
                                        color = if (selectedTab == idx) RoyalPurple else TextMutedPlum,
                                        fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = !showLogsOnly,
                                    onClick = { showLogsOnly = false },
                                    label = { Text("Users (${users.size})") }
                                )
                                FilterChip(
                                    selected = showLogsOnly,
                                    onClick = { showLogsOnly = true },
                                    label = { Text("Voice Logs (${verificationLogs.size})") }
                                )
                            }
                        }

                        if (!showLogsOnly) {
                            item {
                                OutlinedTextField(
                                    value = userSearch,
                                    onValueChange = { userSearch = it },
                                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                    placeholder = { Text("Search user name or UID...") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            val filteredUsers = users.filter {
                                userSearch.isBlank() ||
                                    it.displayName.contains(userSearch, ignoreCase = true) ||
                                    it.userId.contains(userSearch, ignoreCase = true)
                            }

                            items(filteredUsers, key = { it.userId }) { u ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            1.dp,
                                            if (u.banned) ErrorCrimson.copy(alpha = 0.5f) else CardBorderPink,
                                            RoundedCornerShape(20.dp)
                                        )
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            VipAnimatedAvatar(
                                                displayName = u.displayName,
                                                avatarUrl = u.avatarUrl,
                                                vipLevel = u.vipLevel,
                                                animatedFrame = u.animatedAvatarFrame,
                                                online = u.online,
                                                size = 48.dp
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = u.displayName,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TextBerry,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                    GenderAgePill(u.gender, u.age)
                                                }
                                                Text(
                                                    text = "UID: ${u.userId}",
                                                    fontSize = 11.sp,
                                                    color = TextMutedPlum,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                VipOrRoleBadge(u.vipLevel, u.activeBadge)
                                            }
                                            if (u.banned) {
                                                Surface(color = Color(0xFFFEE2E2), shape = RoundedCornerShape(50)) {
                                                    Text(
                                                        "BANNED",
                                                        color = ErrorCrimson,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = "Coins: ${u.coins} • Diamonds: ${u.diamonds} • VIP ${u.vipLevel} • BGs: ${u.unlockedRoomBackgrounds.size}",
                                            fontSize = 12.sp,
                                            color = TextBerry,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { onSetBanned(u.userId, !u.banned) },
                                                shape = RoundedCornerShape(50),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = if (u.banned) Icons.Filled.CheckCircle else Icons.Filled.Block,
                                                    contentDescription = null,
                                                    tint = if (u.banned) OnlineGreen else ErrorCrimson,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(if (u.banned) "Unban" else "Ban", fontSize = 12.sp)
                                            }
                                            Button(
                                                onClick = { walletDialogUser = u },
                                                colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = TextBerry),
                                                shape = RoundedCornerShape(50),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Coins/Dia", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Button(
                                                onClick = { perksDialogUser = u },
                                                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                                shape = RoundedCornerShape(50),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("VIP/Badges", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            if (verificationLogs.isEmpty()) {
                                item { Text("No voice verification logs recorded yet.", color = TextMutedPlum) }
                            } else {
                                items(verificationLogs, key = { it.id }) { log ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(log.userName, fontWeight = FontWeight.Bold, color = TextBerry)
                                                Surface(
                                                    color = if (log.passed) Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
                                                    shape = RoundedCornerShape(50)
                                                ) {
                                                    Text(
                                                        text = if (log.passed) "PASSED" else "BLOCKED",
                                                        color = if (log.passed) OnlineGreen else ErrorCrimson,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "Selected: ${log.selectedGender} • Detected: ${log.detectedGender} (${log.estimatedPitchHz.toInt()} Hz)",
                                                fontSize = 12.sp,
                                                color = RoyalPurple,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            if (log.aiSummary.isNotBlank()) {
                                                Spacer(Modifier.height(4.dp))
                                                Text(log.aiSummary, fontSize = 12.sp, color = TextMutedPlum)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (moments.isEmpty()) {
                            item { Text("No Moments posted yet.", color = TextMutedPlum) }
                        } else {
                            items(moments, key = { it.id }) { m ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CardBorderPink, RoundedCornerShape(20.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${m.authorName} • ${m.mediaType}",
                                                fontWeight = FontWeight.Bold,
                                                color = RoyalPurple,
                                                fontSize = 12.sp
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(m.caption, color = TextBerry, fontWeight = FontWeight.Medium)
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "❤️ ${m.likesCount} • 💬 ${m.commentsCount}",
                                                fontSize = 11.sp,
                                                color = TextMutedPlum
                                            )
                                        }
                                        IconButton(onClick = { onDeleteMoment(m.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete moment", tint = ErrorCrimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Text("IBAN & Top-Up Requests", style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold))
                        }
                        if (topUps.isEmpty()) {
                            item { Text("No top-up requests yet.", color = TextMutedPlum) }
                        } else {
                            items(topUps.take(25), key = { it.id }) { req ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("${req.userName} (+${req.coins} Coins)", fontWeight = FontWeight.Bold, color = TextBerry)
                                            Text(req.status, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                                        }
                                        Text("${req.paymentMethod} • PKR ${req.pricePkr} • Ref: ${req.referenceCode}", fontSize = 12.sp, color = TextMutedPlum)
                                        if (req.status == "PENDING") {
                                            Spacer(Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onProcessTopUp(req, true) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = OnlineGreen),
                                                    shape = RoundedCornerShape(50),
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Approve & Credit") }
                                                OutlinedButton(
                                                    onClick = { onProcessTopUp(req, false) },
                                                    shape = RoundedCornerShape(50),
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Reject", color = ErrorCrimson) }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(Modifier.height(6.dp))
                            Text("Diamond Withdrawal Requests", style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold))
                        }
                        if (withdrawals.isEmpty()) {
                            item { Text("No withdrawal requests yet.", color = TextMutedPlum) }
                        } else {
                            items(withdrawals, key = { it.id }) { w ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("${w.userName} (${w.diamonds} Dia → PKR ${w.payoutPkr})", fontWeight = FontWeight.Bold, color = TextBerry)
                                            Text(w.status, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                                        }
                                        Text("${w.payoutMethod}: ${w.accountInfo}", fontSize = 12.sp, color = TextMutedPlum)
                                        if (w.status == "PENDING") {
                                            Spacer(Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onProcessWithdrawal(w, true) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = OnlineGreen),
                                                    shape = RoundedCornerShape(50),
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Mark Paid") }
                                                OutlinedButton(
                                                    onClick = { onProcessWithdrawal(w, false) },
                                                    shape = RoundedCornerShape(50),
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Reject & Refund", color = ErrorCrimson) }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Coin Bundles (${packages.size})", style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold))
                                Button(
                                    onClick = { showAddPackage = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add Bundle")
                                }
                            }
                        }
                        items(packages, key = { it.id }) { pkg ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardWhite),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CardBorderPink, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${pkg.coins} Coins — PKR ${pkg.pricePkr}", fontWeight = FontWeight.Bold, color = TextBerry)
                                        if (pkg.badgeTag.isNotBlank()) {
                                            Text("Tag: ${pkg.badgeTag}", fontSize = 11.sp, color = RosePrimary, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    IconButton(onClick = { editingPackage = pkg }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit bundle", tint = RoyalPurple)
                                    }
                                    IconButton(onClick = { onDeletePackage(pkg.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete bundle", tint = ErrorCrimson)
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Offline Resellers (${resellers.size})", style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold))
                                Button(
                                    onClick = { showAddReseller = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add Reseller")
                                }
                            }
                        }

                        items(resellers, key = { it.id }) { res ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardWhite),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${res.displayName} (${res.resellerUserId})", fontWeight = FontWeight.Bold, color = TextBerry)
                                        Text(res.discountNote, fontSize = 12.sp, color = TextMutedPlum)
                                        Text(res.contactHandle, fontSize = 11.sp, color = RoyalPurple)
                                    }
                                    IconButton(onClick = { editingReseller = res }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit reseller", tint = RoyalPurple)
                                    }
                                    IconButton(onClick = { onDeleteReseller(res.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete reseller", tint = ErrorCrimson)
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Entry Voice Packs (.mp3)", style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold))
                                Button(
                                    onClick = { showAddVoicePack = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("admin_add_voice_pack_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add .mp3 Pack")
                                }
                            }
                        }

                        items(voicePacks, key = { it.id }) { vp ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardWhite),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(vp.title, fontWeight = FontWeight.Bold, color = TextBerry)
                                        Text(
                                            text = "${vp.targetType}: ${vp.targetKey} • Asset: ${vp.assetFileName}",
                                            fontSize = 12.sp,
                                            color = RoyalPurple
                                        )
                                        if (vp.cloudAudioUrl.isNotBlank()) {
                                            Text(vp.cloudAudioUrl, fontSize = 11.sp, color = TextMutedPlum, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    IconButton(onClick = { onPreviewVoicePack(vp) }) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "Preview voice pack", tint = RosePrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog: Wallet +/-
    walletDialogUser?.let { target ->
        var coinsDeltaStr by remember { mutableStateOf("1000") }
        var diamondsDeltaStr by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { walletDialogUser = null },
            title = { Text("Adjust Wallet: ${target.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Current: ${target.coins} Coins • ${target.diamonds} Diamonds", fontSize = 12.sp, color = TextMutedPlum)
                    OutlinedTextField(
                        value = coinsDeltaStr,
                        onValueChange = { coinsDeltaStr = it.filter { c -> c.isDigit() || c == '-' } },
                        label = { Text("Coins Delta (e.g. 5000 or -500)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = diamondsDeltaStr,
                        onValueChange = { diamondsDeltaStr = it.filter { c -> c.isDigit() || c == '-' } },
                        label = { Text("Diamonds Delta") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAdjustWallet(
                            target.userId,
                            coinsDeltaStr.toLongOrNull() ?: 0L,
                            diamondsDeltaStr.toLongOrNull() ?: 0L
                        )
                        walletDialogUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { walletDialogUser = null }) { Text("Cancel") } }
        )
    }

    // Dialog: VIP, Badges, Animated Avatar Frames & Animated Room Backgrounds
    perksDialogUser?.let { target ->
        var vipLevelStr by remember { mutableStateOf(target.vipLevel.toString()) }
        var activeBadge by remember { mutableStateOf(target.activeBadge) }
        val selectedBadges = remember { mutableStateListOf<String>().apply { addAll(target.badges) } }
        var selectedFrame by remember { mutableStateOf(target.animatedAvatarFrame) }
        val unlockedBgs = remember { mutableStateListOf<String>().apply { addAll(target.unlockedRoomBackgrounds) } }
        var customVoiceUrl by remember { mutableStateOf(target.customVoicePackUrl) }

        AlertDialog(
            onDismissRequest = { perksDialogUser = null },
            title = { Text("VIP & Perks: ${target.displayName}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = vipLevelStr,
                        onValueChange = { vipLevelStr = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("VIP Level (0–15; VIP 5+ unlocks animated frames & room BGs)") },
                        singleLine = true
                    )

                    Text("Active Display Badge", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = activeBadge.isBlank(),
                            onClick = { activeBadge = "" },
                            label = { Text("None") }
                        )
                        LunaConstants.AVAILABLE_BADGES.forEach { badge ->
                            FilterChip(
                                selected = activeBadge == badge,
                                onClick = {
                                    activeBadge = badge
                                    if (badge !in selectedBadges) selectedBadges.add(badge)
                                },
                                label = { Text(badge, fontSize = 11.sp) }
                            )
                        }
                    }

                    Text("Animated Profile Frame", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LunaConstants.AVATAR_FRAMES.forEach { frame ->
                            FilterChip(
                                selected = selectedFrame == frame,
                                onClick = { selectedFrame = frame },
                                label = { Text(frame.ifBlank { "NONE" }, fontSize = 11.sp) }
                            )
                        }
                    }

                    Text("Unlocked Animated Room Backgrounds", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    LunaConstants.ROOM_BACKGROUNDS.filter { it != "DEFAULT" }.forEach { bg ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (bg in unlockedBgs) unlockedBgs.remove(bg) else unlockedBgs.add(bg)
                                }
                        ) {
                            Checkbox(
                                checked = bg in unlockedBgs,
                                onCheckedChange = { checked ->
                                    if (checked && bg !in unlockedBgs) unlockedBgs.add(bg)
                                    else if (!checked) unlockedBgs.remove(bg)
                                }
                            )
                            Text(bg, fontSize = 13.sp)
                        }
                    }

                    OutlinedTextField(
                        value = customVoiceUrl,
                        onValueChange = { customVoiceUrl = it },
                        label = { Text("Custom .mp3 Entry URL or Asset (e.g. app_creator_ammar.mp3)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAssignPerks(
                            target.userId,
                            vipLevelStr.toLongOrNull()?.coerceIn(0L, 15L) ?: 0L,
                            activeBadge,
                            selectedBadges.toList(),
                            selectedFrame,
                            unlockedBgs.toList(),
                            customVoiceUrl
                        )
                        perksDialogUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) { Text("Save Perks") }
            },
            dismissButton = { TextButton(onClick = { perksDialogUser = null }) { Text("Cancel") } }
        )
    }

    // Dialog: Add / Edit Coin Package
    if (showAddPackage || editingPackage != null) {
        val pkg = editingPackage
        var coinsStr by remember(pkg) { mutableStateOf((pkg?.coins ?: 1000L).toString()) }
        var priceStr by remember(pkg) { mutableStateOf((pkg?.pricePkr ?: 550L).toString()) }
        var tagStr by remember(pkg) { mutableStateOf(pkg?.badgeTag ?: "") }
        var sortStr by remember(pkg) { mutableStateOf((pkg?.sortOrder ?: 10L).toString()) }

        AlertDialog(
            onDismissRequest = {
                showAddPackage = false
                editingPackage = null
            },
            title = { Text(if (pkg == null) "Add Coin Bundle" else "Edit Coin Bundle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = coinsStr, onValueChange = { coinsStr = it.filter { c -> c.isDigit() } }, label = { Text("Coins") }, singleLine = true)
                    OutlinedTextField(value = priceStr, onValueChange = { priceStr = it.filter { c -> c.isDigit() } }, label = { Text("Price (PKR)") }, singleLine = true)
                    OutlinedTextField(value = tagStr, onValueChange = { tagStr = it }, label = { Text("Optional Tag (e.g. Best seller)") }, singleLine = true)
                    OutlinedTextField(value = sortStr, onValueChange = { sortStr = it.filter { c -> c.isDigit() } }, label = { Text("Sort Order") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val c = coinsStr.toLongOrNull() ?: 600L
                        val p = priceStr.toLongOrNull() ?: 350L
                        val s = sortStr.toLongOrNull() ?: 10L
                        onSavePackage(pkg?.id, c.coerceAtLeast(1L), p.coerceAtLeast(1L), tagStr, s)
                        showAddPackage = false
                        editingPackage = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddPackage = false
                    editingPackage = null
                }) { Text("Cancel") }
            }
        )
    }

    // Dialog: Add / Edit Reseller
    if (showAddReseller || editingReseller != null) {
        val res = editingReseller
        var rUserId by remember(res) { mutableStateOf(res?.resellerUserId ?: "") }
        var rName by remember(res) { mutableStateOf(res?.displayName ?: "") }
        var rDiscount by remember(res) { mutableStateOf(res?.discountNote ?: "Instant Top-Up • Discounted Rates") }
        var rContact by remember(res) { mutableStateOf(res?.contactHandle ?: "") }
        var rOnline by remember(res) { mutableStateOf(res?.online ?: true) }

        AlertDialog(
            onDismissRequest = {
                showAddReseller = false
                editingReseller = null
            },
            title = { Text(if (res == null) "Add Verified Reseller" else "Edit Reseller") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = rUserId, onValueChange = { rUserId = it }, label = { Text("Reseller User ID / Handle") }, singleLine = true)
                    OutlinedTextField(value = rName, onValueChange = { rName = it }, label = { Text("Display Name") }, singleLine = true)
                    OutlinedTextField(value = rDiscount, onValueChange = { rDiscount = it }, label = { Text("Discount Note") })
                    OutlinedTextField(value = rContact, onValueChange = { rContact = it }, label = { Text("Contact Info") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Online Status", modifier = Modifier.weight(1f))
                        Switch(checked = rOnline, onCheckedChange = { rOnline = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (rUserId.isNotBlank() && rName.isNotBlank()) {
                            onSaveReseller(res?.id, rUserId, rName, rDiscount, rContact, rOnline)
                            showAddReseller = false
                            editingReseller = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddReseller = false
                    editingReseller = null
                }) { Text("Cancel") }
            }
        )
    }

    // Dialog: Add .mp3 Voice Pack
    if (showAddVoicePack) {
        var targetType by remember { mutableStateOf("BADGE") }
        var targetKey by remember { mutableStateOf("OFFICIAL") }
        var title by remember { mutableStateOf("Custom Entry Voice") }
        var assetFile by remember { mutableStateOf("official.mp3") }
        var cloudUrl by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddVoicePack = false },
            title = { Text("Add .mp3 Entry Voice Pack") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = targetType == "BADGE", onClick = { targetType = "BADGE" }, label = { Text("Badge") })
                        FilterChip(selected = targetType == "USER", onClick = { targetType = "USER" }, label = { Text("Specific User ID") })
                    }
                    OutlinedTextField(
                        value = targetKey,
                        onValueChange = { targetKey = it },
                        label = { Text(if (targetType == "BADGE") "Badge Key (e.g. OFFICIAL, CREATOR, VIP5_PLUS)" else "Target User UID") },
                        singleLine = true
                    )
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Pack Title") }, singleLine = true)
                    OutlinedTextField(
                        value = assetFile,
                        onValueChange = { assetFile = it },
                        label = { Text("Local Asset (assets/voices/*.mp3)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = cloudUrl,
                        onValueChange = { cloudUrl = it },
                        label = { Text("Cloud .mp3 Audio URL (optional)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (targetKey.isNotBlank() && title.isNotBlank()) {
                            onSaveVoicePack(targetType, targetKey, title, assetFile, cloudUrl)
                            showAddVoicePack = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Save Pack") }
            },
            dismissButton = { TextButton(onClick = { showAddVoicePack = false }) { Text("Cancel") } }
        )
    }
}
