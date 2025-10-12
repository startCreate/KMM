package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.domain.repository.AppPreferencesRepository
import kotlinx.coroutines.flow.Flow

class GetThemeUseCase(private val repository: AppPreferencesRepository) {
    operator fun invoke(): Flow<Boolean> = repository.isDarkTheme
}

class SetThemeUseCase(private val repository: AppPreferencesRepository) {
    suspend operator fun invoke(isDark: Boolean) = repository.setDarkTheme(isDark)
}
