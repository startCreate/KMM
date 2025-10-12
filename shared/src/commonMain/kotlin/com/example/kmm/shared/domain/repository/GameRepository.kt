package com.example.kmm.shared.domain.repository

import com.example.kmm.shared.data.api.models.Game
import com.example.kmm.shared.data.api.models.Genre
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    fun getGenres(): Flow<List<Genre>>
    fun getGamesByGenres(genreIds: List<Int>, page: Int): Flow<List<Game>>
    fun getGameDetails(gameId: Int): Flow<Game>
    fun refreshGamesByGenres(genreIds: List<Int>, page: Int): Flow<List<Game>>
}
