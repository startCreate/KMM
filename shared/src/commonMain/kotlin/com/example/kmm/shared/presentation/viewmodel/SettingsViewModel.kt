package com.example.kmm.shared.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kmm.shared.domain.usecase.GetGenresUseCase
import com.example.kmm.shared.domain.usecase.GetSelectedGenresUseCase
import com.example.kmm.shared.domain.usecase.GetThemeUseCase
import com.example.kmm.shared.domain.usecase.SetThemeUseCase
import com.example.kmm.shared.domain.usecase.ToggleGenreUseCase
import com.example.kmm.shared.presentation.entity.UiGenre
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class SettingsUiState {
    object Loading : SettingsUiState()

    data class Success(
        val genres: List<UiGenre>,
        val selectedGenres: List<Int>,
        val isDarkTheme: Boolean
    ) : SettingsUiState()

    data class Error(val message: String?) : SettingsUiState()
}

class SettingsViewModel(
    private val getGenresUseCase: GetGenresUseCase,
    private val toggleGenreUseCase: ToggleGenreUseCase,
    private val setThemeUseCase: SetThemeUseCase,
    private val getThemeUseCase: GetThemeUseCase,
    private val getSelectedGenresUseCase: GetSelectedGenresUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState.Loading)
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getSelectedGenresUseCase.invoke().collect { selectedGenres ->
                _uiState.update { currentState ->
                    if (currentState is SettingsUiState.Success) {
                        currentState.copy(selectedGenres = selectedGenres)
                    } else {
                        currentState
                    }
                }
            }
        }

        viewModelScope.launch {
            getThemeUseCase.invoke().collect { isDarkTheme ->
                _uiState.update { currentState ->
                    if (currentState is SettingsUiState.Success) {
                        currentState.copy(isDarkTheme = isDarkTheme)
                    } else {
                        currentState
                    }
                }
            }
        }
    }

    fun loadGenres() {
        viewModelScope.launch {
            _uiState.update { SettingsUiState.Loading }

            val result = getGenresUseCase.invoke()
            result.fold(
                onSuccess = { genres ->
                    val selectedGenres = getSelectedGenresUseCase.invoke().first()
                    val isDarkTheme = getThemeUseCase.invoke().first()

                    _uiState.update {
                        SettingsUiState.Success(
                            genres = genres,
                            selectedGenres = selectedGenres,
                            isDarkTheme = isDarkTheme
                        )
                    }
                },
                onFailure = { exception ->
                    _uiState.update { SettingsUiState.Error(exception.message) }
                }
            )
        }
    }

    fun retryLoadGenres() {
        loadGenres()
    }

    fun toggleGenre(genreId: Int) {
        viewModelScope.launch {
            toggleGenreUseCase.invoke(genreId)
        }
    }

    fun toggleTheme(isDark: Boolean) {
        viewModelScope.launch {
            setThemeUseCase.invoke(isDark)
        }
    }
}