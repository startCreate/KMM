package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.domain.entity.MappingResult
import com.example.kmm.shared.domain.entity.UiGame
import com.example.kmm.shared.domain.entity.UiGenre
import com.example.kmm.shared.domain.error.ErrorHandler
import com.example.kmm.shared.domain.mapper.GameMapper
import com.example.kmm.shared.domain.repository.GameRepository
import com.example.kmm.shared.domain.result.ResultOf

class GetGenresUseCase(
    private val gameRepository: GameRepository
) : UseCase<List<UiGenre>, String> {

    override suspend fun invoke(): ResultOf<List<UiGenre>, String> {
        val result = gameRepository.getGenres()
        return if (result.isSuccess) {
            val apiGenres = result.getOrNull() ?: emptyList()
            val mappingResult = GameMapper.mapGenres(apiGenres)
            when (mappingResult) {
                is MappingResult.Success -> ResultOf.success(mappingResult.data)
                is MappingResult.Error -> ResultOf.failure(mappingResult.message)
            }
        } else {
            val error = result.exceptionOrNull()
            val errorMessage = ErrorHandler.handleError(error)
            ResultOf.failure(errorMessage)
        }
    }
}

class GetGamesByGenresUseCase(
    private val gameRepository: GameRepository
) : UseCaseWithParams<List<UiGame>, String, GetGamesByGenresParams> {

    override suspend fun invoke(params: GetGamesByGenresParams): ResultOf<List<UiGame>, String> {
        return if (params.genreIds.isEmpty()) {
            ResultOf.success(emptyList())
        } else {
            val result = gameRepository.getGamesByGenres(params.genreIds, params.page)
            if (result.isSuccess) {
                val apiGames = result.getOrNull() ?: emptyList()
                val mappingResult = GameMapper.mapGames(apiGames)
                when (mappingResult) {
                    is MappingResult.Success -> ResultOf.success(mappingResult.data)
                    is MappingResult.Error -> ResultOf.failure(mappingResult.message)
                }
            } else {
                val error = result.exceptionOrNull()
                val errorMessage = ErrorHandler.handleError(error)
                ResultOf.failure(errorMessage)
            }
        }
    }
}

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

data class GetGamesByGenresParams(
    val genreIds: List<Int>,
    val page: Int = 1
)
