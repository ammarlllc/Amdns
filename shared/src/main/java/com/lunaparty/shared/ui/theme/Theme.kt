package com.lunaparty.shared.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LunaColorScheme = lightColorScheme(
    primary = RosePrimary,
    onPrimary = Color.White,
    primaryContainer = RoseSoftContainer,
    onPrimaryContainer = TextBerry,
    secondary = RoyalPurple,
    onSecondary = Color.White,
    secondaryContainer = RoyalPurpleSoft,
    onSecondaryContainer = TextBerry,
    tertiary = VipGold,
    onTertiary = TextBerry,
    background = WarmCreamMid,
    onBackground = TextBerry,
    surface = CardWhite,
    onSurface = TextBerry,
    surfaceVariant = PastelPinkTop,
    onSurfaceVariant = TextMutedPlum,
    outline = CardBorderPink,
    error = ErrorCrimson,
    onError = Color.White
)

private val LunaAdminColorScheme = lightColorScheme(
    primary = RoyalPurple,
    onPrimary = Color.White,
    primaryContainer = RoyalPurpleSoft,
    onPrimaryContainer = TextBerry,
    secondary = RosePrimary,
    onSecondary = Color.White,
    secondaryContainer = RoseSoftContainer,
    onSecondaryContainer = TextBerry,
    tertiary = VipGold,
    onTertiary = TextBerry,
    background = WarmCreamMid,
    onBackground = TextBerry,
    surface = CardWhite,
    onSurface = TextBerry,
    surfaceVariant = RoyalPurpleSoft,
    onSurfaceVariant = TextMutedPlum,
    outline = CardBorderPink,
    error = ErrorCrimson,
    onError = Color.White
)

val LunaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LunaPartyTheme(
    isAdminApp: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (isAdminApp) LunaAdminColorScheme else LunaColorScheme,
        typography = LunaTypography,
        shapes = LunaShapes,
        content = content
    )
}
