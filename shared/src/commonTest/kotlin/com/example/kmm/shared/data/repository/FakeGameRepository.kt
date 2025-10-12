package com.example.kmm.shared.data.repository

import com.example.kmm.shared.data.api.models.Game
import com.example.kmm.shared.data.api.models.Genre
import com.example.kmm.shared.data.api.models.Platform
import com.example.kmm.shared.data.api.models.PlatformWrapper
import com.example.kmm.shared.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Simplified fake implementation of GameRepository for testing
 */
class FakeGameRepository : GameRepository {

    private val fakeGenres = listOf(
        Genre(id = 1, name = "Action", imageBackground = "action.jpg"),
        Genre(id = 2, name = "Adventure", imageBackground = "adventure.jpg"),
        Genre(id = 3, name = "RPG", imageBackground = "rpg.jpg")
    )

    private val fakeGames = listOf(
        Game(
            id = 1,
            name = "Game 1",
            backgroundImage = "game1.jpg",
            rating = 4.5,
            released = "2023-01-01",
            ratingTop = 5,
            ratingsCount = 100,
            metacritic = 85,
            genres = listOf(fakeGenres[0]),
            platforms = listOf(PlatformWrapper(Platform(id = 1, name = "PC"))),
            descriptionRaw = "Description for Game 1"
        ),
        Game(
            id = 2,
            name = "Game 2",
            backgroundImage = "game2.jpg",
            rating = 4.2,
            released = "2023-02-01",
            ratingTop = 5,
            ratingsCount = 200,
            metacritic = 80,
            genres = listOf(fakeGenres[1]),
            platforms = listOf(PlatformWrapper(Platform(id = 2, name = "PS5"))),
            descriptionRaw = "Description for Game 2"
        )
    )

    var shouldReturnEmptyGenres = false
    var shouldReturnEmptyGames = false
    var shouldThrowError = false
    var errorMessage = "Test error"

    override fun getGenres(): Flow<List<Genre>> = flow {
        if (shouldThrowError) {
            throw Exception(errorMessage)
        }
        if (shouldReturnEmptyGenres) {
            emit(emptyList())
        } else {
            emit(fakeGenres)
        }
    }

    override fun getGamesByGenres(genreIds: List<Int>, page: Int): Flow<List<Game>> = flow {
        if (shouldThrowError) {
            throw Exception(errorMessage)
        }
        if (shouldReturnEmptyGames) {
            emit(emptyList())
        } else {
            val gamesPerPage = 1
            val startIndex = (page - 1) * gamesPerPage
            val endIndex = minOf(startIndex + gamesPerPage, fakeGames.size)

            if (startIndex < fakeGames.size) {
                emit(fakeGames.subList(startIndex, endIndex))
            } else {
                emit(emptyList())
            }
        }
    }

    override fun getGameDetails(gameId: Int): Flow<Game> = flow {
        if (shouldThrowError) {
            throw Exception(errorMessage)
        }
        val game = fakeGames.find { it.id == gameId }
        if (game != null) {
            emit(game)
        } else {
            throw Exception("Game not found")
        }
    }

    override fun refreshGamesByGenres(genreIds: List<Int>, page: Int): Flow<List<Game>> = flow {
        if (shouldThrowError) {
            throw Exception(errorMessage)
        }
        if (shouldReturnEmptyGames) {
            emit(emptyList())
        } else {
            emit(listOf(fakeGames[0]))
        }
    }

    fun configureEmptyGenres() {
        shouldReturnEmptyGenres = true
    }

    fun configureError(message: String = "Test error") {
        shouldThrowError = true
        errorMessage = message
    }
}
