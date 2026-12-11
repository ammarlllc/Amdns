package com.lunaparty.admin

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunaparty.shared.data.CoinPackage
import com.lunaparty.shared.data.LunaConstants
import com.lunaparty.shared.data.MomentPost
import com.lunaparty.shared.data.PaymentSettings
import com.lunaparty.shared.data.Reseller
import com.lunaparty.shared.data.TopUpRequest
import com.lunaparty.shared.data.UserProfile
import com.lunaparty.shared.data.VerificationLog
import com.lunaparty.shared.data.VoicePack
import com.lunaparty.shared.data.WithdrawalRequest
import com.lunaparty.shared.ui.components.PastelCreamBackground
import com.lunaparty.shared.ui.components.VipAnimatedAvatar
import com.lunaparty.shared.ui.components.VipOrRoleBadge
import com.lunaparty.shared.ui.theme.CardBorderPink
import com.lunaparty.shared.ui.theme.CardWhite
import com.lunaparty.shared.ui.theme.ErrorCrimson
import com.lunaparty.shared.ui.theme.OnlineGreen
import com.lunaparty.shared.ui.theme.RosePrimary
import com.lunaparty.shared.ui.theme.RoyalPurple
import com.lunaparty.shared.ui.theme.RoyalPurpleDeep
import com.lunaparty.shared.ui.theme.TextBerry
import com.lunaparty.shared.ui.theme.TextMutedPlum
import com.lunaparty.shared.ui.theme.VipGold
import com.lunaparty.shared.ui.theme.VipGoldLight

@Composable
fun AdminControlScreen(
    adminProfile: UserProfile,
    paymentSettings: PaymentSettings,
    users: List<UserProfile>,
    moments: List<MomentPost>,
    packages: List<CoinPackage>,
    resellers: List<Reseller>,
    voicePacks: List<VoicePack>,
    topUps: List<TopUpRequest>,
    withdrawals: List<WithdrawalRequest>,
    verificationLogs: List<VerificationLog>,
    isCloudConnected: Boolean,
    onSavePaymentSettings: (iban: String, sadaPay: String, holderName: String, notice: String) -> Unit,
    onSavePackage: (CoinPackage) -> Unit,
    onDeletePackage: (String) -> Unit,
    onApproveTopUp: (TopUpRequest, Boolean) -> Unit,
    onUpdateWithdrawal: (WithdrawalRequest, String) -> Unit,
    onBanUser: (UserProfile, Boolean) -> Unit,
    onAdjustWallet: (UserProfile, coinDelta: Long, diamondDelta: Long) -> Unit,
    onUpdatePrivileges: (UserProfile, vip: Long, badge: String, frame: String, bgs: List<String>, customVoiceUrl: String) -> Unit,
    onDeleteMoment: (String) -> Unit,
    onSaveReseller: (Reseller) -> Unit,
    onDeleteReseller: (String) -> Unit,
    onSaveVoicePack: (VoicePack) -> Unit,
    onPreviewVoicePack: (VoicePack) -> Unit,
    onSignOut: () -> Unit
) {
    val tabs = listOf("IBAN & Coins", "Approvals", "Users & Logs", "Moments", "Resellers & MP3")
    var selectedTab by remember { mutableIntStateOf(0) }

    var editingUser by remember { mutableStateOf<UserProfile?>(null) }
    var showAddPkgDialog by remember { mutableStateOf(false) }
    var showAddResellerDialog by remember { mutableStateOf(false) }
    var showAddVoiceDialog by remember { mutableStateOf(false) }

    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Royal Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(RoyalPurpleDeep, RoyalPurple, RosePrimary)))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = VipGoldLight, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("LunaAdmin Control", style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.ExtraBold))
                        Text(
                            text = "${adminProfile.displayName} • " + if (isCloudConnected) "Supabase Live Sync" else "Local Room Storage",
                            color = VipGoldLight,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onSignOut, modifier = Modifier.testTag("admin_sign_out_button")) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", tint = Color.White)
                    }
                }
            }

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = CardWhite,
                contentColor = RoyalPurple,
                edgePadding = 8.dp,
                indicator = { positions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                        height = 3.dp,
                        color = RoyalPurple
                    )
                },
                divider = {}
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == idx) TextBerry else TextMutedPlum
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> IbanAndCoinsTab(
                    paymentSettings = paymentSettings,
                    packages = packages,
                    onSavePaymentSettings = onSavePaymentSettings,
                    onOpenAddPackage = { showAddPkgDialog = true },
                    onDeletePackage = onDeletePackage
                )

                1 -> ApprovalsTab(
                    topUps = topUps,
                    withdrawals = withdrawals,
                    onApproveTopUp = onApproveTopUp,
                    onUpdateWithdrawal = onUpdateWithdrawal
                )

                2 -> UsersAndLogsTab(
                    users = users,
                    logs = verificationLogs,
                    onBanUser = onBanUser,
                    onAdjustWallet = onAdjustWallet,
                    onEditPrivileges = { editingUser = it }
                )

                3 -> MomentsModerationTab(
                    moments = moments,
                    onDeleteMoment = onDeleteMoment
                )

                else -> ResellersAndVoiceTab(
                    resellers = resellers,
                    voicePacks = voicePacks,
                    onOpenAddReseller = { showAddResellerDialog = true },
                    onDeleteReseller = onDeleteReseller,
                    onOpenAddVoice = { showAddVoiceDialog = true },
                    onPreviewVoicePack = onPreviewVoicePack
                )
            }
        }
    }

    editingUser?.let { target ->
        EditUserPrivilegesDialog(
            user = target,
            onDismiss = { editingUser = null },
            onSave = { vip, badge, frame, bgs, voiceUrl ->
                onUpdatePrivileges(target, vip, badge, frame, bgs, voiceUrl)
                editingUser = null
            }
        )
    }

    if (showAddPkgDialog) {
        var coinsText by remember { mutableStateOf("10000") }
        var priceText by remember { mutableStateOf("4900") }
        var skuText by remember { mutableStateOf("coins_10000") }
        var badgeTag by remember { mutableStateOf("Best value") }
        AlertDialog(
            onDismissRequest = { showAddPkgDialog = false },
            title = { Text("Add / Update Coin Bundle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = coinsText, onValueChange = { coinsText = it.filter { c -> c.isDigit() } }, label = { Text("Coins") }, singleLine = true)
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it.filter { c -> c.isDigit() } }, label = { Text("Price (PKR)") }, singleLine = true)
                    OutlinedTextField(value = skuText, onValueChange = { skuText = it }, label = { Text("Google Play Product ID") }, singleLine = true)
                    OutlinedTextField(value = badgeTag, onValueChange = { badgeTag = it }, label = { Text("Badge (e.g. Best seller)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val c = coinsText.toLongOrNull() ?: 1000L
                        val p = priceText.toLongOrNull() ?: 500L
                        onSavePackage(
                            CoinPackage(
                                id = "pkg_$c",
                                coins = c,
                                pricePkr = p,
                                googleProductId = skuText.ifBlank { "coins_$c" },
                                badgeTag = badgeTag,
                                sortOrder = packages.size + 1L
                            )
                        )
                        showAddPkgDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddPkgDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddResellerDialog) {
        var uid by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("Verified Reseller • Instant Coins") }
        var ibanOv by remember { mutableStateOf("") }
        var sadaOv by remember { mutableStateOf("") }
        var online by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddResellerDialog = false },
            title = { Text("Add Offline Reseller") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = uid, onValueChange = { uid = it }, label = { Text("Reseller ID") }, singleLine = true)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Discount Note") }, singleLine = true)
                    OutlinedTextField(value = ibanOv, onValueChange = { ibanOv = it }, label = { Text("Custom IBAN (optional)") }, singleLine = true)
                    OutlinedTextField(value = sadaOv, onValueChange = { sadaOv = it }, label = { Text("Custom SadaPay (optional)") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Online", modifier = Modifier.weight(1f))
                        Switch(checked = online, onCheckedChange = { online = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (uid.isNotBlank() && name.isNotBlank()) {
                            onSaveReseller(
                                Reseller(
                                    resellerUserId = uid.trim(),
                                    displayName = name.trim(),
                                    online = online,
                                    discountNote = note.trim(),
                                    contactHandle = "ID: ${uid.trim()}",
                                    ibanOverride = ibanOv.trim(),
                                    sadaPayOverride = sadaOv.trim()
                                )
                            )
                            showAddResellerDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) { Text("Save Reseller") }
            },
            dismissButton = { TextButton(onClick = { showAddResellerDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddVoiceDialog) {
        var targetType by remember { mutableStateOf("BADGE") }
        var targetKey by remember { mutableStateOf("OFFICIAL") }
        var title by remember { mutableStateOf("Custom Entry MP3") }
        var assetFile by remember { mutableStateOf("official.mp3") }
        var cloudUrl by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddVoiceDialog = false },
            title = { Text("Add / Map Entry .MP3 Voice Pack") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("BADGE", "USER").forEach { t ->
                            FilterChip(selected = targetType == t, onClick = { targetType = t }, label = { Text(t) })
                        }
                    }
                    OutlinedTextField(value = targetKey, onValueChange = { targetKey = it }, label = { Text(if (targetType == "BADGE") "Badge Key (e.g. OFFICIAL)" else "Target User ID") }, singleLine = true)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Pack Title") }, singleLine = true)
                    OutlinedTextField(value = assetFile, onValueChange = { assetFile = it }, label = { Text("Bundled Asset Filename (.mp3)") }, singleLine = true)
                    OutlinedTextField(value = cloudUrl, onValueChange = { cloudUrl = it }, label = { Text("Or Cloud MP3 URL (optional)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveVoicePack(
                            VoicePack(
                                targetType = targetType,
                                targetKey = targetKey.trim(),
                                title = title.trim(),
                                assetFileName = assetFile.trim(),
                                cloudAudioUrl = cloudUrl.trim()
                            )
                        )
                        showAddVoiceDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) { Text("Save MP3 Pack") }
            },
            dismissButton = { TextButton(onClick = { showAddVoiceDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun IbanAndCoinsTab(
    paymentSettings: PaymentSettings,
    packages: List<CoinPackage>,
    onSavePaymentSettings: (iban: String, sadaPay: String, holderName: String, notice: String) -> Unit,
    onOpenAddPackage: () -> Unit,
    onDeletePackage: (String) -> Unit
) {
    var iban by remember(paymentSettings.ibanNumber) { mutableStateOf(paymentSettings.ibanNumber) }
    var sadaPay by remember(paymentSettings.sadaPayNumber) { mutableStateOf(paymentSettings.sadaPayNumber) }
    var holderName by remember(paymentSettings.accountHolderName) { mutableStateOf(paymentSettings.accountHolderName) }
    var notice by remember(paymentSettings.offlineNotice) { mutableStateOf(paymentSettings.offlineNotice) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, VipGold, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = RoyalPurple)
                        Spacer(Modifier.width(8.dp))
                        Text("Live Bank IBAN & SadaPay Config", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextBerry))
                    }
                    Text(
                        text = "Changes update immediately in User App's Offline Recharge & Reseller Chat.",
                        fontSize = 12.sp,
                        color = TextMutedPlum
                    )
                    OutlinedTextField(
                        value = iban,
                        onValueChange = { iban = it },
                        label = { Text("Official Bank IBAN") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_iban_input")
                    )
                    OutlinedTextField(
                        value = sadaPay,
                        onValueChange = { sadaPay = it },
                        label = { Text("Official SadaPay Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_sadapay_input")
                    )
                    OutlinedTextField(
                        value = holderName,
                        onValueChange = { holderName = it },
                        label = { Text("Account Holder Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notice,
                        onValueChange = { notice = it },
                        label = { Text("Offline Recharge Instructions") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSavePaymentSettings(iban, sadaPay, holderName, notice) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_payment_settings_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Update Live IBAN & SadaPay")
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Coin Top-Up Bundles", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextBerry))
                Button(onClick = onOpenAddPackage, colors = ButtonDefaults.buttonColors(containerColor = RosePrimary), shape = RoundedCornerShape(50)) {
                    Text("+ Add Bundle")
                }
            }
        }

        items(packages, key = { it.id }) { pkg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${pkg.coins} Coins = PKR ${pkg.pricePkr}", fontWeight = FontWeight.Bold, color = TextBerry)
                        Text("Play SKU: ${pkg.googleProductId} ${if (pkg.badgeTag.isNotBlank()) "• ${pkg.badgeTag}" else ""}", fontSize = 11.sp, color = TextMutedPlum)
                    }
                    IconButton(onClick = { onDeletePackage(pkg.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete package", tint = ErrorCrimson)
                    }
                }
            }
        }
    }
}

@Composable
private fun ApprovalsTab(
    topUps: List<TopUpRequest>,
    withdrawals: List<WithdrawalRequest>,
    onApproveTopUp: (TopUpRequest, Boolean) -> Unit,
    onUpdateWithdrawal: (WithdrawalRequest, String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Offline IBAN / SadaPay Top-Up Requests", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextBerry))
        }
        val pendingTopUps = topUps.filter { it.status == "PENDING" }
        if (pendingTopUps.isEmpty()) {
            item { Text("No pending offline recharge requests.", color = TextMutedPlum, fontSize = 13.sp) }
        } else {
            items(pendingTopUps, key = { it.id }) { req ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${req.userName} • +${req.coins} Coins (PKR ${req.pricePkr})", fontWeight = FontWeight.Bold, color = TextBerry)
                        Text("${req.paymentMethod} • Ref: ${req.referenceCode}", fontSize = 12.sp, color = TextMutedPlum)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onApproveTopUp(req, true) }, colors = ButtonDefaults.buttonColors(containerColor = OnlineGreen), modifier = Modifier.weight(1f)) {
                                Text("Approve & Credit")
                            }
                            OutlinedButton(onClick = { onApproveTopUp(req, false) }, modifier = Modifier.weight(1f)) {
                                Text("Reject", color = ErrorCrimson)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            Text("Agency Diamond Withdrawal Requests", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextBerry))
        }
        val pendingWds = withdrawals.filter { it.status == "PENDING" }
        if (pendingWds.isEmpty()) {
            item { Text("No pending diamond withdrawals.", color = TextMutedPlum, fontSize = 13.sp) }
        } else {
            items(pendingWds, key = { it.id }) { wd ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${wd.userName} • ${wd.diamonds} Diamonds (PKR ${wd.payoutPkr})", fontWeight = FontWeight.Bold, color = TextBerry)
                        Text("${wd.payoutMethod}: ${wd.accountInfo}", fontSize = 12.sp, color = TextMutedPlum)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onUpdateWithdrawal(wd, "PAID") }, colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple), modifier = Modifier.weight(1f)) {
                                Text("Mark Paid")
                            }
                            OutlinedButton(onClick = { onUpdateWithdrawal(wd, "REJECTED") }, modifier = Modifier.weight(1f)) {
                                Text("Reject", color = ErrorCrimson)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UsersAndLogsTab(
    users: List<UserProfile>,
    logs: List<VerificationLog>,
    onBanUser: (UserProfile, Boolean) -> Unit,
    onAdjustWallet: (UserProfile, Long, Long) -> Unit,
    onEditPrivileges: (UserProfile) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item { Text("Registered Users (${users.size})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextBerry)) }
        items(users, key = { it.userId }) { u ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, CardBorderPink, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VipAnimatedAvatar(u.displayName, u.avatarUrl, u.vipLevel, u.animatedAvatarFrame, u.online, 46.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${u.displayName} (${u.gender})", fontWeight = FontWeight.Bold, color = TextBerry)
                            Text("ID: ${u.userId} • 🪙 ${u.coins} • 💎 ${u.diamonds}", fontSize = 11.sp, color = TextMutedPlum)
                            VipOrRoleBadge(u.vipLevel, u.activeBadge)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onAdjustWallet(u, 1000L, 0L) }, modifier = Modifier.weight(1f)) {
                            Text("+1000 Coins", fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = { onEditPrivileges(u) }, modifier = Modifier.weight(1f)) {
                            Text("VIP/Badge", fontSize = 11.sp)
                        }
                        Button(
                            onClick = { onBanUser(u, !u.banned) },
                            colors = ButtonDefaults.buttonColors(containerColor = if (u.banned) OnlineGreen else ErrorCrimson),
                            modifier = Modifier.weight(0.9f)
                        ) {
                            Text(if (u.banned) "Unban" else "Ban", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Recent Voice Gender Verification Logs", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextBerry))
        }
        items(logs.take(15), key = { it.id }) { log ->
            Surface(
                color = if (log.passed) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${log.userName} • Selected ${log.selectedGender} / Detected ${log.detectedGender} (${log.estimatedPitchHz.toInt()} Hz)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(log.aiSummary, fontSize = 11.sp, color = TextMutedPlum)
                }
            }
        }
    }
}

@Composable
private fun MomentsModerationTab(
    moments: List<MomentPost>,
    onDeleteMoment: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (moments.isEmpty()) {
            item { Text("No Moment posts available.", color = TextMutedPlum) }
        } else {
            items(moments, key = { it.id }) { m ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.authorName, fontWeight = FontWeight.Bold, color = TextBerry)
                            Text(m.caption, fontSize = 13.sp, color = TextMutedPlum)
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

@Composable
private fun ResellersAndVoiceTab(
    resellers: List<Reseller>,
    voicePacks: List<VoicePack>,
    onOpenAddReseller: () -> Unit,
    onDeleteReseller: (String) -> Unit,
    onOpenAddVoice: () -> Unit,
    onPreviewVoicePack: (VoicePack) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Offline Recharge Resellers", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextBerry))
                Button(onClick = onOpenAddReseller, colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple), shape = RoundedCornerShape(50)) {
                    Text("+ Reseller")
                }
            }
        }
        items(resellers, key = { it.id }) { res ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${res.displayName} (${res.resellerUserId})", fontWeight = FontWeight.Bold, color = TextBerry)
                        Text(res.discountNote, fontSize = 12.sp, color = TextMutedPlum)
                    }
                    IconButton(onClick = { onDeleteReseller(res.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete reseller", tint = ErrorCrimson)
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Entry .MP3 Voice Packs", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextBerry))
                Button(onClick = onOpenAddVoice, colors = ButtonDefaults.buttonColors(containerColor = RosePrimary), shape = RoundedCornerShape(50)) {
                    Text("+ MP3 Pack")
                }
            }
        }
        items(voicePacks, key = { it.id }) { vp ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, CardBorderPink, RoundedCornerShape(18.dp))
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = RoyalPurple)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(vp.title, fontWeight = FontWeight.Bold, color = TextBerry)
                        Text("${vp.targetType}:${vp.targetKey} • ${vp.assetFileName.ifBlank { vp.cloudAudioUrl }}", fontSize = 11.sp, color = TextMutedPlum)
                    }
                    IconButton(onClick = { onPreviewVoicePack(vp) }) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Preview MP3", tint = RosePrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun EditUserPrivilegesDialog(
    user: UserProfile,
    onDismiss: () -> Unit,
    onSave: (vipLevel: Long, activeBadge: String, frame: String, unlockedBgs: List<String>, customVoiceUrl: String) -> Unit
) {
    var vipText by remember { mutableStateOf(user.vipLevel.toString()) }
    var badge by remember { mutableStateOf(user.activeBadge) }
    var frame by remember { mutableStateOf(user.animatedAvatarFrame) }
    var unlockedBgs by remember { mutableStateOf(user.unlockedRoomBackgrounds.toSet()) }
    var voiceUrl by remember { mutableStateOf(user.customVoicePackUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Perks & Badges: ${user.displayName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = vipText,
                    onValueChange = { vipText = it.filter { c -> c.isDigit() }.take(2) },
                    label = { Text("VIP Level (0–10)") },
                    singleLine = true
                )
                Text("Active Badge", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("") + LunaConstants.AVAILABLE_BADGES) { b ->
                        FilterChip(selected = badge == b, onClick = { badge = b }, label = { Text(b.ifBlank { "NONE" }, fontSize = 11.sp) })
                    }
                }
                Text("Animated Avatar Frame", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(LunaConstants.AVATAR_FRAMES) { f ->
                        FilterChip(selected = frame == f, onClick = { frame = f }, label = { Text(f.ifBlank { "NONE" }, fontSize = 11.sp) })
                    }
                }
                Text("Unlocked Animated Room Backgrounds", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(LunaConstants.ROOM_BACKGROUNDS.drop(1)) { bg ->
                        val checked = bg in unlockedBgs
                        FilterChip(
                            selected = checked,
                            onClick = { unlockedBgs = if (checked) unlockedBgs - bg else unlockedBgs + bg },
                            label = { Text(bg, fontSize = 10.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = voiceUrl,
                    onValueChange = { voiceUrl = it },
                    label = { Text("Custom User MP3 Voice URL (optional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = vipText.toLongOrNull()?.coerceIn(0L, 20L) ?: 0L
                    onSave(v, badge, frame, unlockedBgs.toList(), voiceUrl.trim())
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
            ) { Text("Apply Perks") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
