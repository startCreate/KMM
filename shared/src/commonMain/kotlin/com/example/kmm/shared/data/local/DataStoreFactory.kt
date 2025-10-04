package com.example.kmm.shared.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

expect fun createDataStore(producePath: () -> String): DataStore<Preferences>

internal const val dataStoreFileName = "preferences.preferences_pb"
