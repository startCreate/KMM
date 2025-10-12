package com.example.kmm.shared.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
actual fun ConfigureStatusBar(
    colorScheme: androidx.compose.material3.ColorScheme,
    darkTheme: Boolean
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            (view.context as? androidx.activity.ComponentActivity)?.window?.let { window ->
                val insetsController = WindowCompat.getInsetsController(window, view)
                window.statusBarColor = colorScheme.surface.toArgb()
                insetsController.isAppearanceLightStatusBars = !darkTheme
            }
        }
    }
}
