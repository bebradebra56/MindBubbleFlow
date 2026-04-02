package com.mindbf.bubblesflow.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val BubbleFlowColorScheme = darkColorScheme(
    primary = BrightViolet,
    onPrimary = TextPrimary,
    primaryContainer = MediumViolet,
    onPrimaryContainer = LightViolet,
    secondary = NeonCyan,
    onSecondary = DeepViolet,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = NeonCyan,
    tertiary = NeonMagenta,
    onTertiary = DeepViolet,
    tertiaryContainer = SurfaceElevated,
    onTertiaryContainer = NeonMagenta,
    background = DeepViolet,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = MediumViolet,
    outlineVariant = SurfaceElevated,
    error = NeonRed,
    onError = TextPrimary,
    inverseSurface = TextPrimary,
    inverseOnSurface = DeepViolet,
    inversePrimary = BrightViolet
)

@Composable
fun MindBubbleFlowTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = DeepViolet.toArgb()
            window.navigationBarColor = DeepViolet.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = BubbleFlowColorScheme,
        typography = Typography,
        content = content
    )
}
