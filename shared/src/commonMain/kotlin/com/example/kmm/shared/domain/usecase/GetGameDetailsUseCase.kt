package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.domain.error.ErrorHandler
import com.example.kmm.shared.domain.mapper.toUiGame
import com.example.kmm.shared.domain.repository.GameRepository
import com.example.kmm.shared.domain.entity.Game
import kotlinx.coroutines.flow.first

class GetGameDetailsUseCase(
    private val gameRepository: GameRepository
) {

    suspend fun invoke(gameId: Int): Result<Game> {
        return try {
            val apiGame = gameRepository.getGameDetails(gameId).first()
            val uiGame = apiGame.toUiGame()
            Result.success(uiGame)
        } catch (e: Exception) {
            val errorMessage = ErrorHandler.handleError(e)
            Result.failure(Exception(errorMessage))
        }
    }
}

