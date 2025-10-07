package com.example.kmm.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.example.kmm.shared.data.local.AppPreferencesManager
import com.example.kmm.shared.di.sharedModule
import com.example.kmm.shared.navigation.AppNavigation
import com.example.kmm.shared.navigation.GamesListRoute
import com.example.kmm.shared.navigation.OnboardingRoute
import com.example.kmm.shared.theme.GamesAppTheme
import org.koin.compose.koinInject
import org.koin.dsl.module

val iosAppModule = module {
    includes(sharedModule, iosDataStoreModule)
}

@Composable
fun iOSApp() {
    val preferencesManager: AppPreferencesManager = koinInject()
    val isOnboardingCompleted by preferencesManager.isOnboardingCompleted.collectAsState(false)
    val isDarkTheme by preferencesManager.isDarkTheme.collectAsState(false)
    val navController = androidx.navigation.compose.rememberNavController()

    val startDestination = remember(isOnboardingCompleted) {
        if (isOnboardingCompleted) GamesListRoute else OnboardingRoute
    }

    GamesAppTheme(darkTheme = isDarkTheme) {
        AppNavigation(
            navController = navController,
            startDestination = startDestination
        )
    }
}
