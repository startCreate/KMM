package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.domain.error.ErrorHandler
import com.example.kmm.shared.domain.mapper.toUiGames
import com.example.kmm.shared.domain.repository.GameRepository
import com.example.kmm.shared.presentation.entity.UiGame
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class GetGamesByGenresUseCase(
    private val gameRepository: GameRepository
) {

    fun invoke(params: GetGamesByGenresParams): Flow<Result<List<UiGame>>> {
        return gameRepository.getGamesByGenres(params.genreIds, params.page)
            .map { games ->
                val uiGames = games.toUiGames()
                Result.success(uiGames)
            }
            .catch { e ->
                val errorMessage = ErrorHandler.handleError(e)
                emit(Result.failure(Exception(errorMessage)))
            }
    }
}

data class GetGamesByGenresParams(
    val genreIds: List<Int>,
    val page: Int = 1
)
