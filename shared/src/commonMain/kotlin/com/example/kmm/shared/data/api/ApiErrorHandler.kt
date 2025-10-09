package com.example.kmm.shared.data.api

sealed class ApiError : Exception() {
    data class NetworkError(override val message: String) : ApiError()
    data class HttpError(val statusCode: Int, override val message: String) : ApiError()
    data class SerializationError(override val message: String) : ApiError()
    data class UnknownError(override val message: String) : ApiError()
}
