package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.domain.repository.AppPreferencesRepository
import kotlinx.coroutines.flow.Flow

class GetSelectedGenresUseCase(private val repository: AppPreferencesRepository) {
    operator fun invoke(): Flow<List<Int>> = repository.selectedGenres
}

class SetSelectedGenresUseCase(private val repository: AppPreferencesRepository) {
    suspend operator fun invoke(genreIds: List<Int>) = repository.setSelectedGenres(genreIds)
}
