package com.example.kmm.shared.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext


class AppPreferencesManager(
    private val dataStore: DataStore<Preferences>
) {
    val selectedGenres: Flow<List<Int>> = dataStore.data.map { prefs ->
        prefs[SELECTED_GENRES_KEY]?.mapNotNull { it.toIntOrNull() } ?: emptyList()
    }.flowOn(Dispatchers.IO)

    val isOnboardingCompleted: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[ONBOARDING_COMPLETED_KEY] ?: false
    }.flowOn(Dispatchers.IO)

    val isDarkTheme: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[DARK_THEME_KEY] ?: false
    }.flowOn(Dispatchers.IO)

    val isThemeUserSelected: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[THEME_USER_SELECTED_KEY] ?: false
    }.flowOn(Dispatchers.IO)

    suspend fun setSelectedGenres(genreIds: List<Int>) {
        withContext(Dispatchers.IO) {
            dataStore.edit { prefs ->
                prefs[SELECTED_GENRES_KEY] = genreIds.map { it.toString() }.toSet()
            }
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { prefs ->
                prefs[ONBOARDING_COMPLETED_KEY] = completed
            }
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { prefs ->
                prefs[DARK_THEME_KEY] = isDark
                prefs[THEME_USER_SELECTED_KEY] = true
            }
        }
    }

    suspend fun setDarkThemeFromRemoteConfig(isDark: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { prefs ->
                prefs[DARK_THEME_KEY] = isDark
            }
        }
    }

    companion object {
        private val SELECTED_GENRES_KEY = stringSetPreferencesKey("selected_genres")
        private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed")
        private val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
        private val THEME_USER_SELECTED_KEY = booleanPreferencesKey("theme_user_selected")
    }
}
