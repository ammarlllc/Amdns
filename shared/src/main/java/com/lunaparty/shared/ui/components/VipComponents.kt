package com.lunaparty.shared.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.lunaparty.shared.data.RoomMessage
import com.lunaparty.shared.ui.theme.CardBorderPink
import com.lunaparty.shared.ui.theme.CrystalCyan
import com.lunaparty.shared.ui.theme.OnlineGreen
import com.lunaparty.shared.ui.theme.PastelPinkTop
import com.lunaparty.shared.ui.theme.RosePrimary
import com.lunaparty.shared.ui.theme.RosePrimaryDark
import com.lunaparty.shared.ui.theme.RoyalPurple
import com.lunaparty.shared.ui.theme.SoftBlushBottom
import com.lunaparty.shared.ui.theme.TextBerry
import com.lunaparty.shared.ui.theme.TextMutedPlum
import com.lunaparty.shared.ui.theme.VipGold
import com.lunaparty.shared.ui.theme.VipGoldDark
import com.lunaparty.shared.ui.theme.VipGoldLight
import com.lunaparty.shared.ui.theme.WarmCreamMid
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PastelCreamBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PastelPinkTop, WarmCreamMid, SoftBlushBottom)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(RosePrimary.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.08f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.08f),
                    radius = size.width * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(RoyalPurple.copy(alpha = 0.09f), Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.72f),
                        radius = size.width * 0.7f
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.72f),
                    radius = size.width * 0.7f
                )
            }
    ) {
        content()
    }
}

@Composable
fun AnimatedGoldCrystalTabIcon(
    icon: ImageVector,
    selected: Boolean,
    contentDescription: String
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.2f else 1.0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 400f),
        label = "tabScale"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "crystalGlow")
    val shimmer by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "shimmerAngle"
    )

    Box(
        modifier = Modifier
            .size(36.dp)
            .scale(scale),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(VipGold, CrystalCyan, RosePrimary, VipGoldLight, VipGold)
                    ),
                    radius = radius,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
                val rad = Math.toRadians(shimmer.toDouble())
                val px = center.x + (radius * 0.86f) * cos(rad).toFloat()
                val py = center.y + (radius * 0.86f) * sin(rad).toFloat()
                drawCircle(color = VipGoldLight, radius = 2.8.dp.toPx(), center = Offset(px, py))
            }
            Box(
                modifier = Modifier
                    .size(27.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(VipGoldLight.copy(alpha = 0.55f), CrystalCyan.copy(alpha = 0.3f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = RosePrimaryDark,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = TextMutedPlum,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

fun tabIconForIndex(index: Int): ImageVector = when (index) {
    0 -> Icons.Filled.Home
    1 -> Icons.Filled.AutoAwesome
    2 -> Icons.Filled.GraphicEq
    3 -> Icons.Filled.ChatBubble
    else -> Icons.Filled.Person
}

@Composable
fun VipAnimatedAvatar(
    displayName: String,
    avatarUrl: String,
    vipLevel: Long,
    animatedFrame: String,
    online: Boolean,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val hasAnimatedBorder = vipLevel >= 5L || animatedFrame.isNotBlank()
    val infiniteTransition = rememberInfiniteTransition(label = "vipAvatarFrame")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing)),
        label = "frameRotate"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1400), repeatMode = RepeatMode.Reverse),
        label = "particlePulse"
    )

    val frameColors = when (animatedFrame.uppercase()) {
        "ROSE_CRYSTAL" -> listOf(RosePrimary, CrystalCyan, VipGoldLight, RosePrimary)
        "ROYAL_AURA" -> listOf(RoyalPurple, VipGold, Color(0xFFE040FB), RoyalPurple)
        "CYBER_NEON" -> listOf(CrystalCyan, Color(0xFF00FFA3), RoyalPurple, CrystalCyan)
        else -> listOf(VipGold, VipGoldLight, RosePrimary, VipGoldDark, VipGold)
    }

    Box(modifier = modifier.size(size + 8.dp), contentAlignment = Alignment.Center) {
        if (hasAnimatedBorder) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(angle)
            ) {
                val r = (this.size.minDimension / 2f) - 2.dp.toPx()
                drawCircle(
                    brush = Brush.sweepGradient(frameColors),
                    radius = r,
                    style = Stroke(width = 3.2.dp.toPx())
                )
                for (i in 0..3) {
                    val theta = Math.toRadians((i * 90).toDouble())
                    val px = center.x + r * cos(theta).toFloat()
                    val py = center.y + r * sin(theta).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) VipGoldLight else CrystalCyan,
                        radius = (3.dp.toPx()) * pulse,
                        center = Offset(px, py)
                    )
                }
            }
        }

        val initial = displayName.trim().firstOrNull()?.uppercase() ?: "L"
        val avatarClip = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(listOf(Color(0xFFFFC2D9), Color(0xFFE5D4FF)))
            )
            .then(
                if (!hasAnimatedBorder) Modifier.border(1.5.dp, CardBorderPink, CircleShape)
                else Modifier
            )

        Box(modifier = avatarClip, contentAlignment = Alignment.Center) {
            if (avatarUrl.isNotBlank()) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = "$displayName avatar",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = TextBerry,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        if (online) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp)
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(OnlineGreen)
            )
        }
    }
}

@Composable
fun GenderAgePill(gender: String, age: Long) {
    val isFemale = gender.equals("FEMALE", ignoreCase = true)
    val bgColor = if (isFemale) Color(0xFFFFD8E9) else Color(0xFFD9EEFF)
    val textColor = if (isFemale) Color(0xFFD61F69) else Color(0xFF1D4ED8)
    val symbol = if (isFemale) "♀" else "♂"
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = "$symbol $age",
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun VipOrRoleBadge(vipLevel: Long, activeBadge: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (vipLevel > 0L) {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(50),
                modifier = Modifier.background(
                    Brush.horizontalGradient(
                        if (vipLevel >= 5L) listOf(VipGold, Color(0xFFFF9E00), RoyalPurple)
                        else listOf(VipGoldLight, VipGold)
                    ),
                    shape = RoundedCornerShape(50)
                )
            ) {
                Text(
                    text = if (vipLevel >= 8L) "SVIP $vipLevel" else "VIP $vipLevel",
                    color = if (vipLevel >= 5L) Color.White else TextBerry,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        if (activeBadge.isNotBlank()) {
            val badgeBg = when (activeBadge.uppercase()) {
                "OFFICIAL" -> Brush.horizontalGradient(listOf(Color(0xFF2563EB), CrystalCyan))
                "CREATOR" -> Brush.horizontalGradient(listOf(RosePrimary, Color(0xFFFF8A65)))
                "PARTNER" -> Brush.horizontalGradient(listOf(RoyalPurple, Color(0xFFEC4899)))
                "RESELLER" -> Brush.horizontalGradient(listOf(Color(0xFF059669), Color(0xFF10B981)))
                "PRO" -> Brush.horizontalGradient(listOf(Color(0xFF334155), Color(0xFF64748B)))
                "ARISTOCRACY" -> Brush.horizontalGradient(listOf(VipGoldDark, VipGold, RoyalPurple))
                else -> Brush.horizontalGradient(listOf(VipGold, RosePrimary))
            }
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(50),
                modifier = Modifier.background(badgeBg, shape = RoundedCornerShape(50))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = activeBadge,
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = activeBadge.lowercase().replaceFirstChar { it.uppercase() },
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun RoomJoinAnnouncementRow(msg: RoomMessage) {
    val isVip5Plus = msg.senderVipLevel >= 5L
    if (!isVip5Plus) {
        Text(
            text = msg.text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color(0xFFFFE4F0),
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier.padding(vertical = 3.dp, horizontal = 6.dp)
        )
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "vipEntryShimmer")
        val shift by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1400), repeatMode = RepeatMode.Reverse),
            label = "glowShift"
        )
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(350)) + slideInHorizontally(initialOffsetX = { -it / 2 })
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                VipGold.copy(alpha = 0.85f + 0.15f * shift),
                                RosePrimary.copy(alpha = 0.9f),
                                RoyalPurple.copy(alpha = 0.9f)
                            )
                        )
                    )
                    .border(1.dp, VipGoldLight, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✨", fontSize = 16.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "VIP ${msg.senderVipLevel} ${msg.text}",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (msg.senderVoicePack.isNotBlank()) {
                        Text(text = "🔊", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedRoomBackgroundLayer(theme: String, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "roomBg")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing)),
        label = "bgPhase"
    )

    val colors = when (theme.uppercase()) {
        "ROSE_GALAXY" -> listOf(Color(0xFF3A123E), Color(0xFF6E1E5B), Color(0xFF281036))
        "GOLDEN_PALACE" -> listOf(Color(0xFF3D2605), Color(0xFF7A4B08), Color(0xFF2B1805))
        "AURORA_DREAM" -> listOf(Color(0xFF132E47), Color(0xFF3A246B), Color(0xFF1B193D))
        "NEON_CLUB" -> listOf(Color(0xFF1B0938), Color(0xFF4A0E5C), Color(0xFF0E2B4E))
        else -> listOf(Color(0xFF4A2545), Color(0xFF6D365C), Color(0xFF3A1E3D))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors))
    ) {
        if (theme != "DEFAULT") {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (i in 0..14) {
                    val x = size.width * (((i * 73) % 100) / 100f) + 22f * cos(phase + i)
                    val y = size.height * (((i * 41) % 100) / 100f) + 18f * sin(phase + i * 0.7f)
                    val r = (4f + (i % 4) * 3f)
                    drawCircle(
                        color = when (theme.uppercase()) {
                            "GOLDEN_PALACE" -> VipGoldLight.copy(alpha = 0.25f)
                            "AURORA_DREAM" -> CrystalCyan.copy(alpha = 0.22f)
                            "NEON_CLUB" -> RosePrimary.copy(alpha = 0.28f)
                            else -> Color(0xFFFFB6D5).copy(alpha = 0.24f)
                        },
                        radius = r.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}
