package com.kishan.arghya.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.kishan.arghya.data.model.AppThemeMode

private val WarmPaperLightScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = SaffronOnPrimary,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = SaffronOnContainer,
    secondary = OchreSecondary,
    onSecondary = SaffronOnPrimary,
    secondaryContainer = OchreContainer,
    onSecondaryContainer = OchreOnContainer,
    tertiary = TulsiTertiary,
    onTertiary = SaffronOnPrimary,
    tertiaryContainer = TulsiContainer,
    background = PaperBackground,
    onBackground = PaperInk,
    surface = PaperSurface,
    onSurface = PaperInk,
    surfaceVariant = PaperSurfaceHigh,
    onSurfaceVariant = PaperInkMuted,
    surfaceContainerLowest = PaperBackground,
    surfaceContainerLow = PaperSurface,
    surfaceContainer = PaperSurface,
    surfaceContainerHigh = PaperSurfaceHigh,
    outline = PaperBorder,
    outlineVariant = PaperBorderStrong
)

private val SandalwoodDarkScheme = darkColorScheme(
    primary = SaffronDarkPrimary,
    onPrimary = SaffronDarkOnPrimary,
    primaryContainer = SaffronDarkContainer,
    onPrimaryContainer = SaffronDarkOnContainer,
    secondary = OchreDarkSecondary,
    onSecondary = SaffronDarkOnPrimary,
    secondaryContainer = OchreDarkContainer,
    onSecondaryContainer = OchreDarkOnContainer,
    tertiary = TulsiDarkTertiary,
    onTertiary = SaffronDarkOnPrimary,
    tertiaryContainer = TulsiDarkContainer,
    background = SandalwoodBackground,
    onBackground = SandalwoodInk,
    surface = SandalwoodSurface,
    onSurface = SandalwoodInk,
    surfaceVariant = SandalwoodSurfaceHigh,
    onSurfaceVariant = SandalwoodInkMuted,
    surfaceContainerLowest = SandalwoodBackground,
    surfaceContainerLow = SandalwoodSurface,
    surfaceContainer = SandalwoodSurface,
    surfaceContainerHigh = SandalwoodSurfaceHigh,
    outline = SandalwoodBorder,
    outlineVariant = SandalwoodBorderStrong
)

private val AmoledTrueBlackScheme = darkColorScheme(
    primary = AmoledAmberPrimary,
    onPrimary = AmoledAmberOnPrimary,
    primaryContainer = AmoledAmberContainer,
    onPrimaryContainer = AmoledAmberOnContainer,
    secondary = OchreDarkSecondary,
    onSecondary = AmoledAmberOnPrimary,
    secondaryContainer = ColorTokens.amoledSecondaryContainer,
    onSecondaryContainer = OchreDarkOnContainer,
    tertiary = TulsiDarkTertiary,
    onTertiary = AmoledAmberOnPrimary,
    tertiaryContainer = ColorTokens.amoledTertiaryContainer,
    background = AmoledBackground,
    onBackground = AmoledInk,
    surface = AmoledSurface,
    onSurface = AmoledInk,
    surfaceVariant = AmoledSurfaceHigh,
    onSurfaceVariant = AmoledInkMuted,
    surfaceContainerLowest = AmoledBackground,
    surfaceContainerLow = AmoledSurface,
    surfaceContainer = AmoledSurface,
    surfaceContainerHigh = AmoledSurfaceHigh,
    outline = AmoledBorder,
    outlineVariant = AmoledBorderStrong
)

private object ColorTokens {
    val amoledSecondaryContainer = androidx.compose.ui.graphics.Color(0xFF21180F)
    val amoledTertiaryContainer = androidx.compose.ui.graphics.Color(0xFF142117)
}

private val ArghyaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

val LocalSwaraPalette = staticCompositionLocalOf { LightSwaraPalette }

/**
 * Resolves whether dark mode should be active for the given [themeMode].
 * For [AppThemeMode.AUTO_TWILIGHT], switches to dark between sunset and sunrise.
 */
fun resolveIsDarkTheme(
    themeMode: AppThemeMode,
    isSystemDark: Boolean,
    sunriseEpochMillis: Long,
    sunsetEpochMillis: Long,
    nowEpochMillis: Long
): Boolean = when (themeMode) {
    AppThemeMode.LIGHT -> false
    AppThemeMode.DARK -> true
    AppThemeMode.AUTO_TWILIGHT -> {
        if (sunriseEpochMillis > 0L && sunsetEpochMillis > 0L && sunriseEpochMillis < sunsetEpochMillis) {
            nowEpochMillis < sunriseEpochMillis || nowEpochMillis >= sunsetEpochMillis
        } else {
            isSystemDark
        }
    }
    AppThemeMode.SYSTEM -> isSystemDark
}

@Composable
fun ArghyaTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    amoledTrueBlack: Boolean = false,
    sunriseEpochMillis: Long = 0L,
    sunsetEpochMillis: Long = 0L,
    nowEpochMillis: Long = System.currentTimeMillis(),
    content: @Composable () -> Unit
) {
    val isDark = resolveIsDarkTheme(
        themeMode = themeMode,
        isSystemDark = isSystemInDarkTheme(),
        sunriseEpochMillis = sunriseEpochMillis,
        sunsetEpochMillis = sunsetEpochMillis,
        nowEpochMillis = nowEpochMillis
    )
    val colorScheme = when {
        isDark && amoledTrueBlack -> AmoledTrueBlackScheme
        isDark -> SandalwoodDarkScheme
        else -> WarmPaperLightScheme
    }
    val swaraPalette = if (isDark) DarkSwaraPalette else LightSwaraPalette

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !isDark
                isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalSwaraPalette provides swaraPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ArghyaTypography,
            shapes = ArghyaShapes,
            content = content
        )
    }
}
