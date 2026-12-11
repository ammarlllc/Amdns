package com.lunaparty.shared.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.ReceiptLong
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunaparty.shared.R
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
    onNotify: (String) -> Unit,
    onClearBillingStatus: () -> Unit = {}
) {
    BackHandler { onBack() }
    val clipboard = LocalClipboardManager.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showRecordsDialog by remember { mutableStateOf(false) }
    var offlineReceiptPkg by remember { mutableStateOf<CoinPackage?>(null) }
    var offlineMethod by remember { mutableStateOf("SADAPAY") }
    var referenceCode by remember { mutableStateOf("") }
    var showBillingFallbackDialog by remember { mutableStateOf(false) }

    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Header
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
                    style = MaterialTheme.typography.titleLarge.copy(color = TextBerry, fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = { showRecordsDialog = true },
                    modifier = Modifier.testTag("coins_record_button")
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = TextBerry, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Coins record", color = TextBerry, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }

            // SUGO-style Promotional Banner Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(92.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, VipGold.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_vip_banner),
                    contentDescription = "Glory Gala Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xBB3B1D0A), Color(0x885C1D42), Color(0x33000000))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column {
                        Text(
                            text = "2026 GLORY GALA",
                            color = VipGoldLight,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Top-up Carnival • Instant Coin Bonuses",
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Clean Balance Strip matching SUGO layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Balance",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextBerry
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.MonetizationOn,
                            contentDescription = null,
                            tint = VipGold,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${currentUser.coins}",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = TextBerry,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }

                Surface(
                    color = if (selectedTab == 0) Color(0xFFF3EBFF) else Color(0xFFDCFCE7),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (selectedTab == 0) "Google Card / Play" else "IBAN & SadaPay",
                        color = if (selectedTab == 0) RoyalPurple else OnlineGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Crisp custom tab bar so "Offline Recharge" + "More Discounts" never wrap awkwardly
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { selectedTab = 0 }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("recharge_online_tab")
                ) {
                    Text(
                        text = "Recharge",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (selectedTab == 0) TextBerry else TextMutedPlum,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(2.5.dp)
                            .background(if (selectedTab == 0) TextBerry else Color.Transparent, RoundedCornerShape(2.dp))
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { selectedTab = 1 }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("recharge_offline_tab")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Offline Recharge",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (selectedTab == 1) TextBerry else TextMutedPlum,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(Modifier.width(6.dp))
                        Surface(color = Color(0xFFDCFCE7), shape = RoundedCornerShape(50)) {
                            Text(
                                text = "More Discounts",
                                color = OnlineGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(110.dp)
                            .height(2.5.dp)
                            .background(if (selectedTab == 1) TextBerry else Color.Transparent, RoundedCornerShape(2.dp))
                    )
                }
            }

            HorizontalDivider(color = CardBorderPink.copy(alpha = 0.7f))

            if (selectedTab == 0) {
                // TAB 1: GOOGLE PLAY CARD BILLING ONLY (NO EASYPAISA / NO JAZZCASH)
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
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
                                        text = "Card payments are processed exclusively by Google Play. Prefer direct bank transfer? Tap Offline Recharge.",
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
                                OnlineCoinBundleCard(
                                    pkg = pkg,
                                    priceOverride = storePrice,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        val hasSku = billingState.productsById[pkg.googleProductId] != null
                                        if (billingState.isReady && hasSku) {
                                            onGooglePlayCheckout(pkg)
                                        } else {
                                            onGooglePlayCheckout(pkg)
                                            showBillingFallbackDialog = true
                                        }
                                    }
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                // TAB 2: OFFLINE RECHARGE (Matches SUGO Reference + Live IBAN / SadaPay + Compact Coins List)
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // SUGO gray/blush pill sub-header
                    item {
                        Surface(
                            color = Color(0xFFF3F0F6),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Find resellers to recharge and enjoy more discounts!",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextMutedPlum,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }

                    // 1) Official Reseller ID Cards AT THE TOP (matching SUGO screenshot)
                    items(resellers, key = { it.id }) { reseller ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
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
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = TextBerry,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (reseller.online) "Online • ID: ${reseller.resellerUserId}" else "ID: ${reseller.resellerUserId}",
                                        fontSize = 12.sp,
                                        color = TextMutedPlum
                                    )
                                    if (reseller.discountNote.isNotBlank()) {
                                        Text(
                                            text = reseller.discountNote,
                                            fontSize = 11.sp,
                                            color = RoyalPurple,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = { onContactReseller(reseller) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("contact_reseller_${reseller.id}")
                                ) {
                                    Text("Contact", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // 2) Live Admin-Editable Bank IBAN & SadaPay Card (Immediately accessible right below Reseller)
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, VipGold, RoundedCornerShape(20.dp))
                                .testTag("offline_iban_sadapay_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Bank IBAN & SadaPay",
                                            style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold)
                                        )
                                    }
                                    Surface(color = Color(0xFFF3EBFF), shape = RoundedCornerShape(50)) {
                                        Text(
                                            text = paymentSettings.accountHolderName,
                                            color = RoyalPurple,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                PaymentCopyRow(
                                    label = "Bank IBAN",
                                    value = paymentSettings.ibanNumber,
                                    onCopy = {
                                        clipboard.setText(AnnotatedString(paymentSettings.ibanNumber))
                                        onNotify("IBAN copied: ${paymentSettings.ibanNumber}")
                                    }
                                )
                                Spacer(Modifier.height(6.dp))
                                PaymentCopyRow(
                                    label = "SadaPay Number",
                                    value = paymentSettings.sadaPayNumber,
                                    onCopy = {
                                        clipboard.setText(AnnotatedString(paymentSettings.sadaPayNumber))
                                        onNotify("SadaPay copied: ${paymentSettings.sadaPayNumber}")
                                    }
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = paymentSettings.offlineNotice,
                                    fontSize = 11.sp,
                                    color = TextMutedPlum
                                )
                            }
                        }
                    }

                    // 3) Compact 3-Column Coins List (Admin-Editable Packages & PKR rates)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Coins List (Tap bundle to submit proof)",
                                style = MaterialTheme.typography.titleSmall.copy(color = TextBerry, fontWeight = FontWeight.Bold)
                            )
                            Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = RosePrimary, modifier = Modifier.size(18.dp))
                        }
                    }

                    val chunked3 = packages.chunked(3)
                    items(chunked3) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { pkg ->
                                CompactOfflineCoinCard(
                                    pkg = pkg,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        offlineReceiptPkg = pkg
                                        referenceCode = ""
                                    }
                                )
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBillingFallbackDialog) {
        AlertDialog(
            onDismissRequest = {
                onClearBillingStatus()
                showBillingFallbackDialog = false
            },
            title = { Text("Google Play Checkout") },
            text = {
                Text(
                    billingState.statusMessage
                        ?: "In-app Play Store coin SKUs require an active Google Play Store track. You can switch to Offline Recharge to transfer via Bank IBAN or SadaPay right now."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearBillingStatus()
                        showBillingFallbackDialog = false
                        selectedTab = 1
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) { Text("Use Offline Recharge") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onClearBillingStatus()
                        showBillingFallbackDialog = false
                    }
                ) { Text("Close") }
            }
        )
    }

    offlineReceiptPkg?.let { pkg ->
        AlertDialog(
            onDismissRequest = { offlineReceiptPkg = null },
            title = { Text("Offline Transfer • ${pkg.coins} Coins") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Transfer PKR ${pkg.pricePkr} to:\nIBAN: ${paymentSettings.ibanNumber}\nSadaPay: ${paymentSettings.sadaPayNumber}\nTitle: ${paymentSettings.accountHolderName}",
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
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorderPink, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, fontSize = 10.sp, color = TextMutedPlum)
                Text(
                    text = value,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextBerry,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = onCopy,
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy $label", modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text("Copy", fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun OnlineCoinBundleCard(
    pkg: CoinPackage,
    priceOverride: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .border(1.dp, if (pkg.badgeTag.isNotBlank()) VipGold else CardBorderPink, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("coin_package_${pkg.coins}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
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
                Spacer(Modifier.height(4.dp))
            } else {
                Spacer(Modifier.height(16.dp))
            }
            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = VipGold, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(4.dp))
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
            Spacer(Modifier.height(3.dp))
            Text("Google Pay", fontSize = 10.sp, color = TextMutedPlum)
        }
    }
}

@Composable
private fun CompactOfflineCoinCard(
    pkg: CoinPackage,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(1.dp, if (pkg.badgeTag.isNotBlank()) VipGold else CardBorderPink, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("coin_package_${pkg.coins}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = VipGold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(3.dp))
            Text(
                text = "${pkg.coins}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = TextBerry,
                maxLines = 1
            )
            Text("Coins", fontSize = 10.sp, color = TextMutedPlum)
            Spacer(Modifier.height(5.dp))
            Surface(color = RosePrimary, shape = RoundedCornerShape(50)) {
                Text(
                    text = "PKR ${pkg.pricePkr}",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}
