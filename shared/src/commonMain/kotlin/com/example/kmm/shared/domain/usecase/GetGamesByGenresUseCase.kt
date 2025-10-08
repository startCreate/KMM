package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.domain.error.ErrorHandler
import com.example.kmm.shared.domain.mapper.toUiGames
import com.example.kmm.shared.domain.repository.GameRepository
import com.example.kmm.shared.presentation.entity.UiGame
import kotlinx.coroutines.flow.first

class GetGamesByGenresUseCase(
    private val gameRepository: GameRepository
) {

    suspend fun invoke(params: GetGamesByGenresParams): Result<List<UiGame>> {
        return if (params.genreIds.isEmpty()) {
            Result.success(emptyList())
        } else {
            try {
                val apiGames = gameRepository.getGamesByGenres(params.genreIds, params.page).first()
                val uiGames = apiGames.toUiGames()
                Result.success(uiGames)
            } catch (e: Exception) {
                val errorMessage = ErrorHandler.handleError(e)
                Result.failure(Exception(errorMessage))
            }
        }
    }
}

data class GetGamesByGenresParams(
    val genreIds: List<Int>,
    val page: Int = 1
)

