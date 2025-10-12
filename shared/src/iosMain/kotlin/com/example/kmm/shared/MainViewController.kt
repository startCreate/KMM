package com.example.kmm.shared

import androidx.compose.ui.window.ComposeUIViewController
import com.example.kmm.shared.di.iosAppModule
import org.koin.core.context.startKoin

fun MainViewController() = ComposeUIViewController {
    try {
        startKoin {
            modules(iosAppModule)
        }
    } catch (_: Exception) {
    }

    iOSApp()
}
