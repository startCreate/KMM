package com.example.kmm.shared.domain.usecase

import com.example.kmm.shared.domain.repository.AppPreferencesRepository
import kotlinx.coroutines.flow.Flow

class GetOnboardingStatusUseCase(private val repository: AppPreferencesRepository) {
    operator fun invoke(): Flow<Boolean> = repository.isOnboardingCompleted
}

class SetOnboardingCompletedUseCase(private val repository: AppPreferencesRepository) {
    suspend operator fun invoke() = repository.completeOnboarding()
}
