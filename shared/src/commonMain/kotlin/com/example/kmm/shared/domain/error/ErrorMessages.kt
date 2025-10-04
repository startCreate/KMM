package com.example.kmm.shared.domain.error

object ErrorMessages {
    //solve localization later
    const val NETWORK_ERROR = "No internet connection. Please check your network."
    const val HTTP_ERROR = "Server error"
    const val SERIALIZATION_ERROR = "Data processing error"
    const val UNKNOWN_ERROR = "An unexpected error occurred"
    
    fun getHttpErrorMessage(statusCode: Int): String {
        return "$HTTP_ERROR: $statusCode"
    }
    
    fun getUnknownErrorMessage(message: String?): String {
        return "$UNKNOWN_ERROR: $message"
    }
}
