package com.example.kmm.shared.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.example.kmm.shared.ui.screens.OnboardingScreen
import com.example.kmm.shared.ui.viewmodel.OnboardingViewModel
import org.koin.compose.koinInject

@Composable
fun App() {
    val viewModel: OnboardingViewModel = koinInject()
    MaterialTheme {
        OnboardingScreen(onContinue = {}, viewModel = viewModel)
    }
}