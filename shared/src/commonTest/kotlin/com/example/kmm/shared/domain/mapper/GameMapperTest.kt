package com.example.kmm.shared.domain.mapper

import com.example.kmm.shared.domain.entity.GameDto
import com.example.kmm.shared.domain.entity.GenreDto
import com.example.kmm.shared.domain.entity.PlatformDto
import com.example.kmm.shared.domain.entity.PlatformWrapperDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GameMapperTest {

    @Test
    fun `should map Game to UiGame correctly`() {
        val game = GameDto(
            id = 1,
            name = "Test Game",
            backgroundImage = "test.jpg",
            rating = 4.5,
            released = "2023-01-01",
            ratingTop = 5,
            ratingsCount = 100,
            metacritic = 85,
            genres = listOf(GenreDto(id = 1, name = "Action", imageBackground = "action.jpg")),
            platforms = listOf(PlatformWrapperDto(PlatformDto(id = 1, name = "PC"))),
            descriptionRaw = "Test description"
        )

        val uiGame = game.toUiGame()

        assertEquals(1, uiGame.id)
        assertEquals("Test Game", uiGame.name)
        assertEquals("test.jpg", uiGame.backgroundImage)
        assertEquals(4.5, uiGame.rating)
        assertEquals("2023-01-01", uiGame.released)
        assertEquals(5, uiGame.ratingTop)
        assertEquals(100, uiGame.ratingsCount)
        assertEquals(1, uiGame.genres.size)
        assertEquals("Action", uiGame.genres[0].name)
        assertEquals(1, uiGame.platforms.size)
        assertEquals("PC", uiGame.platforms[0].name)
        assertEquals("Test description", uiGame.description)
    }

    @Test
    fun `should handle empty genres and platforms`() {
        val game = GameDto(
            id = 1,
            name = "Test Game",
            backgroundImage = "test.jpg",
            rating = 4.5,
            released = "2023-01-01",
            ratingTop = 5,
            ratingsCount = 100,
            metacritic = 85,
            genres = emptyList(),
            platforms = emptyList(),
            descriptionRaw = "Test description"
        )

        val uiGame = game.toUiGame()

        assertTrue(uiGame.genres.isEmpty())
        assertTrue(uiGame.platforms.isEmpty())
    }

    @Test
    fun `should handle null background image`() {
        val game = GameDto(
            id = 1,
            name = "Test Game",
            backgroundImage = null,
            rating = 4.5,
            released = "2023-01-01",
            ratingTop = 5,
            ratingsCount = 100,
            metacritic = 85,
            genres = emptyList(),
            platforms = emptyList(),
            descriptionRaw = "Test description"
        )

        val uiGame = game.toUiGame()

        assertEquals("", uiGame.backgroundImage)
    }

    @Test
    fun `should map list of Games to UiGames`() {
        val games = listOf(
            GameDto(
                id = 1,
                name = "Game 1",
                backgroundImage = "game1.jpg",
                rating = 4.0,
                released = "2023-01-01",
                ratingTop = 5,
                ratingsCount = 100,
                metacritic = 80,
                genres = emptyList(),
                platforms = emptyList(),
                descriptionRaw = "Description 1"
            ),
            GameDto(
                id = 2,
                name = "Game 2",
                backgroundImage = "game2.jpg",
                rating = 4.5,
                released = "2023-02-01",
                ratingTop = 5,
                ratingsCount = 200,
                metacritic = 90,
                genres = emptyList(),
                platforms = emptyList(),
                descriptionRaw = "Description 2"
            )
        )

        val uiGames = games.toUiGames()

        assertEquals(2, uiGames.size)
        assertEquals("Game 1", uiGames[0].name)
        assertEquals("Game 2", uiGames[1].name)
        assertEquals(4.0, uiGames[0].rating)
        assertEquals(4.5, uiGames[1].rating)
    }
}