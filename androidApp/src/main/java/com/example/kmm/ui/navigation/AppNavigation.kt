package com.example.kmm.ui.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kmm.shared.data.local.GenrePreferences
import com.example.kmm.ui.screens.GamesListScreen
import com.example.kmm.ui.screens.GameDetailsScreen
import com.example.kmm.ui.screens.OnboardingScreen
import com.example.kmm.ui.screens.SettingsScreen
import org.koin.compose.koinInject

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val genrePreferences: GenrePreferences = koinInject()
    
    val isOnboardingCompleted by genrePreferences.isOnboardingCompleted.collectAsState()
    
    val startDestination = if (isOnboardingCompleted) "games_list" else "onboarding"
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("onboarding") {
            OnboardingScreen(
                onContinue = {
                    navController.navigate("games_list") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }
        
        composable("games_list") {
            GamesListScreen(
                onGameClick = { gameId ->
                    navController.navigate("game_details/$gameId")
                },
                onSettingsClick = {
                    navController.navigate("settings")
                }
            )
        }
        
        composable("game_details/{gameId}") { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId")?.toIntOrNull()
            if (gameId != null) {
                GameDetailsScreen(
                    gameId = gameId,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
        
        composable("settings") {
            SettingsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onGenresUpdated = {
                    navController.navigate("games_list") {
                        popUpTo("games_list") { inclusive = true }
                    }
                }
            )
        }
    }
}
