package com.example.kmm.shared.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kmm.shared.data.api.ApiConfig.PAGE_SIZE
import com.example.kmm.shared.domain.usecase.AppPreferencesUseCase
import com.example.kmm.shared.domain.usecase.GetGamesByGenresParams
import com.example.kmm.shared.domain.usecase.GetGamesByGenresUseCase
import com.example.kmm.shared.domain.usecase.RefreshGamesByGenresParams
import com.example.kmm.shared.domain.usecase.RefreshGamesByGenresUseCase
import com.example.kmm.shared.presentation.entity.UiGame
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class GamesListUiState {
    data class Loading(val isRefreshActive: Boolean = false) : GamesListUiState()
    data class Success(
        val games: List<UiGame>,
        val isLoadingMore: Boolean = false,
        val hasMorePages: Boolean = true,
        val currentPage: Int = 1
    ) : GamesListUiState()

    data class Error(val message: String) : GamesListUiState()
}

class GamesListViewModel(
    private val getGamesByGenresUseCase: GetGamesByGenresUseCase,
    private val refreshGamesByGenresUseCase: RefreshGamesByGenresUseCase,
    private val appPreferencesUseCase: AppPreferencesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<GamesListUiState>(GamesListUiState.Loading())
    val uiState: StateFlow<GamesListUiState> = _uiState.asStateFlow()

    private var currentPage = 1
    private var isLoadingMore = false
    private var isLoadingInitial = false

    init {
        viewModelScope.launch {
            appPreferencesUseCase.selectedGenres.collect { genres ->
                loadGamesForGenres(genres)
            }
        }
    }

    private fun loadGamesForGenres(genres: List<Int>) {
        if (isLoadingInitial) return

        viewModelScope.launch {
            isLoadingInitial = true
            _uiState.value = GamesListUiState.Loading()
            currentPage = 1
            val params = GetGamesByGenresParams(genres, page = currentPage)
            getGamesByGenresUseCase.invoke(params).collect { result ->
                result.fold(
                    onSuccess = { games ->
                        _uiState.value = GamesListUiState.Success(
                            games = games,
                            hasMorePages = games.size >= PAGE_SIZE
                        )
                    },
                    onFailure = { error ->
                        _uiState.value = GamesListUiState.Error(error.message ?: "Unknown error")
                    }
                )
            }
            isLoadingInitial = false
        }
    }

    fun loadMoreGames() {
        val currentState = _uiState.value
        if (isLoadingMore || currentState !is GamesListUiState.Success || !currentState.hasMorePages) return

        isLoadingMore = true
        currentPage++

        _uiState.update { state ->
            if (state is GamesListUiState.Success) {
                state.copy(isLoadingMore = true)
            } else state
        }

        viewModelScope.launch {
            try {
                val selectedGenres = appPreferencesUseCase.selectedGenres.first()
                val params = GetGamesByGenresParams(selectedGenres, page = currentPage)
                getGamesByGenresUseCase.invoke(params).collect { result ->
                    result.fold(
                        onSuccess = { games ->
                            _uiState.update { state ->
                                if (state is GamesListUiState.Success) {
                                    state.copy(
                                        games = state.games + games,
                                        isLoadingMore = false,
                                        hasMorePages = games.size >= PAGE_SIZE
                                    )
                                } else state
                            }
                        },
                        onFailure = { error ->
                            _uiState.update { state ->
                                if (state is GamesListUiState.Success) {
                                    state.copy(isLoadingMore = false)
                                } else GamesListUiState.Error(error.message ?: "Unknown error")
                            }
                        }
                    )
                }
            } finally {
                isLoadingMore = false
            }
        }
    }

    fun refreshGames() {
        viewModelScope.launch {
            val genres = appPreferencesUseCase.selectedGenres.first()
            currentPage = 1
            _uiState.value = GamesListUiState.Loading(isRefreshActive = true)
            val params = RefreshGamesByGenresParams(genres, page = 1)
            val result = refreshGamesByGenresUseCase.invoke(params)
            result.fold(
                onSuccess = { games ->
                    _uiState.value = GamesListUiState.Success(
                        games = games,
                        hasMorePages = games.size >= PAGE_SIZE
                    )
                },
                onFailure = { exception ->
                    _uiState.value = GamesListUiState.Error(exception.message ?: "Unknown error")
                }
            )
        }
    }

    fun retryLoadGames() {
        val currentState = _uiState.value
        if (currentState is GamesListUiState.Error) {
            viewModelScope.launch {
                val genres = appPreferencesUseCase.selectedGenres.first()
                loadGamesForGenres(genres)
            }
        }
    }
}