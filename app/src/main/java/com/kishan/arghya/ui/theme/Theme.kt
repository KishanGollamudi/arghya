package com.kishan.arghya.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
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

private val ArghyaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ArghyaTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) SandalwoodDarkScheme else WarmPaperLightScheme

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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ArghyaTypography,
        shapes = ArghyaShapes,
        content = content
    )
}
