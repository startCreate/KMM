package com.example.kmm.shared.domain.mapper

import com.example.kmm.shared.domain.entity.GameDto
import com.example.kmm.shared.domain.entity.GenreDto
import com.example.kmm.shared.domain.entity.PlatformDto
import com.example.kmm.shared.domain.entity.Game
import com.example.kmm.shared.domain.entity.Genre
import com.example.kmm.shared.domain.entity.Platform

fun GameDto.toUiGame(): Game {
    return Game(
        id = this.id,
        name = this.name.ifBlank { "" },
        released = this.released ?: "",
        backgroundImage = this.backgroundImage.orEmpty(),
        rating = this.rating ?: 0.0,
        ratingTop = this.ratingTop ?: 5,
        ratingsCount = this.ratingsCount ?: 0,
        genres = this.genres.map { it.toUiGenre() },
        platforms = this.platforms?.map { it.platform.toUiPlatform() } ?: emptyList(),
        description = this.descriptionRaw ?: ""
    )
}

fun GenreDto.toUiGenre(): Genre {
    return Genre(
        id = this.id,
        name = this.name.ifBlank { "" },
        imageBackground = this.imageBackground.orEmpty()
    )
}

fun PlatformDto.toUiPlatform(): Platform {
    return Platform(
        id = this.id,
        name = this.name.ifBlank { "" }
    )
}

fun List<GameDto>.toUiGames(): List<Game> {
    return this.map { game ->
        game.toUiGame()
    }
}

fun List<GenreDto>.toUiGenres(): List<Genre> {
    return this.map { genre ->
        genre.toUiGenre()
    }
}
