package com.example.kmm.shared.data.api

import com.example.kmm.shared.domain.entity.Game
import com.example.kmm.shared.domain.entity.GameResponse
import com.example.kmm.shared.domain.entity.GenresResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*

class ApiService(
    private val httpClient: HttpClient
) {
    
    suspend fun getGenres(): GenresResponse {
        return try {
            httpClient.get("/api/genres") {
                parameter("key", ApiConfig.API_KEY)
            }.body<GenresResponse>()
        } catch (e: Exception) {
            throw e.mapExceptionToApiError()
        }
    }
    
    suspend fun getGamesByGenres(genreIds: List<Int>, page: Int = 1): GameResponse {
        val genresParam = genreIds.joinToString(",")
        return try {
            httpClient.get("/api/games") {
                parameter("key", ApiConfig.API_KEY)
                parameter("genres", genresParam)
                parameter("page", page)
                parameter("page_size", ApiConfig.PAGE_SIZE)
                parameter("ordering", "-rating")
            }.body<GameResponse>()
        } catch (e: Exception) {
            throw e.mapExceptionToApiError()
        }
    }
    
    suspend fun getGameDetails(gameId: Int): Game {
        return try {
            httpClient.get("/api/games/$gameId") {
                parameter("key", ApiConfig.API_KEY)
            }.body<Game>()
        } catch (e: Exception) {
            throw e.mapExceptionToApiError()
        }
    }
}