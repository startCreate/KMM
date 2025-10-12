package com.example.kmm.shared.di

import com.example.kmm.shared.data.config.AppConfigManager
import com.example.kmm.shared.data.config.ThemeConfigManager
import com.example.kmm.shared.firebase.CrashlyticsManager
import com.example.kmm.shared.firebase.RemoteConfigManager
import com.example.kmm.shared.firebase.createCrashlyticsManager
import com.example.kmm.shared.firebase.createRemoteConfigManager
import org.koin.dsl.module

val firebaseModule = module {
    single<CrashlyticsManager> { createCrashlyticsManager() }
    single<RemoteConfigManager> { createRemoteConfigManager() }
    single<AppConfigManager> { AppConfigManager(get(), get()) }
    single<ThemeConfigManager> { ThemeConfigManager(get(), get(), get()) }
}
