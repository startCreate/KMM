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

sealed class OnboardingUiState {
    object Loading : OnboardingUiState()
    data class Success(val genres: List<UiGenre>) : OnboardingUiState()
    data class Error(val message: String) : OnboardingUiState()
}

class OnboardingViewModel(
    private val getGenresUseCase: GetGenresUseCase,
    private val genrePreferences: GenrePreferences
) {
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    
    private val _uiState = MutableStateFlow<OnboardingUiState>(OnboardingUiState.Loading)
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()
    
    private val _selectedGenres = MutableStateFlow<List<Int>>(emptyList())
    val selectedGenres: StateFlow<List<Int>> = _selectedGenres.asStateFlow()
    
    init {
        loadGenres()
        _selectedGenres.value = genrePreferences.getSelectedGenres()
    }
    
    fun loadGenres() {
        coroutineScope.launch {
            _uiState.value = OnboardingUiState.Loading
            
            val result = getGenresUseCase()
            _uiState.value = if (result.isSuccess()) {
                val genres = (result as ResultOf.Success<List<UiGenre>>).value
                OnboardingUiState.Success(genres)
            } else {
                val errorMessage = (result as ResultOf.Failure<String>).error
                OnboardingUiState.Error(errorMessage)
            }
        }
    }
    
    fun retryLoadGenres() {
        loadGenres()
    }
    
    fun getSelectedGenres(): List<Int> {
        return _selectedGenres.value
    }
    
    fun toggleGenre(genreId: Int) {
        val currentSelected = _selectedGenres.value.toMutableList()
        if (currentSelected.contains(genreId)) {
            currentSelected.remove(genreId)
        } else {
            currentSelected.add(genreId)
        }
        _selectedGenres.value = currentSelected
        genrePreferences.setSelectedGenres(currentSelected)
    }
    
    fun isGenreSelected(): Boolean {
        return _selectedGenres.value.isNotEmpty()
    }
    
    fun cleanup() {
        coroutineScope.cancel()
    }
}