package com.example.kmm.shared.domain.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GameDto(
    val id: Int,
    val name: String,
    val released: String?,
    @SerialName("background_image")
    val backgroundImage: String? = null,
    val rating: Double?,
    @SerialName("rating_top")
    val ratingTop: Int?,
    @SerialName("ratings_count")
    val ratingsCount: Int?,
    val genres: List<GenreDto>,
    val platforms: List<PlatformWrapperDto>?,
    @SerialName("description_raw")
    val descriptionRaw: String? = null,
    val metacritic: Int?
)

@Serializable
data class GenreDto(
    val id: Int,
    val name: String,
    @SerialName("image_background")
    val imageBackground: String? = null
)

@Serializable
data class PlatformWrapperDto(
    val platform: PlatformDto
)

@Serializable
data class PlatformDto(
    val id: Int,
    val name: String
)

@Serializable
data class GameResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<GameDto>
)

@Serializable
data class GenresResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<GenreDto>
)
