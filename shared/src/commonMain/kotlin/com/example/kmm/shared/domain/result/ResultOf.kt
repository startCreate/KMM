package com.example.kmm.shared.domain.result

sealed interface ResultOf<out SuccessType : Any, out ErrorType : Any> {
    data class Success<out SuccessType : Any> internal constructor(
        val value: SuccessType
    ) : ResultOf<SuccessType, Nothing>

    data class Failure<out ErrorType : Any> internal constructor(
        val error: ErrorType
    ) : ResultOf<Nothing, ErrorType>

    fun isSuccess() = this is Success

    fun isFailure() = this is Failure

    companion object {
        fun <T : Any> success(value: T): Success<T> = Success(value)

        fun <T : Any> failure(
            error: T,
        ): Failure<T> = Failure(error)
    }
}
