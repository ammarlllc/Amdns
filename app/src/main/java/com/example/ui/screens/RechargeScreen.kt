package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CoinPackage
import com.example.data.LunaConstants
import com.example.data.Reseller
import com.example.data.TopUpRequest
import com.example.data.UserProfile
import com.example.ui.components.PastelCreamBackground
import com.example.ui.components.VipAnimatedAvatar
import com.example.ui.theme.CardBorderPink
import com.example.ui.theme.CardWhite
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextBerry
import com.example.ui.theme.TextMutedPlum
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipGoldLight

@Composable
fun RechargeScreen(
    currentUser: UserProfile,
    packages: List<CoinPackage>,
    resellers: List<Reseller>,
    topUpHistory: List<TopUpRequest>,
    onBack: () -> Unit,
    onPurchase: (CoinPackage, method: String, refCode: String) -> Unit,
    onContactReseller: (Reseller) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedPackage by remember { mutableStateOf<CoinPackage?>(null) }
    var showRecordsDialog by remember { mutableStateOf(false) }

    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("recharge_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextBerry)
                }
                Text(
                    text = "Recharge Coins",
                    style = MaterialTheme.typography.titleLarge.copy(color = TextBerry),
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { showRecordsDialog = true }) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Coins record", color = RoyalPurple, fontWeight = FontWeight.SemiBold)
                }
            }

            // Top Banner & Balance
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(listOf(RosePrimary, RoyalPurple)))
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Current Coin Balance", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = VipGoldLight, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = currentUser.coins.toString(),
                                style = MaterialTheme.typography.displaySmall.copy(color = Color.White)
                            )
                        }
                    }
                    Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                        Text(
                            text = "Card • EasyPaisa • IBAN",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Tabs: Recharge | Offline Recharge (More Discounts)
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
                divider = {}
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Recharge", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Offline Recharge", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Surface(color = VipGoldLight, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "More Discounts",
                                    color = TextBerry,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                )
            }

            if (selectedTab == 0) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(packages, key = { it.id }) { pkg ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, CardBorderPink, RoundedCornerShape(20.dp))
                                .clickable { selectedPackage = pkg }
                        ) {
                            Box(modifier = Modifier.padding(14.dp)) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (pkg.badgeTag.isNotBlank()) {
                                        Surface(color = RosePrimary, shape = RoundedCornerShape(50)) {
                                            Text(
                                                text = pkg.badgeTag,
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                    } else {
                                        Spacer(Modifier.height(20.dp))
                                    }
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = VipGold, modifier = Modifier.size(34.dp))
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "${pkg.coins} Coins",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = TextBerry)
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Surface(color = Color(0xFFFFE5F0), shape = RoundedCornerShape(50)) {
                                        Text(
                                            text = "PKR ${pkg.pricePkr}",
                                            color = RosePrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Surface(
                            color = Color(0xFFF3EBFF),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Find resellers to recharge and enjoy more discounts!",
                                color = RoyalPurple,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                    items(resellers, key = { it.id }) { reseller ->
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
                                VipAnimatedAvatar(
                                    displayName = reseller.displayName,
                                    avatarUrl = reseller.avatarUrl,
                                    vipLevel = 6L,
                                    animatedFrame = "GOLD_SPARKLE",
                                    online = reseller.online,
                                    size = 52.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = reseller.displayName,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextBerry)
                                        )
                                        Surface(color = Color(0xFFD1FAE5), shape = RoundedCornerShape(50)) {
                                            Text(
                                                text = reseller.badgeLabel,
                                                color = Color(0xFF065F46),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = if (reseller.online) "Online • ${reseller.contactHandle}" else "Away • ${reseller.contactHandle}",
                                        color = if (reseller.online) OnlineGreen else TextMutedPlum,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    if (reseller.discountNote.isNotBlank()) {
                                        Text(reseller.discountNote, color = TextMutedPlum, fontSize = 12.sp)
                                    }
                                }
                                Button(
                                    onClick = { onContactReseller(reseller) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text("Contact", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedPackage?.let { pkg ->
        var paymentMethod by remember { mutableStateOf("EASYPAISA") }
        var refInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { selectedPackage = null },
            title = { Text("Pay PKR ${pkg.pricePkr} for ${pkg.coins} Coins") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select Payment Method:", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PaymentOptionButton("Card", Icons.Filled.CreditCard, paymentMethod == "CARD", Modifier.weight(1f)) {
                            paymentMethod = "CARD"
                        }
                        PaymentOptionButton("EasyPaisa", Icons.Filled.PhoneAndroid, paymentMethod == "EASYPAISA", Modifier.weight(1f)) {
                            paymentMethod = "EASYPAISA"
                        }
                        PaymentOptionButton("IBAN", Icons.Filled.AccountBalance, paymentMethod == "IBAN", Modifier.weight(1f)) {
                            paymentMethod = "IBAN"
                        }
                    }

                    if (paymentMethod == "IBAN") {
                        Surface(
                            color = Color(0xFFFFF5F8),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, RosePrimary, RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Direct Bank Transfer IBAN", fontSize = 11.sp, color = TextMutedPlum)
                                    Text(
                                        text = LunaConstants.OFFICIAL_IBAN,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = TextBerry
                                    )
                                }
                                IconButton(onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("IBAN", LunaConstants.OFFICIAL_IBAN))
                                }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy IBAN", tint = RosePrimary)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = refInput,
                        onValueChange = { refInput = it },
                        label = {
                            Text(
                                when (paymentMethod) {
                                    "CARD" -> "Card Last 4 Digits / Auth Code"
                                    "EASYPAISA" -> "EasyPaisa Mobile / TID"
                                    else -> "Bank Transfer TID / Reference"
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPurchase(pkg, paymentMethod, refInput.ifBlank { "$paymentMethod-VERIFIED" })
                        selectedPackage = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) {
                    Text(if (paymentMethod == "IBAN") "Submit Transfer" else "Pay & Credit Now")
                }
            },
            dismissButton = { TextButton(onClick = { selectedPackage = null }) { Text("Cancel") } }
        )
    }

    if (showRecordsDialog) {
        AlertDialog(
            onDismissRequest = { showRecordsDialog = false },
            title = { Text("Coins Record") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (topUpHistory.isEmpty()) {
                        Text("No coin recharge transactions yet.", color = TextMutedPlum)
                    } else {
                        topUpHistory.take(8).forEach { rec ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("+${rec.coins} Coins (${rec.paymentMethod})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("PKR ${rec.pricePkr} • ${rec.referenceCode}", fontSize = 11.sp, color = TextMutedPlum)
                                }
                                Text(
                                    text = rec.status,
                                    color = if (rec.status == "COMPLETED") OnlineGreen else VipGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showRecordsDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun PaymentOptionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) RosePrimary else Color(0xFFF5F5F5),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .height(54.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = if (selected) Color.White else TextBerry, modifier = Modifier.size(18.dp))
            Text(label, color = if (selected) Color.White else TextBerry, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
