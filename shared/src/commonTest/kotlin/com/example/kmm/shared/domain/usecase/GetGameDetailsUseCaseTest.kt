package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.data.repository.FakeGameRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class GetGameDetailsUseCaseTest {

    private val fakeRepository = FakeGameRepository()
    private val useCase = GetGameDetailsUseCase(fakeRepository)

    @Test
    fun `should return game details for existing game`() = runTest {
        val result = useCase.invoke(gameId = 1)

        result.fold(
            onSuccess = { game ->
                assertEquals(1, game.id)
                assertEquals("Game 1", game.name)
                assertEquals("game1.jpg", game.backgroundImage)
                assertEquals(4.5, game.rating)
                assertEquals("2023-01-01", game.released)
                assertEquals(5, game.ratingTop)
                assertEquals(100, game.ratingsCount)
                assertEquals(1, game.genres.size)
                assertEquals("Action", game.genres[0].name)
                assertEquals(1, game.platforms.size)
                assertEquals("PC", game.platforms[0].name)
                assertEquals("Description for Game 1", game.description)
            },
            onFailure = { error ->
                throw AssertionError("Expected success, but got error: ${error.message}")
            }
        )
    }

    @Test
    fun `should return game details for different game`() = runTest {
        val result = useCase.invoke(gameId = 2)

        result.fold(
            onSuccess = { game ->
                assertEquals(2, game.id)
                assertEquals("Game 2", game.name)
                assertEquals("game2.jpg", game.backgroundImage)
                assertEquals(4.2, game.rating)
                assertEquals("2023-02-01", game.released)
                assertEquals(5, game.ratingTop)
                assertEquals(200, game.ratingsCount)
                assertEquals(1, game.genres.size)
                assertEquals("Adventure", game.genres[0].name)
                assertEquals(1, game.platforms.size)
                assertEquals("PS5", game.platforms[0].name)
                assertEquals("Description for Game 2", game.description)
            },
            onFailure = { error ->
                throw AssertionError("Expected success, but got error: ${error.message}")
            }
        )
    }

    @Test
    fun `should handle non-existent game`() = runTest {
        val result = useCase.invoke(gameId = 999)

        result.fold(
            onSuccess = { game ->
                throw AssertionError("Expected error for non-existent game, but got success: $game")
            },
            onFailure = { error ->
                assertTrue(error.message?.contains("Game not found") == true)
            }
        )
    }

    @Test
    fun `should handle repository error`() = runTest {
        fakeRepository.configureError("Repository error")

        val result = useCase.invoke(gameId = 1)

        result.fold(
            onSuccess = { game ->
                throw AssertionError("Expected error, but got success: $game")
            },
            onFailure = { error ->
                assertTrue(error.message?.contains("Repository error") == true)
            }
        )
    }
}
