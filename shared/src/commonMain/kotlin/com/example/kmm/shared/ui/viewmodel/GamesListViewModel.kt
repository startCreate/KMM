package com.example.kmm.shared.ui.viewmodel

import com.example.kmm.shared.data.local.GenrePreferences
import com.example.kmm.shared.domain.entity.UiGame
import com.example.kmm.shared.domain.result.ResultOf
import com.example.kmm.shared.domain.usecase.GetGamesByGenresParams
import com.example.kmm.shared.domain.usecase.GetGamesByGenresUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class GamesListUiState {
    object Loading : GamesListUiState()
    data class Success(val games: List<UiGame>) : GamesListUiState()
    data class Error(val message: String) : GamesListUiState()
}

class GamesListViewModel(
    private val getGamesByGenresUseCase: GetGamesByGenresUseCase,
    private val genrePreferences: GenrePreferences
) {
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _uiState = MutableStateFlow<GamesListUiState>(GamesListUiState.Loading)
    val uiState: StateFlow<GamesListUiState> = _uiState.asStateFlow()

    fun loadGames() {
        coroutineScope.launch {
            _uiState.value = GamesListUiState.Loading

            val selectedGenres = genrePreferences.getSelectedGenres()
            val params = GetGamesByGenresParams(selectedGenres)
            val result = getGamesByGenresUseCase(params)

            _uiState.value = if (result.isSuccess()) {
                val games = (result as ResultOf.Success<List<UiGame>>).value
                GamesListUiState.Success(games)
            } else {
                val errorMessage = (result as ResultOf.Failure<String>).error
                GamesListUiState.Error(errorMessage)
            }
        }
    }

    fun retryLoadGames() {
        loadGames()
    }
    
    fun cleanup() {
        coroutineScope.cancel()
    }
}