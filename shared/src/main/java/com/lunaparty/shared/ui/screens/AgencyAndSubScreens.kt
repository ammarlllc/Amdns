package com.lunaparty.shared.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunaparty.shared.R
import com.lunaparty.shared.data.Agency
import com.lunaparty.shared.data.UserProfile
import com.lunaparty.shared.data.WithdrawalRequest
import com.lunaparty.shared.ui.components.PastelCreamBackground
import com.lunaparty.shared.ui.theme.CardBorderPink
import com.lunaparty.shared.ui.theme.CardWhite
import com.lunaparty.shared.ui.theme.DiamondCyan
import com.lunaparty.shared.ui.theme.OnlineGreen
import com.lunaparty.shared.ui.theme.RosePrimary
import com.lunaparty.shared.ui.theme.RoyalPurple
import com.lunaparty.shared.ui.theme.TextBerry
import com.lunaparty.shared.ui.theme.TextMutedPlum
import com.lunaparty.shared.ui.theme.VipGold
import com.lunaparty.shared.ui.theme.VipGoldDark
import com.lunaparty.shared.ui.theme.VipGoldLight
import kotlinx.coroutines.delay

@Composable
fun AgencyScreen(
    currentUser: UserProfile,
    agencies: List<Agency>,
    withdrawals: List<WithdrawalRequest>,
    onBack: () -> Unit,
    onCreateAgency: (String) -> Unit,
    onJoinAgency: (Agency) -> Unit,
    onSubmitWithdrawal: (diamonds: Long, method: String, accountInfo: String) -> Unit
) {
    BackHandler { onBack() }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    val myAgency = remember(agencies, currentUser.agencyId) {
        agencies.firstOrNull { it.id == currentUser.agencyId }
    }
    val myWithdrawals = remember(withdrawals, currentUser.userId) {
        withdrawals.filter { it.userId == currentUser.userId }
    }

    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("agency_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextBerry)
                }
                Text("My Agency & Diamonds", style = MaterialTheme.typography.titleLarge.copy(color = TextBerry))
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Brush.horizontalGradient(listOf(RoyalPurple, DiamondCyan)))
                            .padding(18.dp)
                    ) {
                        Column {
                            Text("Earned Diamonds", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Diamond, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("${currentUser.diamonds}", style = MaterialTheme.typography.headlineLarge.copy(color = Color.White))
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { showWithdrawDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = TextBerry),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("withdraw_diamonds_button")
                            ) {
                                Text("Request Diamond Cashout", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CardBorderPink, RoundedCornerShape(22.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Business, contentDescription = null, tint = RoyalPurple)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = myAgency?.name ?: "No Agency Joined",
                                    style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            if (myAgency != null) {
                                Text("Owner: ${myAgency.ownerName} • ${myAgency.memberCount} members", color = TextMutedPlum)
                            } else {
                                Text("Join a live voice agency or start your own to boost room rewards.", color = TextMutedPlum)
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = { showCreateDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("Create New Agency")
                                }
                            }
                        }
                    }
                }

                if (myAgency == null && agencies.isNotEmpty()) {
                    item {
                        Text("Available Agencies", style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold))
                    }
                    items(agencies, key = { it.id }) { agency ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(agency.name, fontWeight = FontWeight.Bold, color = TextBerry)
                                    Text("Owner: ${agency.ownerName} • ${agency.memberCount} members", fontSize = 12.sp, color = TextMutedPlum)
                                }
                                Button(
                                    onClick = { onJoinAgency(agency) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                    shape = RoundedCornerShape(50)
                                ) { Text("Join") }
                            }
                        }
                    }
                }

                item {
                    Text("Withdrawal History", style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold))
                }
                if (myWithdrawals.isEmpty()) {
                    item {
                        Text("No withdrawal requests submitted yet.", color = TextMutedPlum)
                    }
                } else {
                    items(myWithdrawals, key = { it.id }) { wd ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${wd.diamonds} Diamonds -> PKR ${wd.payoutPkr}", fontWeight = FontWeight.Bold, color = TextBerry)
                                    Text("${wd.payoutMethod} • ${wd.accountInfo}", fontSize = 12.sp, color = TextMutedPlum)
                                }
                                Surface(
                                    color = if (wd.status == "PAID") Color(0xFFDCFCE7) else Color(0xFFFFF3E0),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = wd.status,
                                        color = if (wd.status == "PAID") OnlineGreen else VipGoldDark,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var agencyName by remember { mutableStateOf("${currentUser.displayName}'s Agency") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Agency") },
            text = {
                OutlinedTextField(value = agencyName, onValueChange = { agencyName = it }, label = { Text("Agency Name") }, singleLine = true)
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (agencyName.isNotBlank()) {
                            onCreateAgency(agencyName)
                            showCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
    }

    if (showWithdrawDialog) {
        var diamondsText by remember { mutableStateOf(currentUser.diamonds.toString()) }
        var method by remember { mutableStateOf("SADAPAY") }
        var accountInfo by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            title = { Text("Withdraw Diamonds") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Available: ${currentUser.diamonds} Diamonds (1 Diamond = 2 PKR)")
                    OutlinedTextField(
                        value = diamondsText,
                        onValueChange = { diamondsText = it.filter { c -> c.isDigit() } },
                        label = { Text("Diamonds to Withdraw") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SADAPAY", "BANK_IBAN").forEach { m ->
                            OutlinedButton(
                                onClick = { method = m },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (method == m) RosePrimary.copy(alpha = 0.14f) else Color.Transparent
                                )
                            ) {
                                Text(if (m == "SADAPAY") "SadaPay" else "Bank IBAN", fontSize = 11.sp)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = accountInfo,
                        onValueChange = { accountInfo = it },
                        label = { Text(if (method == "SADAPAY") "SadaPay Number" else "Bank IBAN") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = diamondsText.toLongOrNull() ?: 0L
                        onSubmitWithdrawal(amt, method, accountInfo)
                        showWithdrawDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { showWithdrawDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun CreditsScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val infinite = rememberInfiniteTransition(label = "creditsGlow")
    val pulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1500), repeatMode = RepeatMode.Reverse),
        label = "crestPulse"
    )
    var reveal by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(80L)
        reveal = true
    }

    val team = listOf(
        Triple("App Developer", "AMMAR H4CK3R", Icons.Filled.Code),
        Triple("Voice Dubber", "Zarun Iqbal", Icons.Filled.Mic),
        Triple("Tester", "Sameer", Icons.Filled.Verified),
        Triple("Partner", "Arsalan", Icons.Filled.Handshake)
    )

    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("credits_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextBerry)
                }
                Text("Credits", style = MaterialTheme.typography.titleLarge.copy(color = TextBerry))
            }

            LazyColumn(
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .scale(pulse)
                            .size(136.dp)
                            .clip(CircleShape)
                            .border(3.dp, VipGold, CircleShape)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_vip_banner),
                            contentDescription = "Credits Crest",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("LunaParty Creators & Team", style = MaterialTheme.typography.headlineSmall.copy(color = TextBerry))
                    Text("Crafted for live social voice parties", style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum))
                }

                items(team.size) { index ->
                    val (role, name, icon) = team[index]
                    AnimatedVisibility(
                        visible = reveal,
                        enter = fadeIn(tween(450, delayMillis = index * 140)) +
                            slideInVertically(tween(450, delayMillis = index * 140)) { it / 2 }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        if (index == 0) listOf(VipGoldLight, VipGold, RosePrimary)
                                        else listOf(Color.White, Color(0xFFFFF3F8))
                                    )
                                )
                                .border(1.dp, if (index == 0) VipGoldDark else CardBorderPink, RoundedCornerShape(22.dp))
                                .padding(18.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(if (index == 0) Color.White else RoyalPurple.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = role,
                                        tint = if (index == 0) VipGoldDark else RoyalPurple
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = role.uppercase(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (index == 0) Color(0xFF4B2800) else TextMutedPlum
                                    )
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = if (index == 0) TextBerry else RosePrimary,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
