package com.example.kmm.shared.data.repository

import com.example.kmm.shared.data.api.ApiError
import com.example.kmm.shared.data.api.RawgApiService
import com.example.kmm.shared.domain.entity.Game
import com.example.kmm.shared.domain.entity.Genre
import com.example.kmm.shared.domain.repository.GameRepository

class GameRepositoryImpl(private val apiService: RawgApiService) : GameRepository {
    
    override suspend fun getGenres(): Result<List<Genre>> {
        return try {
            val genres = apiService.getGenres().results
            Result.success(genres)
        } catch (e: ApiError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(ApiError.UnknownError("Unexpected error: ${e.message}"))
        }
    }
    
    override suspend fun getGamesByGenres(genreIds: List<Int>, page: Int): Result<List<Game>> {
        return try {
            val games = apiService.getGamesByGenres(genreIds, page).results
            Result.success(games)
        } catch (e: ApiError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(ApiError.UnknownError("Unexpected error: ${e.message}"))
        }
    }
    
    override suspend fun getGameDetails(gameId: Int): Result<Game> {
        return try {
            val game = apiService.getGameDetails(gameId)
            Result.success(game)
        } catch (e: ApiError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(ApiError.UnknownError("Unexpected error: ${e.message}"))
        }
    }
}