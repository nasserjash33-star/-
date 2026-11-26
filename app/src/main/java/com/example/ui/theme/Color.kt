package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// JASH.COM Reference Visual Identity: Royal Purple, Indigo, Bright Gold, Red Accents & Lavender-White Canvas
val LavenderCanvas = Color(0xFFF6F4FC)
val SoftLavenderSurface = Color(0xFFEEEBFA)
val PureWhite = Color(0xFFFFFFFF)
val SoftBorderLavender = Color(0xFFE3DEF4)
val SearchBarSurface = Color(0xFFECEAF6)

// Primary Royal Purple & Indigo Palette
val JashPurple = Color(0xFF5112B8)
val JashPurpleBright = Color(0xFF6B21E8)
val JashPurpleDeep = Color(0xFF3E0A94)
val JashIndigoDark = Color(0xFF23105B)
val JashMutedPurple = Color(0xFF6E658C)
val SoftPurpleContainer = Color(0xFFEDE7FC)

// Gold, Red & Green Accents from Reference Mockup
val JashGold = Color(0xFFFFD21F)
val JashStarAmber = Color(0xFFFFA914)
val JashRed = Color(0xFFE51923)
val JashRedBright = Color(0xFFFF2A2A)
val SoftRedTint = Color(0xFFFDECEF)
val JashStockGreen = Color(0xFF229A45)
val SoftGreenTint = Color(0xFFD8F3E5)

// Pastel Category & Trust Strip Tints from Reference Mockup
val PastelCream = Color(0xFFFFF1DF)
val PastelCyan = Color(0xFFE3F4FB)
val PastelSlate = Color(0xFFEEF1F7)
val PastelSky = Color(0xFFEAF2FD)
val PastelLavender = Color(0xFFE3DDFC)
val PastelPeach = Color(0xFFFCE5D8)
val PastelPink = Color(0xFFFADEEB)

// Dark Mode Palette (Deep Indigo-Night with Royal Purple & Gold)
val DeepNightCanvas = Color(0xFF0E0A1C)
val NightCardSurface = Color(0xFF17122B)
val NightElevatedSurface = Color(0xFF211A3D)
val NightBorder = Color(0xFF332959)
val NightWhiteText = Color(0xFFF5F3FF)
val NightMutedText = Color(0xFFB3AACF)
val DarkPurpleContainer = Color(0xFF2F1A66)
val DarkRedContainer = Color(0xFF421520)

val BrandHeaderGradient = Brush.horizontalGradient(
    colors = listOf(
        JashPurpleDeep,
        JashPurple,
        JashPurpleBright
    )
)

val HeroPurpleGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF450DA6),
        Color(0xFF5D19D1),
        Color(0xFF7226F2)
    )
)

val ProfileHeaderGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF6B21E8),
        JashPurple,
        JashPurpleDeep
    )
)

val PurpleCardBorderBrush = Brush.linearGradient(
    colors = listOf(
        JashPurple.copy(alpha = 0.55f),
        JashPurpleBright.copy(alpha = 0.45f)
    )
)

val RedDiscountGradient = Brush.linearGradient(
    colors = listOf(
        JashRed,
        JashRedBright
    )
)

val PurpleSectionAccentBrush = Brush.linearGradient(
    colors = listOf(
        JashPurple,
        JashPurpleBright
    )
)
