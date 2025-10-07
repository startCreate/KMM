package com.example.kmm.shared.theme

import androidx.compose.runtime.Composable

@Composable
actual fun ConfigureStatusBar(
    colorScheme: androidx.compose.material3.ColorScheme,
    darkTheme: Boolean
) {
    // iOS handles status bar appearance automatically through the system
    // No additional configuration needed
}
