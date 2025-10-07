package com.example.kmm.shared.navigation

import kotlinx.serialization.Serializable

@Serializable
object SplashRoute

@Serializable
object OnboardingRoute

@Serializable
object GamesListRoute

@Serializable
data class GameDetailsRoute(val gameId: Int)

@Serializable
object SettingsRoute
