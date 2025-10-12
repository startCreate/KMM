package com.example.kmm.shared.domain.repository

import kotlinx.coroutines.flow.Flow

interface AppPreferencesRepository {

    val selectedGenres: Flow<List<Int>>

    suspend fun setSelectedGenres(genreIds: List<Int>)

    val isOnboardingCompleted: Flow<Boolean>

    suspend fun completeOnboarding()

    val isDarkTheme: Flow<Boolean>

    suspend fun setDarkTheme(isDark: Boolean)

    suspend fun toggleGenre(genreId: Int)
}