package com.example.kmm.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kmm.shared.ui.components.ErrorMessage
import com.example.kmm.shared.ui.components.GenreSelectionGrid
import com.example.kmm.shared.ui.components.LoadingIndicator
import com.example.kmm.shared.ui.viewmodel.SettingsUiState
import com.example.kmm.shared.ui.viewmodel.SettingsViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onGenresUpdated: () -> Unit,
    viewModel: SettingsViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(Unit) {
        viewModel.loadGenres()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Genre Selection",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Choose the game genres you're interested in",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            when (val state = uiState) {
                is SettingsUiState.Loading -> {
                    LoadingIndicator()
                }
                is SettingsUiState.Error -> {
                    ErrorMessage(
                        message = state.message,
                        onRetry = { viewModel.retryLoadGenres() }
                    )
                }
                is SettingsUiState.Success -> {
                    GenreSelectionGrid(
                        genres = state.genres,
                        selectedGenres = viewModel.getSelectedGenres(),
                        onGenreSelected = viewModel::toggleGenre
                    )
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Show save button only when genres are loaded successfully
            if (uiState is SettingsUiState.Success) {
                val selectedGenres = viewModel.getSelectedGenres()
                
                Button(
                    onClick = {
                        viewModel.savePreferences()
                        onGenresUpdated()
                    },
                    enabled = selectedGenres.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Save",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

