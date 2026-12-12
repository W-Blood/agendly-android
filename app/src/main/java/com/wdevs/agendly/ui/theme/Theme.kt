package com.wdevs.agendly.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.agendly.app.ui.theme.AgendlyColors

private val AgendlyDarkColorScheme = darkColorScheme(
    primary = AgendlyColors.TealAccent,
    onPrimary = AgendlyColors.BgDark,
    secondary = AgendlyColors.TealHover,
    onSecondary = AgendlyColors.TextWhite,
    background = AgendlyColors.BgDark,
    onBackground = AgendlyColors.TextWhite,
    surface = AgendlyColors.BgCard,
    onSurface = AgendlyColors.TextWhite,
    surfaceVariant = AgendlyColors.BgInput,
    onSurfaceVariant = AgendlyColors.TextMuted,
    outline = AgendlyColors.BorderSubtle
)

@Composable
fun AgendlyTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = AgendlyColors.BgDark.toArgb()
                window.navigationBarColor = AgendlyColors.BgDark.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = AgendlyDarkColorScheme,
        typography = Typography,
        content = content
    )
}