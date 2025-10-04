package com.example.kmm.shared.domain.mapper

import com.example.kmm.shared.domain.entity.Game
import com.example.kmm.shared.domain.entity.Genre
import com.example.kmm.shared.presentation.entity.MappingResult
import com.example.kmm.shared.domain.entity.Platform
import com.example.kmm.shared.presentation.entity.UiGame
import com.example.kmm.shared.presentation.entity.UiGenre
import com.example.kmm.shared.presentation.entity.UiPlatform

//class and inject

//abstract class BaseMapper<in I, out O>() {
//    abstract fun transform(input: I): O
//    fun transformAll(inputList: List<I>?): List<O> = inputList?.map { transform(it) } ?: emptyList()
//}

object GameMapper {

    fun mapGame(apiGame: Game): MappingResult<UiGame> {
        return try {
            val name = apiGame.name.ifBlank {
                return MappingResult.Error("Game name is empty")
            }

            val released = apiGame.released ?: "Unknown"
            val backgroundImage = apiGame.backgroundImage.orEmpty()
            val rating = apiGame.rating ?: 0.0
            val ratingTop = apiGame.ratingTop ?: 5
            val ratingsCount = apiGame.ratingsCount ?: 0

            val uiGenres = apiGame.genres.mapNotNull { genre ->
                mapGenre(genre).let { result ->
                    when (result) {
                        is MappingResult.Success -> result.data
                        is MappingResult.Error -> null
                    }
                }
            }

            val uiPlatforms = apiGame.platforms?.mapNotNull { platformWrapper ->
                mapPlatform(platformWrapper.platform).let { result ->
                    when (result) {
                        is MappingResult.Success -> result.data
                        is MappingResult.Error -> null
                    }
                }
            } ?: emptyList()

            val description = apiGame.descriptionRaw ?: "No description available"

            MappingResult.Success(
                UiGame(
                    id = apiGame.id,
                    name = name,
                    released = released,
                    backgroundImage = backgroundImage,
                    rating = rating,
                    ratingTop = ratingTop,
                    ratingsCount = ratingsCount,
                    genres = uiGenres,
                    platforms = uiPlatforms,
                    description = description,
                )
            )
        } catch (e: Exception) {
            MappingResult.Error("Failed to map game: ${e.message}")
        }
    }

    fun mapGenre(apiGenre: Genre): MappingResult<UiGenre> {
        return try {
            val name = apiGenre.name.ifBlank {
                return MappingResult.Error("Genre name is empty")
            }

            MappingResult.Success(
                UiGenre(
                    id = apiGenre.id,
                    name = name,
                    imageBackground = apiGenre.imageBackground.orEmpty()
                )
            )
        } catch (e: Exception) {
            MappingResult.Error("Failed to map genre: ${e.message}")
        }
    }

    fun mapPlatform(apiPlatform: Platform): MappingResult<UiPlatform> {
        return try {
            val name = apiPlatform.name.ifBlank {
                return MappingResult.Error("Platform name is empty")
            }

            val slug = apiPlatform.slug.ifBlank {
                return MappingResult.Error("Platform slug is empty")
            }

            MappingResult.Success(
                UiPlatform(
                    id = apiPlatform.id,
                    name = name,
                    slug = slug
                )
            )
        } catch (e: Exception) {
            MappingResult.Error("Failed to map platform: ${e.message}")
        }
    }

    fun mapGames(apiGames: List<Game>): MappingResult<List<UiGame>> {
        val uiGames = mutableListOf<UiGame>()
        val errors = mutableListOf<String>()

        apiGames.forEach { apiGame ->
            when (val result = mapGame(apiGame)) {
                is MappingResult.Success -> uiGames.add(result.data)
                is MappingResult.Error -> errors.add("Game ${apiGame.id}: ${result.message}")
            }
        }

        return if (uiGames.isNotEmpty()) {
            MappingResult.Success(uiGames)
        } else {
            MappingResult.Error("No valid games found. Errors: ${errors.joinToString(", ")}")
        }
    }

    fun mapGenres(apiGenres: List<Genre>): MappingResult<List<UiGenre>> {
        val uiGenres = mutableListOf<UiGenre>()
        val errors = mutableListOf<String>()

        apiGenres.forEach { apiGenre ->
            when (val result = mapGenre(apiGenre)) {
                is MappingResult.Success -> uiGenres.add(result.data)
                is MappingResult.Error -> errors.add("Genre ${apiGenre.id}: ${result.message}")
            }
        }

        return if (uiGenres.isNotEmpty()) {
            MappingResult.Success(uiGenres)
        } else {
            MappingResult.Error("No valid genres found. Errors: ${errors.joinToString(", ")}")
        }
    }
}
