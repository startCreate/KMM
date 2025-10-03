package com.example.kmm.shared

import androidx.compose.ui.window.ComposeUIViewController
import com.example.kmm.shared.ui.App
import com.example.kmm.shared.di.initKoin

fun MainViewController() = ComposeUIViewController {
    initKoin()
    
    App()
}
