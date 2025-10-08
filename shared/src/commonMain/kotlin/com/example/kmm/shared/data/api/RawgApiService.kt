package com.example.kmm.shared.data.api

import com.example.kmm.shared.domain.entity.Game
import com.example.kmm.shared.domain.entity.GameResponse
import com.example.kmm.shared.domain.entity.GenresResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

const val PAGE_SIZE = 10

class RawgApiService {
    private val httpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                coerceInputValues = true
            })
        }
    }
    
    private val errorHandler = ApiErrorHandler()
    private val baseUrl = "https://api.rawg.io/api"
    private val apiKey = "bf2c5e24194f4e6cba2dc97a7fe8ee1a"
    
    suspend fun getGenres(): GenresResponse {
        return try {
            errorHandler.executeWithErrorHandling {
                httpClient.get("$baseUrl/genres") {
                    parameter("key", apiKey)
                }.body<GenresResponse>()
            }
        } catch (e: Exception) {
            throw ApiError.UnknownError("Failed to fetch genres: ${e.message}")
        }
    }
    
    suspend fun getGamesByGenres(genreIds: List<Int>, page: Int = 1): GameResponse {
        return try {
            val genresParam = genreIds.joinToString(",")
            errorHandler.executeWithErrorHandling {
                httpClient.get("$baseUrl/games") {
                    parameter("key", apiKey)
                    parameter("genres", genresParam)
                    parameter("page", page)
                    parameter("page_size", PAGE_SIZE)
                    parameter("ordering", "-rating")
                }.body<GameResponse>()
            }
        } catch (e: Exception) {
            throw ApiError.UnknownError("Failed to fetch games: ${e.message}")
        }
    }
    
    suspend fun getGameDetails(gameId: Int): Game {
        return try {
            errorHandler.executeWithErrorHandling {
                httpClient.get("$baseUrl/games/$gameId") {
                    parameter("key", apiKey)
                }.body<Game>()
            }
        } catch (e: Exception) {
            throw ApiError.UnknownError("Failed to fetch game details: ${e.message}")
        }
    }
}