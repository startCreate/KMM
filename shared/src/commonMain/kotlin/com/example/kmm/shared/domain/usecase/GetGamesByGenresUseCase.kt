package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.presentation.entity.UiGame
import com.example.kmm.shared.domain.error.ErrorHandler
import com.example.kmm.shared.domain.mapper.GameMapper
import com.example.kmm.shared.domain.repository.GameRepository
import com.example.kmm.shared.domain.result.ResultOf
import com.example.kmm.shared.presentation.entity.MappingResult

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

// Params data class
data class GetGamesByGenresParams(
    val genreIds: List<Int>,
    val page: Int = 1
)

