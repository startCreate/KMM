package com.example.kmm.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import com.example.kmm.shared.config.ThemeConfigManager
import com.example.kmm.shared.data.local.AppPreferencesManager
import com.example.kmm.shared.di.firebaseModule
import com.example.kmm.shared.di.sharedModule
import com.example.kmm.shared.navigation.AppNavigation
import com.example.kmm.shared.navigation.SplashRoute
import com.example.kmm.shared.theme.GamesAppTheme
import org.koin.compose.koinInject
import org.koin.dsl.module

val iosAppModule = module {
    includes(sharedModule, firebaseModule, iosDataStoreModule)
}

@Composable
fun iOSApp() {
    val preferencesManager: AppPreferencesManager = koinInject()
    val themeConfigManager: ThemeConfigManager = koinInject()
    val isDarkTheme by preferencesManager.isDarkTheme.collectAsState(false)
    val navController = androidx.navigation.compose.rememberNavController()

    LaunchedEffect(Unit) {
        themeConfigManager.initializeThemeSettings()
    }

    GamesAppTheme(darkTheme = isDarkTheme) {
        AppNavigation(
            navController = navController,
            startDestination = SplashRoute
        )
    }
}
