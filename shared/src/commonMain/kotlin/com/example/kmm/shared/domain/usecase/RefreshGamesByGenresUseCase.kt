package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.domain.error.ErrorHandler
import com.example.kmm.shared.domain.mapper.toUiGames
import com.example.kmm.shared.domain.repository.GameRepository
import com.example.kmm.shared.presentation.entity.UiGame
import kotlinx.coroutines.flow.first

class RefreshGamesByGenresUseCase(
    private val gameRepository: GameRepository
) {

    suspend fun invoke(params: RefreshGamesByGenresParams): Result<List<UiGame>> {
        return if (params.genreIds.isEmpty()) {
            Result.success(emptyList())
        } else {
            try {
                val apiGames = gameRepository.refreshGamesByGenres(params.genreIds, params.page).first()
                val uiGames = apiGames.toUiGames()
                Result.success(uiGames)
            } catch (e: Exception) {
                val errorMessage = ErrorHandler.handleError(e)
                Result.failure(Exception(errorMessage))
            }
        }
    }
}

data class RefreshGamesByGenresParams(
    val genreIds: List<Int>,
    val page: Int = 1
)

