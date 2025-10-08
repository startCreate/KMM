package com.example.kmm.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.kmm.shared.data.local.createDataStore
import com.example.kmm.shared.data.local.database.DatabaseFactory
import com.example.kmm.shared.data.local.database.GamesDatabase
import com.example.kmm.shared.data.local.database.createDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidDataModule = module {
    single<DataStore<Preferences>> { createDataStore(androidContext()) }
    single<DatabaseFactory> { DatabaseFactory(androidContext()) }
    single<GamesDatabase> { createDatabase(get<DatabaseFactory>()) }
    single { get<GamesDatabase>().gamesQueries }
}
