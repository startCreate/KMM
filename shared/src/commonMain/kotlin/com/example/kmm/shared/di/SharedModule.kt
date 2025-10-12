package com.example.kmm.shared.di

import com.example.kmm.shared.data.api.ApiService
import com.example.kmm.shared.data.api.HttpClientFactory
import com.example.kmm.shared.data.local.AppPreferencesManager
import com.example.kmm.shared.data.local.database.GamesDatabase
import com.example.kmm.shared.data.repository.GameRepositoryImpl
import com.example.kmm.shared.domain.repository.GameRepository
import com.example.kmm.shared.domain.usecase.AppPreferencesUseCase
import com.example.kmm.shared.domain.usecase.GetGameDetailsUseCase
import com.example.kmm.shared.domain.usecase.GetGamesByGenresUseCase
import com.example.kmm.shared.domain.usecase.GetGenresUseCase
import com.example.kmm.shared.domain.usecase.RefreshGamesByGenresUseCase
import com.example.kmm.shared.presentation.viewmodel.GameDetailsViewModel
import com.example.kmm.shared.presentation.viewmodel.GamesListViewModel
import com.example.kmm.shared.presentation.viewmodel.OnboardingViewModel
import com.example.kmm.shared.presentation.viewmodel.SettingsViewModel
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val sharedModule = module {
    single { HttpClientFactory.create() }

    single { ApiService(get<HttpClient>()) }

    single { AppPreferencesManager(get()) }
    single { AppPreferencesUseCase(get()) }
    single<GameRepository> { GameRepositoryImpl(get(), get<GamesDatabase>(), get()) }

    single { GetGenresUseCase(get()) }
    single { GetGamesByGenresUseCase(get()) }
    single { GetGameDetailsUseCase(get()) }
    single { RefreshGamesByGenresUseCase(get()) }

    viewModel { OnboardingViewModel(get<GetGenresUseCase>(), get()) }
    viewModel {
        GamesListViewModel(
            get<GetGamesByGenresUseCase>(),
            get<RefreshGamesByGenresUseCase>(),
            get<AppPreferencesUseCase>()
        )
    }
    viewModel { GameDetailsViewModel(get<GetGameDetailsUseCase>()) }
    viewModel { SettingsViewModel(get<GetGenresUseCase>(), get()) }
}
