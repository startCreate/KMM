package com.example.kmm.shared.data.repository

import com.example.kmm.shared.data.local.AppPreferencesManager
import com.example.kmm.shared.domain.repository.AppPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class AppPreferencesRepositoryImpl(
    private val preferencesManager: AppPreferencesManager
) : AppPreferencesRepository {

    override val selectedGenres: Flow<List<Int>> = preferencesManager.selectedGenres

    override suspend fun setSelectedGenres(genreIds: List<Int>) {
        preferencesManager.setSelectedGenres(genreIds)
    }

    override val isOnboardingCompleted: Flow<Boolean> = preferencesManager.isOnboardingCompleted

    override suspend fun completeOnboarding() {
        preferencesManager.setOnboardingCompleted(true)
    }

    override val isDarkTheme: Flow<Boolean> = preferencesManager.isDarkTheme

    override suspend fun setDarkTheme(isDark: Boolean) {
        preferencesManager.setDarkTheme(isDark)
    }

    override suspend fun toggleGenre(genreId: Int) {
        val currentGenres = preferencesManager.selectedGenres.firstOrNull() ?: emptyList()
        val updatedGenres = if (currentGenres.contains(genreId)) {
            currentGenres - genreId
        } else {
            currentGenres + genreId
        }
        setSelectedGenres(updatedGenres)
    }
}