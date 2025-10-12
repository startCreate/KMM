package com.example.kmm.shared.domain.mapper

import com.example.kmm.shared.data.api.models.Game
import com.example.kmm.shared.data.api.models.Genre
import com.example.kmm.shared.data.api.models.Platform
import com.example.kmm.shared.presentation.entity.UiGame
import com.example.kmm.shared.presentation.entity.UiGenre
import com.example.kmm.shared.presentation.entity.UiPlatform

fun Game.toUiGame(): UiGame {
    return UiGame(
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

fun Genre.toUiGenre(): UiGenre {
    return UiGenre(
        id = this.id,
        name = this.name.ifBlank { "" },
        imageBackground = this.imageBackground.orEmpty()
    )
}

fun Platform.toUiPlatform(): UiPlatform {
    return UiPlatform(
        id = this.id,
        name = this.name.ifBlank { "" }
    )
}

fun List<Game>.toUiGames(): List<UiGame> {
    return this.map { game ->
        game.toUiGame()
    }
}

fun List<Genre>.toUiGenres(): List<UiGenre> {
    return this.map { genre ->
        genre.toUiGenre()
    }
}
