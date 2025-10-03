package com.example.kmm.shared.domain.repository

import com.example.kmm.shared.domain.entity.Game
import com.example.kmm.shared.domain.entity.Genre

interface GameRepository {
    suspend fun getGenres(): Result<List<Genre>>
    suspend fun getGamesByGenres(genreIds: List<Int>, page: Int = 1): Result<List<Game>>
    suspend fun getGameDetails(gameId: Int): Result<Game>
}
