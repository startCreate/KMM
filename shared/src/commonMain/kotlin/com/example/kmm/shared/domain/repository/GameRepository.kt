package com.example.kmm.shared.domain.repository

import com.example.kmm.shared.domain.entity.GameDto
import com.example.kmm.shared.domain.entity.GenreDto
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    fun getGenres(): Flow<List<GenreDto>>
    fun getGamesByGenres(genreIds: List<Int>, page: Int): Flow<List<GameDto>>
    fun getGameDetails(gameId: Int): Flow<GameDto>
    fun refreshGamesByGenres(genreIds: List<Int>, page: Int): Flow<List<GameDto>>
}
