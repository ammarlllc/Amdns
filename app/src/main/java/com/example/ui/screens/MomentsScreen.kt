package com.example.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.lunaparty.shared.data.MomentComment
import com.lunaparty.shared.data.MomentPost
import com.lunaparty.shared.data.UserProfile
import com.lunaparty.shared.ui.components.GenderAgePill
import com.lunaparty.shared.ui.components.VipAnimatedAvatar
import com.lunaparty.shared.ui.components.VipOrRoleBadge
import com.lunaparty.shared.ui.theme.CardBorderPink
import com.lunaparty.shared.ui.theme.CardWhite
import com.lunaparty.shared.ui.theme.RosePrimary
import com.lunaparty.shared.ui.theme.RoyalPurple
import com.lunaparty.shared.ui.theme.TextBerry
import com.lunaparty.shared.ui.theme.TextMutedPlum
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MomentsScreen(
    currentUser: UserProfile,
    moments: List<MomentPost>,
    activeComments: List<MomentComment>,
    onPersistMedia: (Uri, String) -> Pair<String, String>,
    onPublishMoment: (caption: String, mediaUrl: String, mediaType: String, durationSec: Long) -> Unit,
    onLikeMoment: (MomentPost) -> Unit,
    onOpenComments: (String?) -> Unit,
    onAddComment: (MomentPost, text: String) -> Unit,
    onChatAuthor: (String) -> Unit
) {
    val tabs = listOf("Recommend", "New users")
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var activeCommentMoment by remember { mutableStateOf<MomentPost?>(null) }

    var draftCaption by remember { mutableStateOf("") }
    var draftMediaUri by remember { mutableStateOf("") }
    var draftMediaType by remember { mutableStateOf("TEXT") }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val (persisted, type) = onPersistMedia(uri, "moment")
            draftMediaUri = persisted
            draftMediaType = type
        }
    }

    val displayedMoments = remember(moments, selectedTab) {
        if (selectedTab == 1) moments.sortedByDescending { it.createdAtMs }
        else moments.sortedByDescending { it.likesCount + it.commentsCount }
    }

    Column(modifier = Modifier.fillMaxSize()) {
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
                                fontSize = 15.sp,
                                color = if (selectedTab == idx) TextBerry else TextMutedPlum
                            )
                        }
                    )
                }
            }
            IconButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(RosePrimary)
                    .testTag("moments_camera_upload_button")
            ) {
                Icon(Icons.Filled.CameraAlt, contentDescription = "Post Moment", tint = Color.White)
            }
        }

        if (displayedMoments.isEmpty()) {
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
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No Moments Yet", style = MaterialTheme.typography.titleLarge.copy(color = TextBerry))
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Tap the camera button to share your first Moment photo, short video, or update.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum)
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(displayedMoments, key = { it.id }) { post ->
                    MomentCard(
                        post = post,
                        onLike = { onLikeMoment(post) },
                        onComment = {
                            activeCommentMoment = post
                            onOpenComments(post.id)
                        },
                        onShareChat = { onChatAuthor(post.authorId) }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Share a Moment") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draftCaption,
                        onValueChange = { draftCaption = it },
                        label = { Text("What's on your mind?") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                        ) { Text("Pick Photo") }
                        Button(
                            onClick = { mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                        ) { Text("Pick Video") }
                    }
                    if (draftMediaUri.isNotBlank()) {
                        if (draftMediaType == "PHOTO") {
                            AsyncImage(
                                model = draftMediaUri,
                                contentDescription = "Selected photo preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        } else {
                            Surface(color = Color(0xFFF3EBFF), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "🎬 Video ready to post!",
                                    color = RoyalPurple,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                val canPost = draftCaption.isNotBlank() || draftMediaUri.isNotBlank()
                Button(
                    enabled = canPost,
                    onClick = {
                        if (canPost) {
                            onPublishMoment(draftCaption.trim(), draftMediaUri, draftMediaType, if (draftMediaType == "VIDEO") 15L else 0L)
                            draftCaption = ""
                            draftMediaUri = ""
                            draftMediaType = "TEXT"
                            showCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Post") }
            },
            dismissButton = {
                TextButton(onClick = {
                    draftCaption = ""
                    draftMediaUri = ""
                    draftMediaType = "TEXT"
                    showCreateDialog = false
                }) { Text("Cancel") }
            }
        )
    }

    activeCommentMoment?.let { moment ->
        var commentInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = {
                activeCommentMoment = null
                onOpenComments(null)
            },
            title = { Text("Comments (${moment.commentsCount})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (activeComments.isEmpty()) {
                        Text("No comments yet. Say something nice!", color = TextMutedPlum)
                    } else {
                        activeComments.takeLast(6).forEach { c ->
                            Text("${c.authorName}: ${c.text}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    OutlinedTextField(
                        value = commentInput,
                        onValueChange = { commentInput = it },
                        label = { Text("Add a comment (no links)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (commentInput.isNotBlank()) {
                            onAddComment(moment, commentInput)
                            commentInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Send") }
            },
            dismissButton = {
                TextButton(onClick = {
                    activeCommentMoment = null
                    onOpenComments(null)
                }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun MomentCard(
    post: MomentPost,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onShareChat: () -> Unit
) {
    var playingVideo by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("MMM d • HH:mm", Locale.getDefault()) }
    val timeText = dateFmt.format(Date(post.createdAtMs))

    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorderPink, RoundedCornerShape(24.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VipAnimatedAvatar(
                    displayName = post.authorName,
                    avatarUrl = post.authorAvatar,
                    vipLevel = post.authorVipLevel,
                    animatedFrame = post.authorFrame,
                    online = true,
                    size = 46.dp
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(post.authorName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextBerry))
                        GenderAgePill(gender = post.authorGender, age = 21L)
                    }
                    VipOrRoleBadge(vipLevel = post.authorVipLevel, activeBadge = post.authorBadge)
                }
                IconButton(onClick = onShareChat) {
                    Icon(Icons.Filled.MoreHoriz, contentDescription = "More options", tint = TextMutedPlum)
                }
            }

            if (post.caption.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(post.caption, style = MaterialTheme.typography.bodyLarge.copy(color = TextBerry))
            }

            if (post.mediaType == "VIDEO" && post.mediaUrl.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF2D162C), Color(0xFF4B2142))))
                        .clickable { playingVideo = !playingVideo },
                    contentAlignment = Alignment.Center
                ) {
                    if (playingVideo) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(Uri.parse(post.mediaUrl))
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = true
                                        start()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(RosePrimary.copy(alpha = 0.9f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play video", tint = Color.White, modifier = Modifier.size(34.dp))
                        }
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "0:${post.durationSec.toString().padStart(2, '0')}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            } else if (post.mediaType == "PHOTO" && post.mediaUrl.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                AsyncImage(
                    model = post.mediaUrl,
                    contentDescription = "Moment photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
            }

            Spacer(Modifier.height(10.dp))
            Text("$timeText • ${"%.1f".format(post.distanceKm)} km away", style = MaterialTheme.typography.labelSmall.copy(color = TextMutedPlum))
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onLike).padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.Favorite, contentDescription = "Like", tint = RosePrimary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${post.likesCount}", fontWeight = FontWeight.SemiBold, color = TextBerry)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onComment).padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.ChatBubbleOutline, contentDescription = "Comments", tint = TextMutedPlum, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${post.commentsCount}", fontWeight = FontWeight.SemiBold, color = TextBerry)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onShareChat).padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = "Share or chat", tint = RoyalPurple, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Chat", fontWeight = FontWeight.SemiBold, color = RoyalPurple)
                }
            }
        }
    }
}
