package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.onGoogleSignInClicked
import com.example.ui.components.PastelCreamBackground
import com.example.ui.theme.CardBorderPink
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextBerry
import com.example.ui.theme.TextMutedPlum
import com.example.ui.theme.VipGold

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(12.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 520.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_welcome_hero),
                        contentDescription = "LunaParty voice party illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.height(24.dp))

                Surface(
                    color = Color(0xFFFFE0EC),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "LIVE VOICE PARTIES • MOMENTS • VIP CLUB",
                        color = RosePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "LunaParty",
                    style = MaterialTheme.typography.displaySmall.copy(color = TextBerry),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Meet real voices, join themed party rooms, share Moments, and unlock glowing VIP perks.",
                    style = MaterialTheme.typography.bodyLarge.copy(color = TextMutedPlum),
                    textAlign = TextAlign.Center
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(vertical = 20.dp)
                    .border(1.dp, CardBorderPink, RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Voice verified community",
                            tint = RoyalPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Real-Voice Verified Community",
                            style = MaterialTheme.typography.labelLarge.copy(color = RoyalPurple)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                    errorMessage = "Sign-in was cancelled. Tap Continue with Google to try again."
                                }
                            )
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = "Continue with Google",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = ErrorCrimson,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingVoiceVerificationScreen(
    defaultDisplayName: String,
    isAdmin: Boolean,
    isVerifying: Boolean,
    voiceAmplitude: Float,
    verificationError: String?,
    onVerifyAndCreate: (displayName: String, gender: String, age: Long, bio: String) -> Unit,
    onContinueAsAdmin: (displayName: String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var displayName by remember { mutableStateOf(defaultDisplayName.ifBlank { "" }) }
    var ageText by remember { mutableStateOf("20") }
    var bio by remember { mutableStateOf("Love music, voice parties & making new friends") }
    var selectedGender by remember { mutableStateOf("FEMALE") }
    var permissionDeniedMsg by remember { mutableStateOf<String?>(null) }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedMsg = null
            val age = ageText.toLongOrNull()?.coerceIn(18L, 99L) ?: 20L
            onVerifyAndCreate(displayName, selectedGender, age, bio)
        } else {
            permissionDeniedMsg = "Microphone permission is required for live voice gender verification."
        }
    }

    val pulseScale by animateFloatAsState(
        targetValue = 1f + voiceAmplitude * 0.45f,
        animationSpec = tween(120),
        label = "micPulse"
    )

    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 560.dp)) {
                Text(
                    text = "Complete Your Profile",
                    style = MaterialTheme.typography.headlineMedium.copy(color = TextBerry)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Select your gender and complete the 3-second AI voice check to prevent fake accounts.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum)
                )

                if (isAdmin) {
                    Spacer(Modifier.height(14.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EBFF)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, RoyalPurple.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = RoyalPurple)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Admin Account Recognized",
                                    style = MaterialTheme.typography.titleMedium.copy(color = RoyalPurple)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Admins can enter directly without user gender-lock restrictions.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum)
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { onContinueAsAdmin(displayName) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_bypass_onboarding_button")
                            ) {
                                Text("Enter as Admin (No Gender Lock)")
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CardBorderPink, RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Display Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input")
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(2) },
                                label = { Text("Age (18+)") },
                                singleLine = true,
                                modifier = Modifier.weight(0.35f)
                            )
                            OutlinedTextField(
                                value = bio,
                                onValueChange = { bio = it },
                                label = { Text("Short Bio") },
                                singleLine = true,
                                modifier = Modifier.weight(0.65f)
                            )
                        }

                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = "Mandatory Gender Selection",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextBerry)
                        )
                        Spacer(Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            GenderChoiceCard(
                                label = "Female",
                                icon = Icons.Filled.Female,
                                selected = selectedGender == "FEMALE",
                                accent = RosePrimary,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("gender_female_card"),
                                onClick = { selectedGender = "FEMALE" }
                            )
                            GenderChoiceCard(
                                label = "Male",
                                icon = Icons.Filled.Male,
                                selected = selectedGender == "MALE",
                                accent = Color(0xFF2563EB),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("gender_male_card"),
                                onClick = { selectedGender = "MALE" }
                            )
                        }

                        Spacer(Modifier.height(20.dp))

                        Surface(
                            color = Color(0xFFFFF5F8),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CardBorderPink, RoundedCornerShape(20.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = RosePrimary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Automated Voice Gender Check",
                                        style = MaterialTheme.typography.labelLarge.copy(color = TextBerry)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Tap the mic below and say aloud:\n\"Hello LunaParty, verifying my real voice\"",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(14.dp))

                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .scale(pulseScale)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(RosePrimary, RoyalPurple)
                                            )
                                        )
                                        .clickable(enabled = !isVerifying) {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                val age = ageText.toLongOrNull()?.coerceIn(18L, 99L) ?: 20L
                                                onVerifyAndCreate(displayName, selectedGender, age, bio)
                                            } else {
                                                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                        .testTag("voice_verify_record_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isVerifying) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            modifier = Modifier.size(30.dp),
                                            strokeWidth = 3.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Mic,
                                            contentDescription = "Record voice for gender verification",
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = if (isVerifying) "Listening & analyzing vocal pitch..." else "Tap Mic to Record & Verify (3s)",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (isVerifying) RoyalPurple else RosePrimary
                                    )
                                )
                            }
                        }

                        val displayErr = permissionDeniedMsg ?: verificationError
                        AnimatedVisibility(visible = !displayErr.isNullOrBlank()) {
                            Surface(
                                color = Color(0xFFFEE2E2),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = ErrorCrimson, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = displayErr.orEmpty(),
                                        color = ErrorCrimson,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Switch Google Account")
                }
            }
        }
    }
}

@Composable
private fun GenderChoiceCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) accent.copy(alpha = 0.12f) else Color(0xFFFAFAFA),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .height(64.dp)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else CardBorderPink,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = accent)
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = if (selected) accent else TextBerry,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
fun BannedAccountScreen(onSignOut: () -> Unit) {
    PastelCreamBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Account banned",
                tint = ErrorCrimson,
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Account Suspended",
                style = MaterialTheme.typography.headlineMedium.copy(color = TextBerry)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Your account has been banned by an administrator due to policy or verification violations.",
                style = MaterialTheme.typography.bodyLarge.copy(color = TextMutedPlum),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                shape = RoundedCornerShape(50)
            ) {
                Text("Sign Out")
            }
        }
    }
}
