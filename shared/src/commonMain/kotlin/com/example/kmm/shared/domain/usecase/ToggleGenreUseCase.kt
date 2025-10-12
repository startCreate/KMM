package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.domain.repository.AppPreferencesRepository

class ToggleGenreUseCase(private val repository: AppPreferencesRepository) {
    suspend operator fun invoke(genreId: Int) = repository.toggleGenre(genreId)
}
