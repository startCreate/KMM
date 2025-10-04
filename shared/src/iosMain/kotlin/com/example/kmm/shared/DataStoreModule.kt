package com.example.kmm.shared

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.kmm.shared.data.local.createDataStore
import org.koin.dsl.module

val iosDataStoreModule = module {
    single<DataStore<Preferences>> { createDataStore() }
}
