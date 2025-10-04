package com.example.kmm.shared

import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.kmm.shared.di.sharedModule
import com.example.kmm.shared.navigation.AppNavigation
import com.example.kmm.shared.navigation.GamesListRoute
import com.example.kmm.shared.navigation.OnboardingRoute
import com.example.kmm.shared.data.local.AppPreferencesManager
import org.koin.compose.koinInject
import org.koin.dsl.module

val iosAppModule = module {
    includes(sharedModule, iosDataStoreModule)
}

@Composable
fun iOSApp() {
    val preferencesManager: AppPreferencesManager = koinInject()
    val isOnboardingCompleted by preferencesManager.isOnboardingCompleted.collectAsState(false)
    val navController = androidx.navigation.compose.rememberNavController()

    val startDestination = remember(isOnboardingCompleted) {
        if (isOnboardingCompleted) GamesListRoute else OnboardingRoute
    }

    MaterialTheme {
        AppNavigation(
            navController = navController,
            startDestination = startDestination
        )
    }
}
