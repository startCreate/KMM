package com.example.kmm.shared.di

import com.example.kmm.shared.data.api.ApiConfig
import com.example.kmm.shared.data.api.ApiService
import com.example.kmm.shared.data.local.AppPreferencesManager
import com.example.kmm.shared.data.local.database.GamesDatabase
import com.example.kmm.shared.data.repository.AppPreferencesRepositoryImpl
import com.example.kmm.shared.data.repository.GameRepositoryImpl
import com.example.kmm.shared.domain.repository.AppPreferencesRepository
import com.example.kmm.shared.domain.repository.GameRepository
import com.example.kmm.shared.domain.usecase.GetGameDetailsUseCase
import com.example.kmm.shared.domain.usecase.GetGamesByGenresUseCase
import com.example.kmm.shared.domain.usecase.GetGenresUseCase
import com.example.kmm.shared.domain.usecase.GetOnboardingStatusUseCase
import com.example.kmm.shared.domain.usecase.GetSelectedGenresUseCase
import com.example.kmm.shared.domain.usecase.GetThemeUseCase
import com.example.kmm.shared.domain.usecase.RefreshGamesByGenresUseCase
import com.example.kmm.shared.domain.usecase.SetOnboardingCompletedUseCase
import com.example.kmm.shared.domain.usecase.SetSelectedGenresUseCase
import com.example.kmm.shared.domain.usecase.SetThemeUseCase
import com.example.kmm.shared.domain.usecase.ToggleGenreUseCase
import com.example.kmm.shared.presentation.viewmodel.GameDetailsViewModel
import com.example.kmm.shared.presentation.viewmodel.GamesListViewModel
import com.example.kmm.shared.presentation.viewmodel.OnboardingViewModel
import com.example.kmm.shared.presentation.viewmodel.SettingsViewModel
import com.example.kmm.shared.presentation.viewmodel.SplashViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val sharedModule = module {

    fun createHttpClient(): HttpClient {
        return HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    coerceInputValues = true
                })
            }

            install(DefaultRequest) {
                url(ApiConfig.BASE_URL)
            }
        }
    }

    single { createHttpClient() }

    single { ApiService(get<HttpClient>()) }

    single { AppPreferencesManager(get()) }
    single<AppPreferencesRepository> { AppPreferencesRepositoryImpl(get()) }
    single<GameRepository> { GameRepositoryImpl(get(), get<GamesDatabase>(), get()) }

    single { GetGenresUseCase(get()) }
    single { GetGamesByGenresUseCase(get()) }
    single { GetGameDetailsUseCase(get()) }
    single { RefreshGamesByGenresUseCase(get()) }

    single { GetSelectedGenresUseCase(get()) }
    single { SetSelectedGenresUseCase(get()) }
    single { ToggleGenreUseCase(get()) }
    single { GetOnboardingStatusUseCase(get()) }
    single { SetOnboardingCompletedUseCase(get()) }
    single { GetThemeUseCase(get()) }
    single { SetThemeUseCase(get()) }

    viewModel {
        OnboardingViewModel(
            get<GetGenresUseCase>(),
            get<GetSelectedGenresUseCase>(),
            get<ToggleGenreUseCase>(),
            get<SetOnboardingCompletedUseCase>()
        )
    }
    viewModel {
        GamesListViewModel(
            get<GetGamesByGenresUseCase>(),
            get<RefreshGamesByGenresUseCase>(),
            get<GetSelectedGenresUseCase>()
        )
    }
    viewModel { GameDetailsViewModel(get<GetGameDetailsUseCase>()) }
    viewModel {
        SettingsViewModel(
            get<GetGenresUseCase>(),
            get<ToggleGenreUseCase>(),
            get<SetThemeUseCase>(),
            get<GetThemeUseCase>(),
            get<GetSelectedGenresUseCase>()
        )
    }
    viewModel { SplashViewModel(get<GetOnboardingStatusUseCase>()) }
}
