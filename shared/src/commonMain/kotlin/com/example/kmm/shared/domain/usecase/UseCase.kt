package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.domain.result.ResultOf

interface UseCase<Success : Any, Error : Any> {
    suspend operator fun invoke(): ResultOf<Success, Error>
}

interface UseCaseWithParams<Success : Any, Error : Any, Params : Any> {
    suspend operator fun invoke(params: Params): ResultOf<Success, Error>
}
