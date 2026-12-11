package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.lunaparty.shared.R as SharedR
import com.lunaparty.shared.core.VoiceVerificationResult
import com.lunaparty.shared.ui.components.PastelCreamBackground
import com.lunaparty.shared.ui.theme.CardBorderPink
import com.lunaparty.shared.ui.theme.CardWhite
import com.lunaparty.shared.ui.theme.ErrorCrimson
import com.lunaparty.shared.ui.theme.OnlineGreen
import com.lunaparty.shared.ui.theme.RosePrimary
import com.lunaparty.shared.ui.theme.RoyalPurple
import com.lunaparty.shared.ui.theme.TextBerry
import com.lunaparty.shared.ui.theme.TextMutedPlum

@Composable
fun AuthScreen(
    isLoading: Boolean,
    isGoogleConfigured: Boolean,
    onGoogleSignIn: () -> Unit,
    onEmailSignIn: (email: String, password: String, displayName: String, isSignUp: Boolean) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(true) }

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
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 520.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Image(
                        painter = painterResource(id = SharedR.drawable.img_welcome_hero),
                        contentDescription = "LunaParty voice party illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.height(18.dp))

                Surface(color = Color(0xFFFFE0EC), shape = RoundedCornerShape(50)) {
                    Text(
                        text = "LIVE VOICE PARTIES • MOMENTS • VIP CLUB",
                        color = RosePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "LunaParty",
                    style = MaterialTheme.typography.displaySmall.copy(color = TextBerry),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Meet real voices, join themed party rooms, share Moments, and unlock glowing VIP perks.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum),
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
                    .padding(vertical = 16.dp)
                    .border(1.dp, CardBorderPink, RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Real-Voice Verified Community",
                            style = MaterialTheme.typography.labelLarge.copy(color = RoyalPurple)
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Button(
                        onClick = onGoogleSignIn,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        } else {
                            Text(
                                text = if (isGoogleConfigured) "Continue with Google" else "Continue with Google (Config Needed)",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = CardBorderPink)
                        Text("  OR EMAIL ACCOUNT  ", fontSize = 11.sp, color = TextMutedPlum, fontWeight = FontWeight.SemiBold)
                        HorizontalDivider(modifier = Modifier.weight(1f), color = CardBorderPink)
                    }
                    Spacer(Modifier.height(12.dp))

                    if (isSignUp) {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Nickname") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onEmailSignIn(email, password, displayName, isSignUp) },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("email_sign_in_button")
                    ) {
                        Text(if (isSignUp) "Create Account & Verify Voice" else "Sign In", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { isSignUp = !isSignUp }) {
                        Text(
                            text = if (isSignUp) "Already registered? Sign In" else "New user? Create Account",
                            color = RosePrimary,
                            fontSize = 12.sp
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
    isRecordingVoice: Boolean,
    verificationResult: VoiceVerificationResult?,
    onRunVoiceVerification: (selectedGender: String) -> Unit,
    onFinalizeAccount: (displayName: String, gender: String, age: Long, bio: String) -> Unit,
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
            onRunVoiceVerification(selectedGender)
        } else {
            permissionDeniedMsg = "Microphone permission is required for live voice gender verification."
        }
    }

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
                Text("Complete Your Profile", style = MaterialTheme.typography.headlineMedium.copy(color = TextBerry))
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Select your gender (Male or Female) and complete the 3-second real-voice pitch verification.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum)
                )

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

                        Spacer(Modifier.height(16.dp))
                        Text("Mandatory Gender Selection", style = MaterialTheme.typography.titleMedium.copy(color = TextBerry))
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

                        Spacer(Modifier.height(18.dp))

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
                                    Text("Automated Voice Gender Check", style = MaterialTheme.typography.labelLarge.copy(color = TextBerry))
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Tap the mic and say aloud for 3 seconds:\n\"Hello LunaParty, verifying my real voice\"",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedPlum),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(14.dp))

                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(CircleShape)
                                        .background(Brush.radialGradient(listOf(RosePrimary, RoyalPurple)))
                                        .clickable(enabled = !isRecordingVoice) {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                onRunVoiceVerification(selectedGender)
                                            } else {
                                                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                        .testTag("voice_verify_record_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isRecordingVoice) {
                                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(30.dp), strokeWidth = 3.dp)
                                    } else {
                                        Icon(Icons.Filled.Mic, contentDescription = "Record voice", tint = Color.White, modifier = Modifier.size(32.dp))
                                    }
                                }

                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = if (isRecordingVoice) "Recording & analyzing vocal pitch..." else "Tap Mic to Record (3s)",
                                    style = MaterialTheme.typography.labelLarge.copy(color = if (isRecordingVoice) RoyalPurple else RosePrimary)
                                )
                            }
                        }

                        if (!permissionDeniedMsg.isNullOrBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(permissionDeniedMsg.orEmpty(), color = ErrorCrimson, style = MaterialTheme.typography.bodyMedium)
                        }

                        verificationResult?.let { res ->
                            Spacer(Modifier.height(12.dp))
                            Surface(
                                color = if (res.passed) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (res.passed) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = if (res.passed) OnlineGreen else ErrorCrimson,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = res.aiSummary,
                                        color = if (res.passed) OnlineGreen else ErrorCrimson,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                val age = ageText.toLongOrNull()?.coerceIn(18L, 80L) ?: 20L
                                onFinalizeAccount(displayName, selectedGender, age, bio)
                            },
                            enabled = verificationResult?.passed == true &&
                                verificationResult.selectedGender.equals(selectedGender, ignoreCase = true),
                            colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("finish_onboarding_button")
                        ) {
                            Text("Enter LunaParty", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Switch Account")
                }
            }
        }
    }
}

@Composable
private fun GenderChoiceCard(
    label: String,
    icon: ImageVector,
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
            Icon(Icons.Filled.Lock, contentDescription = "Account banned", tint = ErrorCrimson, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text("Account Suspended", style = MaterialTheme.typography.headlineMedium.copy(color = TextBerry))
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
