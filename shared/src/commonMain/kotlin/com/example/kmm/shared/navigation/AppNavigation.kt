package com.example.kmm.shared.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import androidx.navigation.compose.rememberNavController
import com.example.kmm.shared.data.local.AppPreferencesManager
import com.example.kmm.shared.domain.usecase.AppPreferencesUseCase
import com.example.kmm.shared.presentation.screens.GameDetailsScreen
import com.example.kmm.shared.presentation.screens.GamesListScreen
import com.example.kmm.shared.presentation.screens.OnboardingScreen
import com.example.kmm.shared.presentation.screens.SettingsScreen
import com.example.kmm.shared.presentation.screens.SplashScreen
import org.koin.compose.koinInject

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    startDestination: Any = SplashRoute
) {
    val preferences: AppPreferencesUseCase = koinInject()
    val isOnboardingCompleted by preferences.isOnboardingCompleted.collectAsState(false)

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable<SplashRoute> {
            SplashScreen(
                onSplashFinished = {
                    val destination = if (isOnboardingCompleted) {
                        GamesListRoute
                    } else {
                        OnboardingRoute
                    }
                    navController.navigate(destination) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                }
            )
        }
        
        composable<OnboardingRoute> {
            OnboardingScreen(
                onContinue = {
                    navController.navigate(GamesListRoute) {
                        popUpTo(OnboardingRoute) { inclusive = true }
                    }
                }
            )
        }
        
        composable<GamesListRoute> {
            GamesListScreen(
                onGameClick = { gameId ->
                    navController.navigate(GameDetailsRoute(gameId))
                },
                onSettingsClick = {
                    navController.navigate(SettingsRoute)
                }
            )
        }
        
        composable<GameDetailsRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<GameDetailsRoute>()
            GameDetailsScreen(
                gameId = route.gameId,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        composable<SettingsRoute> {
            SettingsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
