package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.presentation.entity.UiGenre
import com.example.kmm.shared.domain.error.ErrorHandler
import com.example.kmm.shared.domain.mapper.GameMapper
import com.example.kmm.shared.domain.repository.GameRepository
import com.example.kmm.shared.domain.result.ResultOf
import com.example.kmm.shared.presentation.entity.MappingResult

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

