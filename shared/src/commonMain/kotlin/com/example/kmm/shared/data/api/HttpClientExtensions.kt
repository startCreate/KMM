package com.example.kmm.shared.data.api

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.serialization.SerializationException

fun Exception.mapExceptionToApiError(): ApiError {
    return when (this) {
        is ClientRequestException -> {
            ApiError.HttpError(
                statusCode = response.status.value,
                message = "HTTP ${response.status.value}: ${message}"
            )
        }

        is ServerResponseException -> {
            ApiError.HttpError(
                statusCode = response.status.value,
                message = "Server error ${response.status.value}: ${message}"
            )
        }

        is SerializationException -> {
            ApiError.SerializationError("Serialization error: ${message}")
        }

        else -> ApiError.NetworkError("Network error: Connection failed")
    }
}
