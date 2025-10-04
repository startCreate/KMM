package com.example.kmm.shared.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kmm.shared.domain.usecase.AppPreferencesUseCase
import com.example.kmm.shared.presentation.entity.UiGenre
import com.example.kmm.shared.domain.result.ResultOf
import com.example.kmm.shared.domain.usecase.GetGenresUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SettingsUiState {
    object Loading : SettingsUiState()
    data class Success(val genres: List<UiGenre>) : SettingsUiState()
    data class Error(val message: String) : SettingsUiState()
}

class SettingsViewModel(
    private val getGenresUseCase: GetGenresUseCase,
    private val appPreferencesUseCase: AppPreferencesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState.Loading)
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    val selectedGenres: Flow<List<Int>> = appPreferencesUseCase.selectedGenres
    val isDarkTheme = appPreferencesUseCase.isDarkTheme

    fun loadGenres() {
        viewModelScope.launch {
            _uiState.value = SettingsUiState.Loading

            val result = getGenresUseCase()
            _uiState.value = if (result.isSuccess()) {
                val genres = (result as ResultOf.Success<List<UiGenre>>).value
                SettingsUiState.Success(genres)
            } else {
                val errorMessage = (result as ResultOf.Failure<String>).error
                SettingsUiState.Error(errorMessage)
            }
        }
    }

    fun retryLoadGenres() {
        loadGenres()
    }

    fun toggleGenre(genreId: Int) {
        viewModelScope.launch {
            appPreferencesUseCase.toggleGenre(genreId)
        }
    }

    fun toggleTheme(isDark: Boolean) {
        viewModelScope.launch {
            appPreferencesUseCase.setDarkTheme(isDark)
        }
    }
}