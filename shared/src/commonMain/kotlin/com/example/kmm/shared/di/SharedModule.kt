package com.example.kmm.shared.di

import com.example.kmm.shared.data.api.RawgApiService
import com.example.kmm.shared.data.local.GenrePreferences
import com.example.kmm.shared.data.repository.GameRepositoryImpl
import com.example.kmm.shared.domain.repository.GameRepository
import com.example.kmm.shared.domain.usecase.GetGameDetailsUseCase
import com.example.kmm.shared.domain.usecase.GetGamesByGenresUseCase
import com.example.kmm.shared.domain.usecase.GetGenresUseCase
import com.example.kmm.shared.ui.viewmodel.GameDetailsViewModel
import com.example.kmm.shared.ui.viewmodel.GamesListViewModel
import com.example.kmm.shared.ui.viewmodel.OnboardingViewModel
import com.example.kmm.shared.ui.viewmodel.SettingsViewModel
import org.koin.dsl.module

val sharedModule = module {
    single { RawgApiService() }
    single { GenrePreferences() }
    
    single<GameRepository> { GameRepositoryImpl(get()) }
    
    single { GetGenresUseCase(get()) }
    single { GetGamesByGenresUseCase(get()) }
    single { GetGameDetailsUseCase(get()) }
    
    single { OnboardingViewModel(get(), get()) }
    single { GamesListViewModel(get(), get()) }
    single { GameDetailsViewModel(get()) }
    single { SettingsViewModel(get(), get()) }
}