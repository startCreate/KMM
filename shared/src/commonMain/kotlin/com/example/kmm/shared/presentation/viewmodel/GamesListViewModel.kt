package com.example.kmm.shared.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kmm.shared.data.local.AppPreferencesManager
import com.example.kmm.shared.domain.result.ResultOf
import com.example.kmm.shared.domain.usecase.GetGamesByGenresParams
import com.example.kmm.shared.domain.usecase.GetGamesByGenresUseCase
import com.example.kmm.shared.presentation.entity.UiGame
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed class GamesListUiState {
    object Loading : GamesListUiState()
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
    private val preferencesManager: AppPreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<GamesListUiState>(GamesListUiState.Loading)
    val uiState: StateFlow<GamesListUiState> = _uiState.asStateFlow()

    private val _allGames = MutableStateFlow<List<UiGame>>(emptyList())
    private val _currentPage = MutableStateFlow(1)
    private val _hasMorePages = MutableStateFlow(true)

    fun loadGames() {
        viewModelScope.launch {
            preferencesManager.selectedGenres.collect { genres ->
                loadGamesForGenres(genres)
            }
        }
    }

    private suspend fun loadGamesForGenres(genres: List<Int>) {
        _uiState.value = GamesListUiState.Loading
        _allGames.value = emptyList()
        _currentPage.value = 1
        _hasMorePages.value = true

        val params = GetGamesByGenresParams(genres, page = 1)
        val result = getGamesByGenresUseCase(params)

        _uiState.value = if (result.isSuccess()) {
            val games = (result as ResultOf.Success<List<UiGame>>).value
            _allGames.value = games
            _hasMorePages.value = games.size >= PAGE_SIZE
            GamesListUiState.Success(
                games = games,
                isLoadingMore = false,
                hasMorePages = _hasMorePages.value,
                currentPage = 1
            )
        } else {
            val errorMessage = (result as ResultOf.Failure<String>).error
            GamesListUiState.Error(errorMessage)
        }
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

                val selectedGenres = preferencesManager.selectedGenres.first()
                val params = GetGamesByGenresParams(selectedGenres, page = nextPage)
                val result = getGamesByGenresUseCase(params)

                if (result.isSuccess()) {
                    val newGames = (result as ResultOf.Success<List<UiGame>>).value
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
                } else {
                    _uiState.value = currentState.copy(isLoadingMore = false)
                }
            }
        }
    }

    fun retryLoadGames() {
        loadGames()
    }
}