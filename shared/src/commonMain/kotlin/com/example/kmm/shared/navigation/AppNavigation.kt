package com.example.kmm.shared.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import androidx.navigation.compose.rememberNavController
import com.example.kmm.shared.presentation.screens.GameDetailsScreen
import com.example.kmm.shared.presentation.screens.GamesListScreen
import com.example.kmm.shared.presentation.screens.OnboardingScreen
import com.example.kmm.shared.presentation.screens.SettingsScreen

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    startDestination: Any = OnboardingRoute
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable<OnboardingRoute> {
            OnboardingScreen(
                onContinue = {
                    navController.navigate(GamesListRoute)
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
