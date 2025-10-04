package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.data.local.AppPreferencesManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class AppPreferencesUseCase(
    private val preferencesManager: AppPreferencesManager
) {

    val selectedGenres: Flow<List<Int>> = preferencesManager.selectedGenres

    suspend fun setSelectedGenres(genreIds: List<Int>) {
        preferencesManager.setSelectedGenres(genreIds)
    }

    val isOnboardingCompleted: Flow<Boolean> = preferencesManager.isOnboardingCompleted

    suspend fun completeOnboarding() {
        preferencesManager.setOnboardingCompleted(true)
    }

    suspend fun resetOnboarding() {
        preferencesManager.setOnboardingCompleted(false)
    }

    val isDarkTheme: Flow<Boolean> = preferencesManager.isDarkTheme

    suspend fun setDarkTheme(isDark: Boolean) {
        preferencesManager.setDarkTheme(isDark)
    }

    suspend fun toggleGenre(genreId: Int) {
        val currentGenres = preferencesManager.selectedGenres.firstOrNull() ?: emptyList()
        val updatedGenres = if (currentGenres.contains(genreId)) {
            currentGenres - genreId
        } else {
            currentGenres + genreId
        }
        setSelectedGenres(updatedGenres)
    }
}
