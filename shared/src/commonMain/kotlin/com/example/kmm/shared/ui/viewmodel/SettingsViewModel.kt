package com.example.kmm.shared.ui.viewmodel

import com.example.kmm.shared.data.local.GenrePreferences
import com.example.kmm.shared.domain.entity.UiGenre
import com.example.kmm.shared.domain.result.ResultOf
import com.example.kmm.shared.domain.usecase.GetGenresUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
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
    private val genrePreferences: GenrePreferences
) {
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    
    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState.Loading)
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    fun loadGenres() {
        coroutineScope.launch {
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
    
    fun getSelectedGenres(): List<Int> {
        return genrePreferences.getSelectedGenres()
    }
    
    fun toggleGenre(genreId: Int) {
        val currentSelected = genrePreferences.getSelectedGenres().toMutableList()
        if (currentSelected.contains(genreId)) {
            currentSelected.remove(genreId)
        } else {
            currentSelected.add(genreId)
        }
        genrePreferences.setSelectedGenres(currentSelected)
    }
    
    fun savePreferences() {
        // Preferences already saved in toggleGenre
    }
    
    fun cleanup() {
        coroutineScope.cancel()
    }
}