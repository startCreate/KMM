package com.example.kmm.shared.domain.entity

data class Game(
    val id: Int,
    val name: String,
    val released: String,
    val backgroundImage: String,
    val rating: Double,
    val ratingTop: Int,
    val ratingsCount: Int,
    val genres: List<Genre>,
    val platforms: List<Platform>,
    val description: String,
)

data class Genre(
    val id: Int,
    val name: String,
    val imageBackground: String
)

data class Platform(
    val id: Int,
    val name: String
)

sealed class MappingResult<T> {
    data class Success<T>(val data: T) : MappingResult<T>()
    data class Error<T>(val message: String) : MappingResult<T>()
}
