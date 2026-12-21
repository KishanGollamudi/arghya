package com.kishan.arghya.ui.theme

import androidx.compose.ui.graphics.Color

// Warm Paper / Ivory (Light Default)
val PaperBackground = Color(0xFFFBF8F1)
val PaperSurface = Color(0xFFF4EFE4)
val PaperSurfaceHigh = Color(0xFFECE5D7)
val PaperInk = Color(0xFF1E1B18)
val PaperInkMuted = Color(0xFF5D554C)
val PaperBorder = Color(0xFFE3DCD0)
val PaperBorderStrong = Color(0xFFD0C7B6)
val SaffronPrimary = Color(0xFFC86D1F)
val SaffronOnPrimary = Color(0xFFFFFFFF)
val SaffronContainer = Color(0xFFF6E2CE)
val SaffronOnContainer = Color(0xFF5A2E06)
val OchreSecondary = Color(0xFF8C6239)
val OchreContainer = Color(0xFFEEE0CE)
val OchreOnContainer = Color(0xFF3A2410)
val TulsiTertiary = Color(0xFF4C6A50)
val TulsiContainer = Color(0xFFDCE8DD)

// Sandalwood Dark Mode
val SandalwoodBackground = Color(0xFF161513)
val SandalwoodSurface = Color(0xFF1F1D1A)
val SandalwoodSurfaceHigh = Color(0xFF2A2723)
val SandalwoodInk = Color(0xFFF2ECE1)
val SandalwoodInkMuted = Color(0xFFB5AA9B)
val SandalwoodBorder = Color(0xFF332F29)
val SandalwoodBorderStrong = Color(0xFF474139)
val SaffronDarkPrimary = Color(0xFFE5954A)
val SaffronDarkOnPrimary = Color(0xFF2D1602)
val SaffronDarkContainer = Color(0xFF492B0F)
val SaffronDarkOnContainer = Color(0xFFFADBB9)
val OchreDarkSecondary = Color(0xFFCBA67E)
val OchreDarkContainer = Color(0xFF362A1E)
val OchreDarkOnContainer = Color(0xFFEDD8C1)
val TulsiDarkTertiary = Color(0xFF8FB494)
val TulsiDarkContainer = Color(0xFF223325)

// AMOLED True-Black Mode
val AmoledBackground = Color(0xFF000000)
val AmoledSurface = Color(0xFF0A0908)
val AmoledSurfaceHigh = Color(0xFF15120F)
val AmoledInk = Color(0xFFF3ECE0)
val AmoledInkMuted = Color(0xFFB2A694)
val AmoledBorder = Color(0xFF26211C)
val AmoledBorderStrong = Color(0xFF3A3229)
val AmoledAmberPrimary = Color(0xFFD89248)
val AmoledAmberOnPrimary = Color(0xFF221001)
val AmoledAmberContainer = Color(0xFF38210B)
val AmoledAmberOnContainer = Color(0xFFF4D4B0)

// Subtle Vedic Swara Diacritic Accents for Sight-Reading
data class SwaraAccentPalette(
    val svarita: Color,
    val anudatta: Color,
    val dirghaSvarita: Color
)

val LightSwaraPalette = SwaraAccentPalette(
    svarita = Color(0xFFB85614),       // Warm Saffron
    anudatta = Color(0xFF9A3D28),      // Deep Terracotta
    dirghaSvarita = Color(0xFF936514)  // Aged Amber
)

val DarkSwaraPalette = SwaraAccentPalette(
    svarita = Color(0xFFF0A454),       // Soft Saffron Glow
    anudatta = Color(0xFFE07D63),      // Muted Terracotta
    dirghaSvarita = Color(0xFFE8C16A)  // Soft Gold Amber
)
