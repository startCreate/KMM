package com.example.kmm.shared.data.api

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.serialization.SerializationException

sealed class ApiError : Exception() {
    data class NetworkError(override val message: String) : ApiError()
    data class HttpError(val statusCode: Int, override val message: String) : ApiError()
    data class SerializationError(override val message: String) : ApiError()
    data class UnknownError(override val message: String) : ApiError()
}

class ApiErrorHandler {

    suspend fun <T> executeWithErrorHandling(
        block: suspend () -> T
    ): T {
        return try {
            block()
        } catch (e: Exception) {
            throw mapExceptionToApiError(e)
        }
    }

    private fun mapExceptionToApiError(exception: Exception): ApiError {
        return when (exception) {
            is ClientRequestException -> {
                ApiError.HttpError(
                    statusCode = exception.response.status.value,
                    message = "HTTP ${exception.response.status.value}: ${exception.message}"
                )
            }

            is ServerResponseException -> {
                ApiError.HttpError(
                    statusCode = exception.response.status.value,
                    message = "Server error ${exception.response.status.value}: ${exception.message}"
                )
            }

            is SerializationException -> {
                ApiError.SerializationError("Serialization error: ${exception.message}")
            }

            else -> {
                val errorMessage = exception.message ?: "Unknown error"
                when {
                    errorMessage.contains("UnknownHostException", ignoreCase = true) ||
                            errorMessage.contains("No internet connection", ignoreCase = true) -> {
                        ApiError.NetworkError("Network error: No internet connection")
                    }

                    errorMessage.contains("ConnectException", ignoreCase = true) ||
                            errorMessage.contains("Connection failed", ignoreCase = true) -> {
                        ApiError.NetworkError("Network error: Connection failed")
                    }

                    else -> {
                        ApiError.UnknownError("Unknown error: $errorMessage")
                    }
                }
            }
        }
    }
}
