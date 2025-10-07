package com.example.kmm.shared.theme

import androidx.compose.runtime.Composable

/**
 * Platform-specific status bar configuration
 */
@Composable
expect fun ConfigureStatusBar(
    colorScheme: androidx.compose.material3.ColorScheme,
    darkTheme: Boolean
)
