package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.presentation.entity.UiGenre
import com.example.kmm.shared.domain.error.ErrorHandler
import com.example.kmm.shared.domain.mapper.toUiGenres
import com.example.kmm.shared.domain.repository.GameRepository
import kotlinx.coroutines.flow.first

class GetGenresUseCase(
    private val gameRepository: GameRepository
) {
    
    suspend fun invoke(): Result<List<UiGenre>> {
        return try {
            val apiGenres = gameRepository.getGenres().first()
            val uiGenres = apiGenres.toUiGenres()
            Result.success(uiGenres)
        } catch (e: Exception) {
            val errorMessage = ErrorHandler.handleError(e)
            Result.failure(Exception(errorMessage))
        }
    }
}
