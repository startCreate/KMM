package com.example.kmm.shared.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kmm.shared.generated.resources.Res
import com.example.kmm.shared.generated.resources.common_back
import com.example.kmm.shared.generated.resources.ic_arrow_back
import com.example.kmm.shared.generated.resources.settings_genres_subtitle
import com.example.kmm.shared.generated.resources.settings_manage_genres
import com.example.kmm.shared.generated.resources.settings_save_changes
import com.example.kmm.shared.generated.resources.settings_select_genres
import com.example.kmm.shared.generated.resources.settings_title
import com.example.kmm.shared.presentation.components.ErrorMessage
import com.example.kmm.shared.presentation.components.GenreSelectionGrid
import com.example.kmm.shared.presentation.components.GenreSelectionGridSkeleton
import com.example.kmm.shared.presentation.components.ThemeToggleSection
import com.example.kmm.shared.presentation.entity.UiGenre
import com.example.kmm.shared.presentation.utils.ScreenType
import com.example.kmm.shared.presentation.utils.rememberResponsiveColumns
import com.example.kmm.shared.presentation.viewmodel.SettingsUiState
import com.example.kmm.shared.presentation.viewmodel.SettingsViewModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.koinInject

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit, viewModel: SettingsViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()

    val columns = rememberResponsiveColumns(ScreenType.Settings)

    LaunchedEffect(Unit) {
        viewModel.loadGenres()
    }
    SettingsContent(
        onBackClick = onBackClick,
        uiState = uiState,
        columns = columns,
        toggleTheme = viewModel::toggleTheme,
        onRetry = { viewModel.retryLoadGenres() },
        onGenreSelected = viewModel::toggleGenre
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    onBackClick: () -> Unit,
    uiState: SettingsUiState,
    columns: Int,
    toggleTheme: (Boolean) -> Unit,
    onRetry: () -> Unit,
    onGenreSelected: (Int) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(title = {
                Text(
                    text = stringResource(Res.string.settings_title), fontWeight = FontWeight.Bold
                )
            }, navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.ic_arrow_back),
                        contentDescription = stringResource(Res.string.common_back)
                    )
                }
            })
        }) { paddingValues ->
        Box(
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    ThemeToggleSection(
                        isDarkTheme = when (uiState) {
                            is SettingsUiState.Success -> uiState.isDarkTheme
                            else -> false
                        },
                        onThemeToggle = toggleTheme
                    )
                }
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.settings_manage_genres),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(Res.string.settings_genres_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                    }
                }

                when (val state = uiState) {
                    is SettingsUiState.Loading -> {
                        item {
                            GenreSelectionGridSkeleton(columns = columns)
                        }
                    }

                    is SettingsUiState.Error -> {
                        item {
                            ErrorMessage(
                                message = state.message, onRetry = onRetry
                            )
                        }
                    }

                    is SettingsUiState.Success -> {
                        item {
                            GenreSelectionGrid(
                                genres = state.genres,
                                selectedGenres = state.selectedGenres,
                                onGenreSelected = onGenreSelected,
                                columns = columns
                            )
                        }
                    }
                }
            }

            if (uiState is SettingsUiState.Success) {
                Box(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(100.dp)
                ) {
                    Box(
                        modifier = Modifier.matchParentSize().background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent, MaterialTheme.colorScheme.background
                                )
                            )
                        )
                    )

                    Button(
                        onClick = {
                            onBackClick()
                        },
                        enabled = uiState.selectedGenres.isNotEmpty(),
                        modifier = Modifier.align(Alignment.BottomCenter)
                            .padding(horizontal = 24.dp, vertical = 16.dp).height(56.dp).then(
                                if (uiState.selectedGenres.isEmpty()) Modifier.border(
                                    width = 1.dp,
                                    color = Color.LightGray,
                                    shape = RoundedCornerShape(50)
                                ) else Modifier
                            ).fillMaxWidth(),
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
                            text = if (uiState.selectedGenres.isEmpty()) {
                                stringResource(Res.string.settings_select_genres)
                            } else {
                                stringResource(
                                    Res.string.settings_save_changes
                                )
                            }, fontSize = 18.sp, fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun SettingsContentPreview() {
    MaterialTheme {
        SettingsContent(
            onBackClick = { },
            uiState = SettingsUiState.Success(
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
                ),
                selectedGenres = listOf(1, 3, 5, 7), // Some genres selected
                isDarkTheme = false
            ),
            columns = 3, // Settings screen uses 3 columns
            toggleTheme = { },
            onRetry = { },
            onGenreSelected = { }
        )
    }
}
