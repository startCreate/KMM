package com.example.kmm.shared.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kmm.shared.domain.result.ResultOf
import com.example.kmm.shared.domain.usecase.GetGameDetailsUseCase
import com.example.kmm.shared.presentation.entity.UiGame
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class GameDetailsUiState {
    object Loading : GameDetailsUiState()
    data class Success(val game: UiGame) : GameDetailsUiState()
    data class Error(val message: String) : GameDetailsUiState()
}

class GameDetailsViewModel(
    private val getGameDetailsUseCase: GetGameDetailsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<GameDetailsUiState>(GameDetailsUiState.Loading)
    val uiState: StateFlow<GameDetailsUiState> = _uiState.asStateFlow()

    fun loadGameDetails(gameId: Int) {
        viewModelScope.launch {
            _uiState.value = GameDetailsUiState.Loading

            val result = getGameDetailsUseCase(gameId)
            _uiState.value = if (result.isSuccess()) {
                val game = (result as ResultOf.Success<UiGame>).value
                GameDetailsUiState.Success(game)
            } else {
                val errorMessage = (result as ResultOf.Failure<String>).error
                GameDetailsUiState.Error(errorMessage)
            }
        }
    }

    fun retryLoadGameDetails(gameId: Int) {
        loadGameDetails(gameId)
    }
}