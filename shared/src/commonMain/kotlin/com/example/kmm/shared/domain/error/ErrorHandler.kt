package com.example.kmm.shared.domain.error

import com.example.kmm.shared.data.api.ApiError

object ErrorHandler {
    
    fun handleError(error: Throwable?): String {
        return when (error) {
            is ApiError.NetworkError -> ErrorMessages.NETWORK_ERROR
            is ApiError.HttpError -> ErrorMessages.getHttpErrorMessage(error.statusCode)
            is ApiError.SerializationError -> ErrorMessages.SERIALIZATION_ERROR
            else -> ErrorMessages.getUnknownErrorMessage(error?.message)
        }
    }
}
