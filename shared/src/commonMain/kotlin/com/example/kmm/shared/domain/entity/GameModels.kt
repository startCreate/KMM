package com.example.kmm.shared.domain.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Game(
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
    val genres: List<Genre>,
    val platforms: List<PlatformWrapper>?,
    @SerialName("description_raw")
    val descriptionRaw: String? = null,
    val metacritic: Int?
)

@Serializable
data class Genre(
    val id: Int,
    val name: String,
    @SerialName("image_background")
    val imageBackground: String? = null
)

@Serializable
data class PlatformWrapper(
    val platform: Platform
)

@Serializable
data class Platform(
    val id: Int,
    val name: String,
    val slug: String
)

@Serializable
data class GameResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<Game>
)

@Serializable
data class GenresResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<Genre>
)
