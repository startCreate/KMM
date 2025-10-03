package com.example.kmm.shared.domain.entity

data class UiGame(
    val id: Int,
    val name: String,
    val released: String,
    val backgroundImage: String,
    val rating: Double,
    val ratingTop: Int,
    val ratingsCount: Int,
    val genres: List<UiGenre>,
    val platforms: List<UiPlatform>,
    val description: String,
    val metacritic: Int?
)

data class UiGenre(
    val id: Int,
    val name: String,
    val imageBackground: String
)

data class UiPlatform(
    val id: Int,
    val name: String,
    val slug: String
)

sealed class MappingResult<T> {
    data class Success<T>(val data: T) : MappingResult<T>()
    data class Error<T>(val message: String) : MappingResult<T>()
}
