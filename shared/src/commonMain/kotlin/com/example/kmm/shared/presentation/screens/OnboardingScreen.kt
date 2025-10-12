package com.example.kmm.shared.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kmm.shared.generated.resources.Res
import com.example.kmm.shared.generated.resources.onboarding_choose_genres
import com.example.kmm.shared.generated.resources.onboarding_continue
import com.example.kmm.shared.generated.resources.onboarding_subtitle
import com.example.kmm.shared.generated.resources.onboarding_title
import com.example.kmm.shared.presentation.components.ErrorMessage
import com.example.kmm.shared.presentation.components.EmptyStateContent
import com.example.kmm.shared.presentation.components.GenreSelectionGrid
import com.example.kmm.shared.presentation.components.GenreSelectionGridSkeleton
import com.example.kmm.shared.presentation.entity.UiGenre
import com.example.kmm.shared.presentation.utils.ScreenType
import com.example.kmm.shared.presentation.utils.rememberResponsiveColumns
import com.example.kmm.shared.presentation.viewmodel.OnboardingUiState
import com.example.kmm.shared.presentation.viewmodel.OnboardingViewModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.koinInject

@Composable
fun OnboardingScreen(
    onContinue: () -> Unit,
    viewModel: OnboardingViewModel = koinInject(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedGenres by viewModel.selectedGenres.collectAsState(emptyList())

    LaunchedEffect(Unit) {
        viewModel.loadGenres()
    }

    OnboardingScreenContent(
        uiState,
        selectedGenres,
        {
            viewModel.setOnboardingCompleted()
            onContinue()
        },
        viewModel::retryLoadGenres,
        viewModel::selectGenre
    )
}

@Composable
fun OnboardingScreenContent(
    uiState: OnboardingUiState,
    selectedGenres: List<Int>,
    onContinue: () -> Unit,
    retryLoadGenres: () -> Unit,
    selectGenre: (genreId: Int) -> Unit,
) {
    val columns = rememberResponsiveColumns(ScreenType.Onboarding)
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp, bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(Res.string.onboarding_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(Res.string.onboarding_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
                when (val state = uiState) {
                    is OnboardingUiState.Loading -> {
                        item {
                            GenreSelectionGridSkeleton(columns = columns)
                        }
                    }

                    is OnboardingUiState.Error -> {
                        item {
                            ErrorMessage(
                                message = state.message,
                                onRetry = retryLoadGenres
                            )
                        }
                    }

                    is OnboardingUiState.Success -> {
                        if (state.genres.isEmpty()) {
                            item {
                                EmptyStateContent(
                                    onRetry = retryLoadGenres
                                )
                            }
                        } else {
                            item {
                                GenreSelectionGrid(
                                    genres = state.genres,
                                    selectedGenres = selectedGenres,
                                    onGenreSelected = selectGenre,
                                    columns = columns
                                )
                            }
                        }
                    }
                }
            }

            if (uiState is OnboardingUiState.Success && uiState.genres.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(100.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent, MaterialTheme.colorScheme.background
                                    )
                                )
                            )
                    )

                    Button(
                        onClick = onContinue,
                        enabled = selectedGenres.isNotEmpty(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                            .height(56.dp)
                            .then(
                                if (selectedGenres.isEmpty()) Modifier.border(
                                    width = 1.dp,
                                    color = Color.LightGray,
                                    shape = RoundedCornerShape(50)
                                ) else Modifier
                            )
                            .fillMaxWidth(),

                        shape = RoundedCornerShape(50),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 8.dp, pressedElevation = 12.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                        )
                    ) {
                        Text(
                            text = if (selectedGenres.isEmpty()) {
                                stringResource(Res.string.onboarding_choose_genres)
                            } else {
                                stringResource(
                                    Res.string.onboarding_continue
                                )
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun OnboardingScreenPreview() {
    MaterialTheme {
        OnboardingScreenContent(
            uiState = OnboardingUiState.Success(
                genres = listOf(
                    UiGenre(
                        1,
                        "Action",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    ),
                    UiGenre(
                        2,
                        "Adventure",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    ),
                    UiGenre(
                        3,
                        "RPG",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    ),
                    UiGenre(
                        4,
                        "Strategy",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    ),
                    UiGenre(
                        5,
                        "Simulation",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    ),
                    UiGenre(
                        6,
                        "Sports",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    ),
                    UiGenre(
                        7,
                        "Racing",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    ),
                    UiGenre(
                        8,
                        "Fighting",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    ),
                    UiGenre(
                        9,
                        "Puzzle",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    ),
                    UiGenre(
                        10,
                        "Arcade",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    ),
                    UiGenre(
                        11,
                        "Platformer",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    ),
                    UiGenre(
                        12,
                        "Shooter",
                        "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b25babc.jpg"
                    )
                )
            ),
            selectedGenres = listOf(1, 3, 5), // Some genres selected
            onContinue = { },
            retryLoadGenres = { },
            selectGenre = { }
        )
    }
}


