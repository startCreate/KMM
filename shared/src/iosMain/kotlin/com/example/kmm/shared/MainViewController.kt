package com.example.kmm.shared

import androidx.compose.ui.window.ComposeUIViewController
import org.koin.core.context.startKoin

fun MainViewController() = ComposeUIViewController {
    try {
        startKoin {
            modules(iosAppModule)
        }
    } catch (e: Exception) {
        // Koin already started, ignore
    }

    iOSApp()
}
