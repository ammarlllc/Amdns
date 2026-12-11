package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Agency
import com.example.data.UserProfile
import com.example.data.WithdrawalRequest
import com.example.ui.components.PastelCreamBackground
import com.example.ui.theme.CardBorderPink
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextBerry
import com.example.ui.theme.TextMutedPlum
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipGoldLight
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
    var showCreateAgencyDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    val myAgency = agencies.firstOrNull { it.id == currentUser.agencyId }

    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextBerry)
                }
                Text("My Agency & Diamonds", style = MaterialTheme.typography.titleLarge.copy(color = TextBerry))
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Brush.horizontalGradient(listOf(RoyalPurple, Color(0xFF0EA5E9))))
                            .padding(18.dp)
                    ) {
                        Column {
                            Text("Earned Diamonds", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Diamond, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("${currentUser.diamonds}", style = MaterialTheme.typography.displaySmall.copy(color = Color.White))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Estimated Cashout: PKR ${currentUser.diamonds * 2L} (1 Diamond = PKR 2)",
                                color = VipGoldLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { showWithdrawDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = TextBerry),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("Withdraw Diamonds", fontWeight = FontWeight.Bold)
                                }
                                if (myAgency == null) {
                                    Button(
                                        onClick = { showCreateAgencyDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text("Create Agency", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                if (myAgency != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CardBorderPink, RoundedCornerShape(20.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Your Active Agency", fontSize = 12.sp, color = RoyalPurple, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(myAgency.name, style = MaterialTheme.typography.titleLarge.copy(color = TextBerry))
                                Text("Owner: ${myAgency.ownerName} • ${myAgency.memberCount} Members", color = TextMutedPlum, fontSize = 13.sp)
                            }
                        }
                    }
                } else {
                    item {
                        Text("Join an Agency", style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold))
                    }
                    if (agencies.isEmpty()) {
                        item {
                            Text("No agencies created yet. Create the first agency above!", color = TextMutedPlum)
                        }
                    } else {
                        items(agencies, key = { it.id }) { ag ->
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
                                    Icon(Icons.Filled.Business, contentDescription = null, tint = RoyalPurple)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ag.name, fontWeight = FontWeight.Bold, color = TextBerry)
                                        Text("Host: ${ag.ownerName} • ${ag.memberCount} members", fontSize = 12.sp, color = TextMutedPlum)
                                    }
                                    Button(
                                        onClick = { onJoinAgency(ag) },
                                        colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                                        shape = RoundedCornerShape(50)
                                    ) { Text("Join") }
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Withdrawal History", style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold))
                }
                if (withdrawals.isEmpty()) {
                    item {
                        Text("No withdrawal requests yet.", color = TextMutedPlum)
                    }
                } else {
                    items(withdrawals, key = { it.id }) { w ->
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
                                    Text("${w.diamonds} Diamonds → PKR ${w.payoutPkr}", fontWeight = FontWeight.Bold, color = TextBerry)
                                    Text("${w.payoutMethod}: ${w.accountInfo}", fontSize = 12.sp, color = TextMutedPlum)
                                }
                                Surface(
                                    color = when (w.status) {
                                        "APPROVED" -> Color(0xFFD1FAE5)
                                        "REJECTED" -> Color(0xFFFEE2E2)
                                        else -> VipGoldLight
                                    },
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = w.status,
                                        color = if (w.status == "APPROVED") OnlineGreen else TextBerry,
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

    if (showCreateAgencyDialog) {
        var agencyName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateAgencyDialog = false },
            title = { Text("Create Agency") },
            text = {
                OutlinedTextField(value = agencyName, onValueChange = { agencyName = it }, label = { Text("Agency Name") }, singleLine = true)
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (agencyName.isNotBlank()) {
                            onCreateAgency(agencyName)
                            showCreateAgencyDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreateAgencyDialog = false }) { Text("Cancel") } }
        )
    }

    if (showWithdrawDialog) {
        var amountStr by remember { mutableStateOf(currentUser.diamonds.coerceAtLeast(0L).toString()) }
        var method by remember { mutableStateOf("EASYPAISA") }
        var accountInfo by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            title = { Text("Withdraw Diamonds") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Diamonds Amount (Available: ${currentUser.diamonds})") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = method == "EASYPAISA", onClick = { method = "EASYPAISA" }, label = { Text("EasyPaisa") })
                        FilterChip(selected = method == "IBAN", onClick = { method = "IBAN" }, label = { Text("Bank IBAN") })
                    }
                    OutlinedTextField(
                        value = accountInfo,
                        onValueChange = { accountInfo = it },
                        label = { Text(if (method == "EASYPAISA") "EasyPaisa Number" else "Bank IBAN Number") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountStr.toLongOrNull() ?: 0L
                        if (amt > 0L && accountInfo.isNotBlank()) {
                            onSubmitWithdrawal(amt, method, accountInfo)
                            showWithdrawDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Submit Cashout") }
            },
            dismissButton = { TextButton(onClick = { showWithdrawDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun CreditsScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val credits = listOf(
        Triple("App Developer", "AMMAR H4CK3R", Icons.Filled.Code),
        Triple("Voice Dubber", "Zarun Iqbal", Icons.Filled.RecordVoiceOver),
        Triple("Tester", "Sameer", Icons.Filled.Verified),
        Triple("Partner", "Arsalan", Icons.Filled.Handshake)
    )

    val infiniteTransition = rememberInfiniteTransition(label = "creditsGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Reverse),
        label = "glowAlpha"
    )

    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("credits_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextBerry)
                }
                Text("Credits", style = MaterialTheme.typography.headlineSmall.copy(color = TextBerry))
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(RosePrimary.copy(alpha = glowAlpha), RoyalPurple, VipGold)))
                    .padding(22.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("LunaParty Studio", style = MaterialTheme.typography.headlineMedium.copy(color = Color.White))
                    Spacer(Modifier.height(4.dp))
                    Text("Crafted with passion & real-time voice magic", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(18.dp))

            credits.forEachIndexed { idx, (role, name, icon) ->
                val animProgress = remember { Animatable(0f) }
                LaunchedEffect(idx) {
                    delay(idx * 120L)
                    animProgress.animateTo(1f, animationSpec = tween(420))
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp)
                        .alpha(animProgress.value)
                        .graphicsLayer {
                            translationY = (1f - animProgress.value) * 32f
                        }
                        .border(1.5.dp, VipGold.copy(alpha = 0.6f * glowAlpha), RoundedCornerShape(22.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(RosePrimary, RoyalPurple))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = role, tint = Color.White)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(role, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                            Spacer(Modifier.height(2.dp))
                            Text(name, style = MaterialTheme.typography.titleLarge.copy(color = TextBerry))
                        }
                    }
                }
            }
        }
    }
}
