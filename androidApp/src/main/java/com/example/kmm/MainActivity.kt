package com.example.kmm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.kmm.shared.data.local.AppPreferencesManager
import com.example.kmm.shared.navigation.AppNavigation
import com.example.kmm.shared.navigation.GamesListRoute
import com.example.kmm.shared.navigation.OnboardingRoute
import com.example.kmm.shared.theme.GamesAppTheme
import org.koin.android.ext.koin.androidContext
import org.koin.compose.koinInject
import org.koin.core.context.startKoin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        startKoin {
            androidContext(this@MainActivity)
            modules(com.example.kmm.di.appModule)
        }

        setContent {
            val preferencesManager: AppPreferencesManager = koinInject()
            val isDarkTheme by preferencesManager.isDarkTheme.collectAsState(false)
            val isOnboardingCompleted by preferencesManager.isOnboardingCompleted.collectAsState(false)
            val navController = rememberNavController()

            val startDestination = remember(isOnboardingCompleted) {
                if (isOnboardingCompleted) GamesListRoute else OnboardingRoute
            }
            GamesAppTheme(
                darkTheme = isDarkTheme
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        navController = navController,
                        startDestination = startDestination
                    )
                }
            }
        }
    }
}
