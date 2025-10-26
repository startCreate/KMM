package com.example.kmm.shared.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.kmm.shared.generated.resources.Res
import com.example.kmm.shared.generated.resources.common_settings
import com.example.kmm.shared.generated.resources.games_no_games
import com.example.kmm.shared.generated.resources.games_released_format
import com.example.kmm.shared.generated.resources.games_title
import com.example.kmm.shared.generated.resources.ic_settings
import com.example.kmm.shared.generated.resources.ic_star
import com.example.kmm.shared.presentation.components.ErrorMessage
import com.example.kmm.shared.presentation.components.shimmer
import com.example.kmm.shared.domain.entity.Game
import com.example.kmm.shared.domain.entity.Genre
import com.example.kmm.shared.domain.entity.Platform
import com.example.kmm.shared.presentation.utils.ScreenType
import com.example.kmm.shared.presentation.utils.rememberResponsiveColumns
import com.example.kmm.shared.presentation.viewmodel.GamesListUiState
import com.example.kmm.shared.presentation.viewmodel.GamesListViewModel
import com.example.kmm.shared.presentation.viewmodel.UserAction
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

private const val ITEMS_BEFORE_LOAD_MORE = 3
private const val SKELETON_ITEMS_COUNT = 6

@Composable
fun GamesListScreen(
    onGameClick: (Int) -> Unit,
    onSettingsClick: () -> Unit,
) {
    val viewModel : GamesListViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyGridState()

    val columns = rememberResponsiveColumns(ScreenType.GameList)

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo }
            .collect { layoutInfo ->
                val totalItems = layoutInfo.totalItemsCount
                val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                if (lastVisibleItemIndex >= totalItems - ITEMS_BEFORE_LOAD_MORE && totalItems > 0) {
                    viewModel.onUserAction(UserAction.LoadMore)
                }
            }
    }
    GameListContent(
        onGameClick = onGameClick,
        onSettingsClick = onSettingsClick,
        uiState = uiState,
        listState = listState,
        columns = columns,
        onRefresh = { viewModel.onUserAction(UserAction.Refresh) },
        onRetryLoadGames = { viewModel.onUserAction(UserAction.Retry) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameListContent(
    onGameClick: (Int) -> Unit,
    onSettingsClick: () -> Unit,
    uiState: GamesListUiState,
    listState: LazyGridState,
    columns: Int,
    onRefresh: () -> Unit,
    onRetryLoadGames: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.games_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.ic_settings),
                            contentDescription = stringResource(Res.string.common_settings)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshActive,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                if (uiState.isLoading) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(SKELETON_ITEMS_COUNT) { game ->
                            GameCardSkeleton()
                        }
                    }
                } else if (!uiState.errorMessage.isNullOrBlank()) {
                    ErrorMessage(
                        onRetry = onRetryLoadGames,
                        message = uiState.errorMessage
                    )
                } else if (uiState.games.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(Res.string.games_no_games),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    ListItems(
                        state = uiState,
                        listState = listState,
                        columns = columns,
                        onGameClick = onGameClick
                    )
                }
            }
        }
    }
}

@Composable
fun ListItems(
    state: GamesListUiState,
    listState: LazyGridState,
    columns: Int,
    onGameClick: (Int) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        state = listState
    ) {
        items(
            items = state.games,
            key = { game -> game.id }
        ) { game ->
            GameCard(
                game = game,
                onClick = { onGameClick(game.id) }
            )
        }

        if (state.isLoadingMore) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
        }
    }
}

@Composable
fun GameCard(
    game: Game,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                var isLoading by remember { mutableStateOf(true) }
                var hasError by remember { mutableStateOf(false) }

                if (isLoading || hasError) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                color = if (hasError) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                            )
                    )
                }

                AsyncImage(
                    model = game.backgroundImage,
                    contentDescription = game.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    onLoading = { isLoading = true },
                    onSuccess = { isLoading = false; hasError = false },
                    onError = { isLoading = false; hasError = true }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = game.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.ic_star),
                            contentDescription = "Rating",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = game.rating.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (game.genres.isNotEmpty()) {
                    Text(
                        text = game.genres.joinToString(" • ") { it.name },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(Res.string.games_released_format, game.released),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun GameCardSkeleton() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        brush = shimmer(),
                        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .background(
                            brush = shimmer(),
                            shape = RoundedCornerShape(4.dp)
                        )
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(
                                    brush = shimmer(),
                                    shape = CircleShape
                                )
                        )
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(16.dp)
                                .background(
                                    brush = shimmer(),
                                    shape = RoundedCornerShape(4.dp)
                                )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .background(
                            brush = shimmer(),
                            shape = RoundedCornerShape(4.dp)
                        )
                )
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(14.dp)
                        .background(
                            brush = shimmer(),
                            shape = RoundedCornerShape(4.dp)
                        )
                )
            }
        }
    }
}

@Preview
@Composable
fun GameListContentPreview() {
    MaterialTheme {
        GameListContent(
            onGameClick = { },
            onSettingsClick = { },
            uiState = GamesListUiState(
                games = listOf(
                    Game(
                        id = 1,
                        name = "The Witcher 3: Wild Hunt",
                        released = "2015-05-19",
                        backgroundImage = "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg",
                        rating = 4.7,
                        ratingTop = 5,
                        ratingsCount = 12345,
                        genres = listOf(
                            Genre(
                                1,
                                "RPG",
                                "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                            ),
                            Genre(
                                2,
                                "Action",
                                "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                            )
                        ),
                        platforms = listOf(
                            Platform(1, "PC"),
                            Platform(2, "PlayStation 4")
                        ),
                        description = "The Witcher 3: Wild Hunt is a story-driven, next-generation open world role-playing game."
                    ),
                    Game(
                        id = 2,
                        name = "Cyberpunk 2077",
                        released = "2020-12-10",
                        backgroundImage = "https://media.rawg.io/media/games/26d/26d4437715bee60138dab4a7c8c59c92.jpg",
                        rating = 4.2,
                        ratingTop = 5,
                        ratingsCount = 9876,
                        genres = listOf(
                            Genre(
                                3,
                                "RPG",
                                "https://media.rawg.io/media/games/26d/26d4437715bee60138dab4a7c8c59c92.jpg"
                            ),
                            Genre(
                                4,
                                "Sci-Fi",
                                "https://media.rawg.io/media/games/26d/26d4437715bee60138dab4a7c8c59c92.jpg"
                            )
                        ),
                        platforms = listOf(
                            Platform(1, "PC"),
                            Platform(2, "PlayStation 4"),
                            Platform(3, "Xbox One")
                        ),
                        description = "Cyberpunk 2077 is an open-world, action-adventure story set in Night City."
                    ),
                    Game(
                        id = 3,
                        name = "Elden Ring",
                        released = "2022-02-25",
                        backgroundImage = "https://media.rawg.io/media/games/5ec/5ecac5cb026ec26a56efcc546364e348.jpg",
                        rating = 4.8,
                        ratingTop = 5,
                        ratingsCount = 15678,
                        genres = listOf(
                            Genre(
                                5,
                                "RPG",
                                "https://media.rawg.io/media/games/5ec/5ecac5cb026ec26a56efcc546364e348.jpg"
                            ),
                            Genre(
                                6,
                                "Souls-like",
                                "https://media.rawg.io/media/games/5ec/5ecac5cb026ec26a56efcc546364e348.jpg"
                            )
                        ),
                        platforms = listOf(
                            Platform(1, "PC"),
                            Platform(2, "PlayStation 4"),
                            Platform(3, "Xbox One"),
                            Platform(4, "PlayStation 5"),
                            Platform(5, "Xbox Series X")
                        ),
                        description = "Elden Ring is a fantasy action-RPG adventure set within a world created by Hidetaka Miyazaki."
                    )
                ),
                isLoadingMore = false,
                hasMorePages = true,
                currentPage = 1
            ),
            listState = rememberLazyGridState(),
            columns = 2,
            onRefresh = { },
            onRetryLoadGames = { }
        )
    }
}
