package com.example.kmm.shared.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kmm.shared.domain.usecase.GetOnboardingStatusUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed class SplashUiState {
    object Loading : SplashUiState()
    data class Success(val isOnboardingCompleted: Boolean) : SplashUiState()
}

class SplashViewModel(
    private val getOnboardingStatusUseCase: GetOnboardingStatusUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<SplashUiState>(SplashUiState.Loading)
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    fun initialLoad() = viewModelScope.launch {
        delay(2000)
        _uiState.value =
            SplashUiState.Success(
                isOnboardingCompleted = getOnboardingStatusUseCase.invoke().first()
            )
    }
}