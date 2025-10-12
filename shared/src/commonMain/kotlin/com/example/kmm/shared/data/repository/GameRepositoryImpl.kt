package com.example.kmm.shared.data.repository

import com.example.kmm.shared.data.api.ApiError
import com.example.kmm.shared.data.api.ApiService
import com.example.kmm.shared.data.api.models.Game
import com.example.kmm.shared.data.api.models.Genre
import com.example.kmm.shared.data.local.database.GamesDatabase
import com.example.kmm.shared.domain.repository.GameRepository
import com.example.kmm.shared.firebase.CrashlyticsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class GameRepositoryImpl(
    private val apiService: ApiService,
    private val database: GamesDatabase,
    private val crashlytics: CrashlyticsManager
) : GameRepository {

    override fun getGenres(): Flow<List<Genre>> = flow {
        try {
            val apiGenres = fetchGenresFromApi()
            saveGenresToDatabase(apiGenres)
            emit(apiGenres)
        } catch (e: Exception) {
            crashlytics.logException(e)
            val localGenres = fetchGenresFromDatabase()
            emit(localGenres)
        }
    }
        .catch { e ->
            crashlytics.logException(e)
            throw ApiError.UnknownError("Failed to get genres: ${e.message}")
        }
        .flowOn(Dispatchers.IO)

    override fun getGamesByGenres(genreIds: List<Int>, page: Int): Flow<List<Game>> = flow {
        if (genreIds.isEmpty()) {
            emit(emptyList())
        } else
            if (page == 1) {
                val localGames = fetchGamesFromDatabase(genreIds)
                if (localGames.isNotEmpty()) {
                    val games = mapDatabaseGamesToDomain(localGames)
                    emit(games)
                }
            }

        try {
            val apiGames = fetchGamesFromApi(genreIds, page)
            if (page == 1) {
                saveGamesToDatabase(apiGames)
            }
            emit(apiGames)
        } catch (e: Exception) {
            if (page == 1) {
                val localGames = fetchGamesFromDatabase(genreIds)
                if (localGames.isEmpty()) {
                    crashlytics.logException(e)
                    throw ApiError.UnknownError("No data available: ${e.message}")
                }
            } else {
                crashlytics.logException(e)
            }
        }
    }
        .catch { e ->
            {
                crashlytics.logException(e)
                throw ApiError.UnknownError("Failed to get games: ${e.message}")
            }
        }
        .flowOn(Dispatchers.IO)

    override fun refreshGamesByGenres(genreIds: List<Int>, page: Int): Flow<List<Game>> = flow {
        val localGames = fetchGamesFromDatabase(genreIds)
        try {
            val apiGames = fetchGamesFromApi(genreIds, page)
            saveGamesToDatabase(apiGames)
            emit(apiGames)
        } catch (e: Exception) {
            if (localGames.isEmpty()) {
                crashlytics.logException(e)
                throw ApiError.UnknownError("No data available: ${e.message}")
            }
        }
    }
        .catch { e ->
            {
                crashlytics.logException(e)
                throw ApiError.UnknownError("Failed to get games: ${e.message}")
            }
        }
        .flowOn(Dispatchers.IO)

    override fun getGameDetails(gameId: Int): Flow<Game> = flow {
        try {
            val apiGame = fetchGameDetailsFromApi(gameId)
            saveGameToDatabase(apiGame)
            emit(apiGame)
        } catch (_: Exception) {
            val game = fetchGameDetailsFromDatabase(gameId)
            emit(game)
        }
    }
        .catch { e ->
            {
                crashlytics.logException(e)
                throw ApiError.UnknownError("Failed to get game details: ${e.message}")
            }
        }
        .flowOn(Dispatchers.IO)


    private suspend fun fetchGenresFromApi(): List<Genre> {
        val apiResponse = apiService.getGenres()
        return apiResponse.results
    }

    private fun fetchGenresFromDatabase(): List<Genre> {
        return database.gamesQueries.selectAllGenres()
            .executeAsList()
            .map { genreEntity ->
                Genre(
                    id = genreEntity.id.toInt(),
                    name = genreEntity.name,
                    imageBackground = genreEntity.image_background
                )
            }
    }

    private fun saveGenresToDatabase(genres: List<Genre>) {
        genres.forEach { genre ->
            database.gamesQueries.insertGenre(
                id = genre.id.toLong(),
                name = genre.name,
                image_background = genre.imageBackground
            )
        }
    }

    private fun fetchGamesFromDatabase(genreIds: List<Int>): List<com.example.kmm.shared.data.local.database.Game> {
        return try {
            if (genreIds.isNotEmpty()) {
                genreIds.flatMap { genreId ->
                    database.gamesQueries.selectGamesByGenre(genreId.toLong())
                        .executeAsList()
                }.distinctBy { it.id }
            } else {
                database.gamesQueries.selectAllGames().executeAsList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun fetchGamesFromApi(genreIds: List<Int>, page: Int): List<Game> {
        val apiResponse = apiService.getGamesByGenres(genreIds, page)
        return apiResponse.results
    }

    private fun saveGamesToDatabase(games: List<Game>) {
        games.forEach { game ->
            database.gamesQueries.insertGame(
                id = game.id.toLong(),
                name = game.name,
                description = game.descriptionRaw,
                released = game.released,
                background_image = game.backgroundImage,
                rating = game.rating,
                rating_top = game.ratingTop?.toLong(),
                metacritic = game.metacritic?.toLong(),
            )
            game.genres.forEach { genre ->
                database.gamesQueries.insertGameGenre(
                    game_id = game.id.toLong(),
                    genre_id = genre.id.toLong()
                )
            }
        }
    }

    private fun mapDatabaseGamesToDomain(databaseGames: List<com.example.kmm.shared.data.local.database.Game>): List<Game> {
        return databaseGames.map { gameEntity ->
            val genres = database.gamesQueries.selectGenresForGame(gameEntity.id)
                .executeAsList()
                .map { genreEntity ->
                    Genre(
                        id = genreEntity.id.toInt(),
                        name = genreEntity.name,
                        imageBackground = genreEntity.image_background
                    )
                }
            Game(
                id = gameEntity.id.toInt(),
                name = gameEntity.name,
                descriptionRaw = gameEntity.description,
                released = gameEntity.released,
                backgroundImage = gameEntity.background_image,
                rating = gameEntity.rating,
                ratingTop = gameEntity.rating_top?.toInt(),
                ratingsCount = null,
                metacritic = gameEntity.metacritic?.toInt(),
                genres = genres,
                platforms = emptyList()
            )
        }
    }

    private suspend fun fetchGameDetailsFromApi(gameId: Int): Game {
        return apiService.getGameDetails(gameId)
    }

    private fun fetchGameDetailsFromDatabase(gameId: Int): Game {
        val localGame = database.gamesQueries.selectGameById(gameId.toLong())
            .executeAsOneOrNull()
            ?: throw ApiError.UnknownError("Game not found")

        val genres = database.gamesQueries.selectGenresForGame(localGame.id)
            .executeAsList()
            .map { genreEntity ->
                Genre(
                    id = genreEntity.id.toInt(),
                    name = genreEntity.name,
                    imageBackground = genreEntity.image_background
                )
            }

        return Game(
            id = localGame.id.toInt(),
            name = localGame.name,
            descriptionRaw = localGame.description,
            released = localGame.released,
            backgroundImage = localGame.background_image,
            rating = localGame.rating,
            ratingTop = localGame.rating_top?.toInt(),
            ratingsCount = null,
            metacritic = localGame.metacritic?.toInt(),
            genres = genres,
            platforms = emptyList()
        )
    }

    private fun saveGameToDatabase(game: Game) {
        database.gamesQueries.insertGame(
            id = game.id.toLong(),
            name = game.name,
            description = game.descriptionRaw,
            released = game.released,
            background_image = game.backgroundImage,
            rating = game.rating,
            rating_top = game.ratingTop?.toLong(),
            metacritic = game.metacritic?.toLong(),
        )
        game.genres.forEach { genre ->
            database.gamesQueries.insertGameGenre(
                game_id = game.id.toLong(),
                genre_id = genre.id.toLong()
            )
        }
    }
}