package com.example.kmm.shared.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kmm.shared.data.api.ApiConfig.PAGE_SIZE
import com.example.kmm.shared.domain.entity.Game
import com.example.kmm.shared.domain.usecase.GetGamesByGenresParams
import com.example.kmm.shared.domain.usecase.GetGamesByGenresUseCase
import com.example.kmm.shared.domain.usecase.GetSelectedGenresUseCase
import com.example.kmm.shared.domain.usecase.RefreshGamesByGenresParams
import com.example.kmm.shared.domain.usecase.RefreshGamesByGenresUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GamesListUiState(
    val isLoading: Boolean = true,
    val games: List<Game> = emptyList(),
    val isLoadingMore: Boolean = false,
    val hasMorePages: Boolean = true,
    val currentPage: Int = 1,
    val isRefreshActive: Boolean = false,
    val errorMessage: String? = null
)

sealed class UserAction {
    object Refresh : UserAction()
    object LoadMore : UserAction()
    object Retry : UserAction()
}

class GamesListViewModel(
    private val getGamesByGenresUseCase: GetGamesByGenresUseCase,
    private val refreshGamesByGenresUseCase: RefreshGamesByGenresUseCase,
    private val getSelectedGenresUseCase: GetSelectedGenresUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<GamesListUiState>(GamesListUiState())
    val uiState: StateFlow<GamesListUiState> = _uiState.asStateFlow()

    private var currentPage = 1
    private var isLoadingMore = false
    private var isLoadingInitial = false

    init {
        viewModelScope.launch {
            getSelectedGenresUseCase.invoke().collect { genres ->
                loadGamesForGenres(genres)
            }
        }
    }

    fun onUserAction(action: UserAction) {
        when (action) {
            is UserAction.Refresh -> refreshGames()
            is UserAction.LoadMore -> loadMoreGames()
            is UserAction.Retry -> retryLoadGames()
        }
    }

    private fun loadGamesForGenres(genres: List<Int>) {
        if (isLoadingInitial) return

        viewModelScope.launch {
            isLoadingInitial = true
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                )
            }
            currentPage = 1
            val params = GetGamesByGenresParams(genres, page = currentPage)
            getGamesByGenresUseCase.invoke(params).collect { result ->
                result.fold(
                    onSuccess = { games ->
                        _uiState.update { currentPage ->
                            currentPage.copy(
                                isLoading = false,
                                games = games,
                                isRefreshActive = false,
                                errorMessage = null,
                                hasMorePages = games.size >= PAGE_SIZE
                            )
                        }
                    },
                    onFailure = { error ->
                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                errorMessage = error.message,
                            )
                        }
                    }
                )
            }
            isLoadingInitial = false
        }
    }

    private fun loadMoreGames() {
        val currentState = _uiState.value
        if (isLoadingMore || currentState.games.isEmpty() || !currentState.hasMorePages) return

        isLoadingMore = true
        currentPage++

        _uiState.update { state ->
            if (state.games.isNotEmpty()) {
                state.copy(isLoadingMore = true)
            } else state
        }

        viewModelScope.launch {
            try {
                val selectedGenres = getSelectedGenresUseCase.invoke().first()
                val params = GetGamesByGenresParams(selectedGenres, page = currentPage)
                getGamesByGenresUseCase.invoke(params).collect { result ->
                    result.fold(
                        onSuccess = { games ->
                            _uiState.update { state ->
                                if (state.games.isNotEmpty()) {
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
                                if (state.games.isNotEmpty()) {
                                    state.copy(isLoadingMore = false)
                                } else state.copy(errorMessage = error.message, isLoading = false)
                            }
                        }
                    )
                }
            } finally {
                isLoadingMore = false
            }
        }
    }

    private fun refreshGames() {
        viewModelScope.launch {
            val genres = getSelectedGenresUseCase.invoke().first()
            currentPage = 1
            _uiState.update { currentState ->
                currentState.copy(isRefreshActive = true)
            }
            val params = RefreshGamesByGenresParams(genres, page = 1)
            val result = refreshGamesByGenresUseCase.invoke(params)
            result.fold(
                onSuccess = { games ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            games = games,
                            isRefreshActive = false,
                            hasMorePages = games.size >= PAGE_SIZE
                        )
                    }
                },
                onFailure = { exception ->
                    _uiState.update { currentState ->
                        currentState.copy(isRefreshActive = false, errorMessage = exception.message)
                    }
                }
            )
        }
    }

    private fun retryLoadGames() {
        viewModelScope.launch {
            val genres = getSelectedGenresUseCase.invoke().first()
            loadGamesForGenres(genres)
        }
    }
}