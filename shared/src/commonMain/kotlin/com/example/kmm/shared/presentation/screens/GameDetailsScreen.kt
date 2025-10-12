package com.example.kmm.shared.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.kmm.shared.generated.resources.Res
import com.example.kmm.shared.generated.resources.common_back
import com.example.kmm.shared.generated.resources.game_details_description
import com.example.kmm.shared.generated.resources.game_details_genres
import com.example.kmm.shared.generated.resources.game_details_platforms
import com.example.kmm.shared.generated.resources.game_details_rating
import com.example.kmm.shared.generated.resources.game_details_released_format
import com.example.kmm.shared.generated.resources.game_details_title
import com.example.kmm.shared.generated.resources.ic_arrow_back
import com.example.kmm.shared.presentation.components.ErrorMessage
import com.example.kmm.shared.presentation.components.LoadingIndicator
import com.example.kmm.shared.presentation.entity.UiGame
import com.example.kmm.shared.presentation.entity.UiGenre
import com.example.kmm.shared.presentation.entity.UiPlatform
import com.example.kmm.shared.presentation.viewmodel.GameDetailsUiState
import com.example.kmm.shared.presentation.viewmodel.GameDetailsViewModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailsScreen(
    gameId: Int,
    onBackClick: () -> Unit,
    viewModel: GameDetailsViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(gameId) {
        viewModel.loadGameDetails(gameId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.game_details_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.ic_arrow_back),
                            contentDescription = stringResource(Res.string.common_back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is GameDetailsUiState.Loading -> {
                LoadingIndicator()
            }

            is GameDetailsUiState.Error -> {
                ErrorMessage(
                    message = state.message,
                    onRetry = { viewModel.retryLoadGameDetails(gameId) }
                )
            }

            is GameDetailsUiState.Success -> {
                PullToRefreshBox(
                    isRefreshing = uiState is GameDetailsUiState.Loading,
                    onRefresh = { viewModel.loadGameDetails(gameId) },
                    modifier = Modifier.fillMaxSize().padding(paddingValues)
                ) {
                    GameDetailsContent(game = state.game)
                }
            }
        }
    }
}

@Composable
fun GameDetailsContent(
    game: UiGame,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        AsyncImage(
            model = game.backgroundImage,
            contentDescription = game.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = game.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(Res.string.game_details_released_format, game.released),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(Res.string.game_details_rating),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = game.rating.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (game.genres.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.game_details_genres),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = game.genres.joinToString(", ") { it.name },
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        game.platforms.let { platforms ->
            if (platforms.isNotEmpty()) {
                Text(
                    text = stringResource(Res.string.game_details_platforms),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = platforms.joinToString(", ") { it.name },
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        Text(
            text = stringResource(Res.string.game_details_description),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = game.description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Justify
        )
    }
}

@Preview
@Composable
fun PreviewScreen() {
    MaterialTheme {
        GameDetailsContent(
            game = UiGame(
                id = 1,
                name = "The Witcher 3: Wild Hunt",
                released = "2015-05-19",
                backgroundImage = "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg",
                rating = 4.7,
                ratingTop = 5,
                ratingsCount = 12345,
                genres = listOf(
                    UiGenre(
                        1,
                        "RPG",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    ),
                    UiGenre(
                        2,
                        "Action",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    ),
                    UiGenre(
                        3,
                        "Adventure",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    )
                ),
                platforms = listOf(
                    UiPlatform(1, "PC"),
                    UiPlatform(2, "PlayStation 4"),
                    UiPlatform(3, "Xbox One"),
                    UiPlatform(4, "Nintendo Switch")
                ),
                description = "The Witcher 3: Wild Hunt is a story-driven, next-generation open world role-playing game set in a fantasy universe full of meaningful choices and impactful consequences."
            )
        )
    }
}
