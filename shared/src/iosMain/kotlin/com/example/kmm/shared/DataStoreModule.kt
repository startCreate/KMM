package com.example.kmm.shared

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.kmm.shared.data.local.createDataStore
import com.example.kmm.shared.data.local.database.DatabaseFactory
import com.example.kmm.shared.data.local.database.GamesDatabase
import com.example.kmm.shared.data.local.database.createDatabase
import org.koin.dsl.module

val iosDataStoreModule = module {
    single<DataStore<Preferences>> { createDataStore() }
    single<DatabaseFactory> { DatabaseFactory() }
    single<GamesDatabase> { createDatabase(get<DatabaseFactory>()) }
    single { get<GamesDatabase>().gamesQueries }
}
