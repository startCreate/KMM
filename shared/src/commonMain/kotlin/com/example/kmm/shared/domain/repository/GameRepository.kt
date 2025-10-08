package com.example.kmm.shared.domain.repository

import com.example.kmm.shared.domain.entity.Game
import com.example.kmm.shared.domain.entity.Genre
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    fun getGenres(): Flow<List<Genre>>
    fun getGamesByGenres(genreIds: List<Int>, page: Int): Flow<List<Game>>
    fun getGameDetails(gameId: Int): Flow<Game>
    
    suspend fun refreshGamesByGenres(genreIds: List<Int>, page: Int): Result<List<Game>>
    suspend fun refreshGameDetails(gameId: Int): Result<Game>
}
