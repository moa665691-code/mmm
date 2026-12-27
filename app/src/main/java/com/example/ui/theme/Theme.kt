package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CineFlowDarkColorScheme = darkColorScheme(
    primary = CrispWhite,
    onPrimary = InkDark,
    primaryContainer = ObsidianSurfaceElevated,
    onPrimaryContainer = CrispWhite,
    secondary = PastelPeach,
    onSecondary = InkDark,
    secondaryContainer = ObsidianSurfaceBright,
    onSecondaryContainer = SoftWhite,
    tertiary = PastelLavender,
    onTertiary = InkDark,
    tertiaryContainer = ObsidianSurfaceElevated,
    onTertiaryContainer = CrispWhite,
    background = ObsidianBg,
    onBackground = CrispWhite,
    surface = ObsidianBg,
    onSurface = CrispWhite,
    surfaceVariant = ObsidianSurface,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceBright,
    surfaceContainerHighest = ObsidianOutline,
    outline = ObsidianOutline,
    outlineVariant = DimSlate,
    error = CinemaError,
    onError = InkDark,
)

@Composable
fun CineFlowTheme(
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = CineFlowDarkColorScheme,
        typography = CineFlowTypography,
        shapes = CineFlowShapes,
        content = content,
    )
}
