package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.data.repository.FakeGameRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class GetGenresUseCaseTest {

    private val fakeRepository = FakeGameRepository()
    private val useCase = GetGenresUseCase(fakeRepository)

    @Test
    fun `should return genres successfully`() = runTest {
        val result = useCase.invoke()

        result.fold(
            onSuccess = { genres ->
                assertEquals(3, genres.size)
                assertEquals("Action", genres[0].name)
                assertEquals("Adventure", genres[1].name)
                assertEquals("RPG", genres[2].name)
                assertEquals("action.jpg", genres[0].imageBackground)
                assertEquals("adventure.jpg", genres[1].imageBackground)
                assertEquals("rpg.jpg", genres[2].imageBackground)
            },
            onFailure = { error ->
                throw AssertionError("Expected success, but got error: ${error.message}")
            }
        )
    }

    @Test
    fun `should handle empty genres list`() = runTest {
        fakeRepository.configureEmptyGenres()
        val result = useCase.invoke()
        result.fold(
            onSuccess = { genres ->
                assertTrue(genres.isEmpty())
            },
            onFailure = { error ->
                throw AssertionError("Expected success with empty list, but got error: ${error.message}")
            }
        )
    }

    @Test
    fun `should handle repository error`() = runTest {
        fakeRepository.configureError("Repository error")
        val result = useCase.invoke()
        result.fold(
            onSuccess = { genres ->
                throw AssertionError("Expected error, but got success: $genres")
            },
            onFailure = { error ->
                assertTrue(error.message?.contains("Repository error") == true)
            }
        )
    }
}