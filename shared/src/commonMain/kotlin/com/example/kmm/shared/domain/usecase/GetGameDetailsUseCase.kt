package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.presentation.entity.UiGame
import com.example.kmm.shared.domain.error.ErrorHandler
import com.example.kmm.shared.domain.mapper.GameMapper
import com.example.kmm.shared.domain.repository.GameRepository
import com.example.kmm.shared.domain.result.ResultOf
import com.example.kmm.shared.presentation.entity.MappingResult

class GetGameDetailsUseCase(
    private val gameRepository: GameRepository
) : UseCaseWithParams<UiGame, String, Int> {

    override suspend fun invoke(params: Int): ResultOf<UiGame, String> {
        val result = gameRepository.getGameDetails(params)
        return if (result.isSuccess) {
            val apiGame = result.getOrNull()
            if (apiGame != null) {
                val mappingResult = GameMapper.mapGame(apiGame)
                when (mappingResult) {
                    is MappingResult.Success -> ResultOf.success(mappingResult.data)
                    is MappingResult.Error -> ResultOf.failure(mappingResult.message)
                }
            } else {
                ResultOf.failure("Game not found")
            }
        } else {
            val error = result.exceptionOrNull()
            val errorMessage = ErrorHandler.handleError(error)
            ResultOf.failure(errorMessage)
        }
    }
}

