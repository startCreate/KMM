package com.example.kmm.shared.data.local

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GenrePreferences {
    private val _selectedGenres = MutableStateFlow<List<Int>>(emptyList())
    val selectedGenres: StateFlow<List<Int>> = _selectedGenres.asStateFlow()
    
    private val _isOnboardingCompleted = MutableStateFlow(false)
    val isOnboardingCompleted: StateFlow<Boolean> = _isOnboardingCompleted.asStateFlow()
    
    fun setSelectedGenres(genreIds: List<Int>) {
        _selectedGenres.value = genreIds
    }
    
    fun setOnboardingCompleted(completed: Boolean) {
        _isOnboardingCompleted.value = completed
    }
    
    fun getSelectedGenres(): List<Int> = _selectedGenres.value
    
    fun isOnboardingCompleted(): Boolean = _isOnboardingCompleted.value
}
