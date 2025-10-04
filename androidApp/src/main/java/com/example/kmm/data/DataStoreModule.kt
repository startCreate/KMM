package com.example.kmm.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.kmm.shared.data.local.createDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataStoreModule = module {
    single<DataStore<Preferences>> { createDataStore(androidContext()) }
}
