package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val JashPurpleLightColorScheme = lightColorScheme(
    primary = JashPurple,
    onPrimary = PureWhite,
    primaryContainer = SoftPurpleContainer,
    onPrimaryContainer = JashIndigoDark,
    secondary = JashIndigoDark,
    onSecondary = PureWhite,
    secondaryContainer = SoftLavenderSurface,
    onSecondaryContainer = JashIndigoDark,
    tertiary = JashRed,
    onTertiary = PureWhite,
    tertiaryContainer = SoftRedTint,
    onTertiaryContainer = Color(0xFF8C0D14),
    background = LavenderCanvas,
    onBackground = JashIndigoDark,
    surface = PureWhite,
    onSurface = JashIndigoDark,
    surfaceVariant = SearchBarSurface,
    onSurfaceVariant = JashMutedPurple,
    outline = SoftBorderLavender,
    outlineVariant = JashPurple.copy(alpha = 0.25f),
    error = JashRed,
    onError = PureWhite
)

private val JashPurpleDarkColorScheme = darkColorScheme(
    primary = JashPurpleBright,
    onPrimary = PureWhite,
    primaryContainer = DarkPurpleContainer,
    onPrimaryContainer = NightWhiteText,
    secondary = Color(0xFFCBB8FF),
    onSecondary = JashIndigoDark,
    secondaryContainer = NightElevatedSurface,
    onSecondaryContainer = NightWhiteText,
    tertiary = JashRedBright,
    onTertiary = PureWhite,
    tertiaryContainer = DarkRedContainer,
    onTertiaryContainer = Color(0xFFFFD6DC),
    background = DeepNightCanvas,
    onBackground = NightWhiteText,
    surface = NightCardSurface,
    onSurface = NightWhiteText,
    surfaceVariant = NightElevatedSurface,
    onSurfaceVariant = NightMutedText,
    outline = NightBorder,
    outlineVariant = JashPurpleBright.copy(alpha = 0.4f),
    error = JashRedBright,
    onError = PureWhite
)

private val JashShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JashLuxuryTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = if (darkTheme) JashPurpleDarkColorScheme else JashPurpleLightColorScheme,
            typography = Typography,
            shapes = JashShapes,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    JashLuxuryTheme(darkTheme = darkTheme, content = content)
}
