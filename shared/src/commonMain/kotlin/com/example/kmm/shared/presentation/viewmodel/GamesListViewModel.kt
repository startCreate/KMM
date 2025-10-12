package com.example.kmm.shared.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

const val PAGE_SIZE = 10

class GamesListViewModel(
    private val getGamesByGenresUseCase: GetGamesByGenresUseCase,
    private val refreshGamesByGenresUseCase: RefreshGamesByGenresUseCase,
    private val appPreferencesUseCase: AppPreferencesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<GamesListUiState>(GamesListUiState.Loading())
    val uiState: StateFlow<GamesListUiState> = _uiState.asStateFlow()

    private val _allGames = MutableStateFlow<List<UiGame>>(emptyList())
    private val _currentPage = MutableStateFlow(1)
    private val _hasMorePages = MutableStateFlow(true)

    fun loadGames() {
        viewModelScope.launch {
            appPreferencesUseCase.selectedGenres.collect { genres ->
                loadGamesForGenres(genres)
            }
        }
    }

    private suspend fun loadGamesForGenres(genres: List<Int>) {
        _uiState.value = GamesListUiState.Loading()
        _allGames.value = emptyList()
        _currentPage.value = 1
        _hasMorePages.value = true

        val params = GetGamesByGenresParams(genres, page = 1)

        val result = getGamesByGenresUseCase.invoke(params)
        result.fold(
            onSuccess = { games ->
                _allGames.value = games
                _hasMorePages.value = games.size >= PAGE_SIZE
                _uiState.value = GamesListUiState.Success(
                    games = games,
                    isLoadingMore = false,
                    hasMorePages = _hasMorePages.value,
                    currentPage = 1
                )
            },
            onFailure = { exception ->
                _uiState.value = GamesListUiState.Error(exception.message ?: "Unknown error")
            }
        )
    }

    fun loadMoreGames() {
        val currentState = _uiState.value
        if (currentState is GamesListUiState.Success &&
            !currentState.isLoadingMore &&
            currentState.hasMorePages
        ) {

            viewModelScope.launch {
                val nextPage = _currentPage.value + 1

                _uiState.value = currentState.copy(isLoadingMore = true)

                val selectedGenres = appPreferencesUseCase.selectedGenres.first()
                val params = GetGamesByGenresParams(selectedGenres, page = nextPage)

                val result = getGamesByGenresUseCase.invoke(params)
                result.fold(
                    onSuccess = { newGames ->
                        val allGames = _allGames.value + newGames
                        _allGames.value = allGames
                        _currentPage.value = nextPage
                        _hasMorePages.value = newGames.size >= PAGE_SIZE

                        _uiState.value = GamesListUiState.Success(
                            games = allGames,
                            isLoadingMore = false,
                            hasMorePages = _hasMorePages.value,
                            currentPage = nextPage
                        )
                    },
                    onFailure = { _ ->
                        _uiState.value = currentState.copy(isLoadingMore = false)
                    }
                )
            }
        }
    }

    fun retryLoadGames() {
        loadGames()
    }

    fun refreshGames() {
        viewModelScope.launch {
            appPreferencesUseCase.selectedGenres.collect { genres ->

                _uiState.value = GamesListUiState.Loading(isRefreshActive = true)
                _allGames.value = emptyList()
                _currentPage.value = 1
                _hasMorePages.value = true

                val params = RefreshGamesByGenresParams(genres, page = 1)

                val result = refreshGamesByGenresUseCase.invoke(params)
                result.fold(
                    onSuccess = { games ->
                        _allGames.value = games
                        _hasMorePages.value = games.size >= PAGE_SIZE
                        _uiState.value = GamesListUiState.Success(
                            games = games,
                            isLoadingMore = false,
                            hasMorePages = _hasMorePages.value,
                            currentPage = 1
                        )
                    },
                    onFailure = { exception ->
                        _uiState.value =
                            GamesListUiState.Error(exception.message ?: "Unknown error")
                    }
                )
            }
        }
    }
}