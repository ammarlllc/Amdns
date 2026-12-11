package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunaparty.shared.data.Conversation
import com.lunaparty.shared.data.LunaConstants
import com.lunaparty.shared.data.PaymentSettings
import com.lunaparty.shared.data.PrivateMessage
import com.lunaparty.shared.data.UserProfile
import com.lunaparty.shared.ui.components.PastelCreamBackground
import com.lunaparty.shared.ui.components.VipAnimatedAvatar
import com.lunaparty.shared.ui.theme.CardBorderPink
import com.lunaparty.shared.ui.theme.CardWhite
import com.lunaparty.shared.ui.theme.ErrorCrimson
import com.lunaparty.shared.ui.theme.RosePrimary
import com.lunaparty.shared.ui.theme.RoyalPurple
import com.lunaparty.shared.ui.theme.TextBerry
import com.lunaparty.shared.ui.theme.TextMutedPlum
import com.lunaparty.shared.ui.theme.VipGold
import com.lunaparty.shared.ui.theme.VipGoldLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MessagesScreen(
    currentUser: UserProfile,
    allUsers: List<UserProfile>,
    conversations: List<Conversation>,
    onOpenConversation: (Conversation, UserProfile?) -> Unit,
    onToggleFavorite: (Conversation) -> Unit
) {
    val tabs = listOf("All", "Online", "Most Chatted", "Unread", "Favorites")
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val usersById = remember(allUsers) { allUsers.associateBy { it.userId } }

    val filteredConvos = remember(conversations, selectedTab, searchQuery, usersById, currentUser.userId) {
        conversations
            .filter { convo ->
                val partnerId = convo.participantUids.firstOrNull { it != currentUser.userId } ?: ""
                val partner = usersById[partnerId]
                val partnerName = convo.participantNames[partnerId] ?: partner?.displayName ?: "User"
                val unread = convo.unreadCounts[currentUser.userId] ?: 0L
                val isFav = currentUser.userId in convo.favoriteBy

                val tabMatch = when (selectedTab) {
                    1 -> partner?.online == true
                    3 -> unread > 0L
                    4 -> isFav
                    else -> true
                }
                val queryMatch = searchQuery.isBlank() || partnerName.contains(searchQuery, ignoreCase = true) ||
                    convo.lastMessage.contains(searchQuery, ignoreCase = true)
                tabMatch && queryMatch
            }
            .let { list ->
                if (selectedTab == 2) list.sortedByDescending { it.messageCount }
                else list.sortedByDescending { it.updatedAtMs }
            }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = RosePrimary,
                edgePadding = 8.dp,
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
            IconButton(onClick = { showSearch = !showSearch }) {
                Icon(Icons.Filled.Search, contentDescription = "Search chats", tint = TextBerry)
            }
            IconButton(onClick = { selectedTab = 0; searchQuery = "" }) {
                Icon(Icons.Filled.Menu, contentDescription = "Reset chat filters", tint = TextBerry)
            }
        }

        AnimatedVisibility(visible = showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search messages...") },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        if (filteredConvos.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.border(1.dp, CardBorderPink, RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No Conversations Yet", style = MaterialTheme.typography.titleLarge.copy(color = TextBerry))
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Your inbox starts clean. Tap 'Hi' on a user in Discovery or message a Reseller in Offline Recharge.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum)
                        )
                    }
                }
            }
        } else {
            val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredConvos, key = { it.id }) { convo ->
                    val partnerId = convo.participantUids.firstOrNull { it != currentUser.userId } ?: ""
                    val partner = usersById[partnerId]
                    val partnerName = convo.participantNames[partnerId] ?: partner?.displayName ?: "Member"
                    val partnerAvatar = convo.participantAvatars[partnerId] ?: partner?.avatarUrl ?: ""
                    val unread = convo.unreadCounts[currentUser.userId] ?: 0L
                    val isFav = currentUser.userId in convo.favoriteBy
                    val timeLabel = timeFmt.format(Date(convo.updatedAtMs))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CardBorderPink, RoundedCornerShape(20.dp))
                            .clickable { onOpenConversation(convo, partner) }
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            VipAnimatedAvatar(
                                displayName = partnerName,
                                avatarUrl = partnerAvatar,
                                vipLevel = partner?.vipLevel ?: 0L,
                                animatedFrame = partner?.animatedAvatarFrame ?: "",
                                online = partner?.online ?: true,
                                size = 50.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = partnerName,
                                        style = MaterialTheme.typography.titleMedium.copy(color = TextBerry, fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(timeLabel, style = MaterialTheme.typography.labelSmall.copy(color = TextMutedPlum))
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = convo.lastMessage,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                IconButton(onClick = { onToggleFavorite(convo) }, modifier = Modifier.size(28.dp)) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Star else Icons.Filled.StarOutline,
                                        contentDescription = "Favorite chat",
                                        tint = if (isFav) VipGold else TextMutedPlum,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (unread > 0L) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(ErrorCrimson)
                                            .padding(horizontal = 7.dp, vertical = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(unread.toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrivateChatDetailScreen(
    currentUser: UserProfile,
    partner: UserProfile,
    paymentSettings: PaymentSettings,
    messages: List<PrivateMessage>,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onOpenRecharge: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler { onBack() }
    val clipboard = LocalClipboardManager.current
    var draftText by remember { mutableStateOf("") }

    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Surface(color = CardWhite, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextBerry)
                    }
                    VipAnimatedAvatar(
                        displayName = partner.displayName,
                        avatarUrl = partner.avatarUrl,
                        vipLevel = partner.vipLevel,
                        animatedFrame = partner.animatedAvatarFrame,
                        online = partner.online,
                        size = 40.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(partner.displayName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextBerry))
                        Text(if (partner.online) "Online now" else "Offline", style = MaterialTheme.typography.labelSmall.copy(color = TextMutedPlum))
                    }
                    Surface(
                        color = VipGoldLight,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clickable(onClick = onOpenRecharge)
                    ) {
                        Text(
                            text = "🪙 ${currentUser.coins}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = TextBerry,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Surface(color = Color(0xFFFFE5F0), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Each message deducts ${LunaConstants.PRIVATE_MESSAGE_COIN_COST} Coins • URLs & @handles are blocked",
                    color = RosePrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Send your first message to ${partner.displayName} (${LunaConstants.PRIVATE_MESSAGE_COIN_COST} Coins).",
                                color = TextMutedPlum,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    items(messages, key = { it.id }) { msg ->
                        if (msg.type == "PAYMENT_INFO") {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardWhite),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, VipGold, RoundedCornerShape(20.dp))
                                    .testTag("reseller_payment_info_chat_card")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = RoyalPurple)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Reseller Payment Account",
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RoyalPurple
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(msg.text, fontSize = 13.sp, color = TextBerry)
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(paymentSettings.ibanNumber))
                                                onNotify("IBAN copied: ${paymentSettings.ibanNumber}")
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Copy IBAN", fontSize = 11.sp)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(paymentSettings.sadaPayNumber))
                                                onNotify("SadaPay copied: ${paymentSettings.sadaPayNumber}")
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Copy SadaPay", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        } else {
                            val isMine = msg.senderId == currentUser.userId
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    color = if (isMine) RosePrimary else CardWhite,
                                    shape = RoundedCornerShape(
                                        topStart = 18.dp,
                                        topEnd = 18.dp,
                                        bottomStart = if (isMine) 18.dp else 4.dp,
                                        bottomEnd = if (isMine) 4.dp else 18.dp
                                    ),
                                    shadowElevation = 1.dp,
                                    modifier = Modifier.border(
                                        width = if (isMine) 0.dp else 1.dp,
                                        color = CardBorderPink,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                ) {
                                    Text(
                                        text = msg.text,
                                        color = if (isMine) Color.White else TextBerry,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(color = CardWhite, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        placeholder = { Text("Message (${LunaConstants.PRIVATE_MESSAGE_COIN_COST} Coins)...") },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f).testTag("private_message_input")
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (draftText.isNotBlank()) {
                                onSendMessage(draftText)
                                draftText = ""
                            }
                        },
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(RosePrimary).testTag("private_message_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send private message", tint = Color.White)
                    }
                }
            }
        }
    }
}
