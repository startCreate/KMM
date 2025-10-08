package com.example.kmm.shared.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kmm.shared.domain.usecase.AppPreferencesUseCase
import com.example.kmm.shared.domain.usecase.GetGenresUseCase
import com.example.kmm.shared.presentation.entity.UiGenre
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class OnboardingUiState {
    object Loading : OnboardingUiState()
    data class Success(val genres: List<UiGenre>) : OnboardingUiState()
    data class Error(val message: String) : OnboardingUiState()
}

class OnboardingViewModel(
    private val getGenresUseCase: GetGenresUseCase,
    private val appPreferencesUseCase: AppPreferencesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<OnboardingUiState>(OnboardingUiState.Loading)
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    val selectedGenres: Flow<List<Int>> = appPreferencesUseCase.selectedGenres

    fun loadGenres() {
        viewModelScope.launch {
            _uiState.value = OnboardingUiState.Loading
            
            val result = getGenresUseCase.invoke()
            result.fold(
                onSuccess = { genres ->
                    _uiState.value = OnboardingUiState.Success(genres)
                },
                onFailure = { exception ->
                    _uiState.value = OnboardingUiState.Error(exception.message ?: "Unknown error")
                }
            )
        }
    }

    fun retryLoadGenres() {
        loadGenres()
    }

    fun selectGenre(genreId: Int) {
        viewModelScope.launch {
            appPreferencesUseCase.toggleGenre(genreId)
        }
    }

    fun setOnboardingCompleted() {
        viewModelScope.launch {
            appPreferencesUseCase.completeOnboarding()
        }
    }
}
