package com.lunaparty.shared.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonetizationOn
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunaparty.shared.core.BillingUiState
import com.lunaparty.shared.data.CoinPackage
import com.lunaparty.shared.data.PaymentSettings
import com.lunaparty.shared.data.Reseller
import com.lunaparty.shared.data.TopUpRequest
import com.lunaparty.shared.data.UserProfile
import com.lunaparty.shared.ui.components.PastelCreamBackground
import com.lunaparty.shared.ui.components.VipAnimatedAvatar
import com.lunaparty.shared.ui.theme.CardBorderPink
import com.lunaparty.shared.ui.theme.CardWhite
import com.lunaparty.shared.ui.theme.OnlineGreen
import com.lunaparty.shared.ui.theme.RosePrimary
import com.lunaparty.shared.ui.theme.RoyalPurple
import com.lunaparty.shared.ui.theme.TextBerry
import com.lunaparty.shared.ui.theme.TextMutedPlum
import com.lunaparty.shared.ui.theme.VipGold
import com.lunaparty.shared.ui.theme.VipGoldDark
import com.lunaparty.shared.ui.theme.VipGoldLight

@Composable
fun RechargeScreen(
    currentUser: UserProfile,
    paymentSettings: PaymentSettings,
    packages: List<CoinPackage>,
    resellers: List<Reseller>,
    topUpHistory: List<TopUpRequest>,
    billingState: BillingUiState,
    onBack: () -> Unit,
    onGooglePlayCheckout: (CoinPackage) -> Unit,
    onSubmitOfflineTransfer: (CoinPackage, method: String, referenceCode: String) -> Unit,
    onContactReseller: (Reseller) -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler { onBack() }
    val clipboard = LocalClipboardManager.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showRecordsDialog by remember { mutableStateOf(false) }
    var offlineReceiptPkg by remember { mutableStateOf<CoinPackage?>(null) }
    var offlineMethod by remember { mutableStateOf("SADAPAY") }
    var referenceCode by remember { mutableStateOf("") }

    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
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
                TextButton(
                    onClick = { showRecordsDialog = true },
                    modifier = Modifier.testTag("coins_record_button")
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Coins record", color = RoyalPurple, fontWeight = FontWeight.Bold)
                }
            }

            // Wallet Balance Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(listOf(RosePrimary, RoyalPurple, VipGoldDark))
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Available Coin Balance", color = Color.White.copy(alpha = 0.88f), fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = VipGoldLight, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${currentUser.coins}",
                                style = MaterialTheme.typography.headlineLarge.copy(color = Color.White)
                            )
                        }
                    }
                    Surface(color = Color.White.copy(alpha = 0.22f), shape = RoundedCornerShape(50)) {
                        Text(
                            text = if (selectedTab == 0) "Google Card" else "IBAN & SadaPay",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = RosePrimary,
                indicator = { positions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                        height = 3.dp,
                        color = RosePrimary
                    )
                },
                divider = {}
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.testTag("recharge_online_tab"),
                    text = {
                        Text(
                            text = "Recharge",
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 0) TextBerry else TextMutedPlum
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.testTag("recharge_offline_tab"),
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Offline Recharge",
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 1) TextBerry else TextMutedPlum
                            )
                            Spacer(Modifier.width(5.dp))
                            Surface(color = Color(0xFFDCFCE7), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "More Discounts",
                                    color = OnlineGreen,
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
                // TAB 1: GOOGLE PLAY CARD BILLING ONLY (NO EASYPAISA / NO JAZZCASH)
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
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
                                Icon(Icons.Filled.CreditCard, contentDescription = null, tint = RoyalPurple)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Google Play Card & Google Pay",
                                        fontWeight = FontWeight.Bold,
                                        color = TextBerry
                                    )
                                    Text(
                                        text = billingState.statusMessage ?: if (billingState.isReady)
                                            "Google Play Billing connected. Tap any bundle to pay by card."
                                        else
                                            "Card purchases are processed exclusively through Google Play.",
                                        fontSize = 12.sp,
                                        color = TextMutedPlum
                                    )
                                }
                            }
                        }
                    }

                    val chunked = packages.chunked(2)
                    items(chunked) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { pkg ->
                                val storePrice = billingState.productsById[pkg.googleProductId]
                                    ?.oneTimePurchaseOfferDetails?.formattedPrice
                                CoinBundleCard(
                                    pkg = pkg,
                                    priceOverride = storePrice,
                                    actionHint = "Google Pay",
                                    modifier = Modifier.weight(1f),
                                    onClick = { onGooglePlayCheckout(pkg) }
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                // TAB 2: OFFLINE RECHARGE
                // 1) Coins List FIRST
                // 2) Live Admin-Editable Bank IBAN & SadaPay Number right with Coins List
                // 3) Reseller ID Card (AMMAR H4CK3R) -> tapping Message opens chat with IBAN & SadaPay
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Text(
                            text = "1. Coins List (Offline Discount Packages)",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold)
                        )
                    }

                    val chunked = packages.chunked(2)
                    items(chunked) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { pkg ->
                                CoinBundleCard(
                                    pkg = pkg,
                                    priceOverride = null,
                                    actionHint = "Tap to Pay IBAN",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        offlineReceiptPkg = pkg
                                        referenceCode = ""
                                    }
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }

                    // Live Admin-Managed IBAN + SadaPay Card right alongside Coins List
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, VipGold, RoundedCornerShape(22.dp))
                                .testTag("offline_iban_sadapay_card")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = RoyalPurple)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "2. Official Bank IBAN & SadaPay",
                                        style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = paymentSettings.offlineNotice,
                                    fontSize = 12.sp,
                                    color = TextMutedPlum
                                )
                                Spacer(Modifier.height(10.dp))

                                PaymentCopyRow(
                                    label = "Bank IBAN",
                                    value = paymentSettings.ibanNumber,
                                    onCopy = {
                                        clipboard.setText(AnnotatedString(paymentSettings.ibanNumber))
                                        onNotify("IBAN copied: ${paymentSettings.ibanNumber}")
                                    }
                                )
                                Spacer(Modifier.height(8.dp))
                                PaymentCopyRow(
                                    label = "SadaPay Number",
                                    value = paymentSettings.sadaPayNumber,
                                    onCopy = {
                                        clipboard.setText(AnnotatedString(paymentSettings.sadaPayNumber))
                                        onNotify("SadaPay number copied: ${paymentSettings.sadaPayNumber}")
                                    }
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Account Title: ${paymentSettings.accountHolderName}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RoyalPurple
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "3. Official Offline Reseller ID",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold)
                        )
                    }

                    items(resellers, key = { it.id }) { reseller ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CardBorderPink, RoundedCornerShape(22.dp))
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
                                    size = 54.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = reseller.displayName,
                                        style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold)
                                    )
                                    Surface(color = Color(0xFFDCFCE7), shape = RoundedCornerShape(50)) {
                                        Text(
                                            text = "ID: ${reseller.resellerUserId} • ${reseller.badgeLabel}",
                                            color = OnlineGreen,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = reseller.discountNote.ifBlank { "Tap Message to get live IBAN & SadaPay" },
                                        fontSize = 12.sp,
                                        color = TextMutedPlum
                                    )
                                }
                                Button(
                                    onClick = { onContactReseller(reseller) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("contact_reseller_${reseller.id}")
                                ) {
                                    Icon(Icons.Filled.ChatBubble, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Message", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    offlineReceiptPkg?.let { pkg ->
        AlertDialog(
            onDismissRequest = { offlineReceiptPkg = null },
            title = { Text("Offline Transfer • ${pkg.coins} Coins") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pay PKR ${pkg.pricePkr} to:\nIBAN: ${paymentSettings.ibanNumber}\nSadaPay: ${paymentSettings.sadaPayNumber}\nTitle: ${paymentSettings.accountHolderName}",
                        fontSize = 12.sp,
                        color = TextBerry,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SADAPAY" to "SadaPay", "OFFLINE_IBAN" to "Bank IBAN").forEach { (key, title) ->
                            val selected = offlineMethod == key
                            OutlinedButton(
                                onClick = { offlineMethod = key },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (selected) RosePrimary.copy(alpha = 0.14f) else Color.Transparent
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(title, fontSize = 12.sp, color = if (selected) RosePrimary else TextBerry)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = referenceCode,
                        onValueChange = { referenceCode = it },
                        label = { Text("Transaction ID / Transfer Ref") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitOfflineTransfer(pkg, offlineMethod, referenceCode)
                        offlineReceiptPkg = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Submit Proof") }
            },
            dismissButton = {
                TextButton(onClick = { offlineReceiptPkg = null }) { Text("Cancel") }
            }
        )
    }

    if (showRecordsDialog) {
        AlertDialog(
            onDismissRequest = { showRecordsDialog = false },
            title = { Text("Coins Record") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val myHistory = topUpHistory.filter { it.userId == currentUser.userId }
                    if (myHistory.isEmpty()) {
                        Text("No coin recharge records yet.", color = TextMutedPlum)
                    } else {
                        myHistory.take(10).forEach { req ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("+${req.coins} Coins (${req.paymentMethod})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = req.status,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (req.status == "COMPLETED") OnlineGreen else RosePrimary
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
private fun PaymentCopyRow(
    label: String,
    value: String,
    onCopy: () -> Unit
) {
    Surface(
        color = Color(0xFFFFF5FA),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorderPink, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, fontSize = 11.sp, color = TextMutedPlum)
                Text(value, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = TextBerry)
            }
            OutlinedButton(onClick = onCopy, shape = RoundedCornerShape(50)) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy $label", modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Copy", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CoinBundleCard(
    pkg: CoinPackage,
    priceOverride: String?,
    actionHint: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .border(1.dp, if (pkg.badgeTag.isNotBlank()) VipGold else CardBorderPink, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("coin_package_${pkg.coins}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (pkg.badgeTag.isNotBlank()) {
                Surface(color = VipGoldLight, shape = RoundedCornerShape(50)) {
                    Text(
                        text = pkg.badgeTag,
                        color = VipGoldDark,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
            } else {
                Spacer(Modifier.height(18.dp))
            }
            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = VipGold, modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(6.dp))
            Text("${pkg.coins} Coins", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = TextBerry))
            Spacer(Modifier.height(4.dp))
            Surface(color = RosePrimary, shape = RoundedCornerShape(50)) {
                Text(
                    text = priceOverride ?: "PKR ${pkg.pricePkr}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(actionHint, fontSize = 10.sp, color = TextMutedPlum)
        }
    }
}
