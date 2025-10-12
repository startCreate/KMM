package com.example.kmm.shared.config

import com.example.kmm.shared.firebase.RemoteConfigManager
import kotlinx.coroutines.flow.Flow

class AppConfigManager(
    private val remoteConfig: RemoteConfigManager
) {
    
    suspend fun initialize() {
        remoteConfig.setDefaults(mapOf(
            "dark_theme_enabled" to false
        ))
        
        try {
            remoteConfig.fetchAndActivate()
        } catch (e: Exception) {
            println("Failed to fetch remote config: ${e.message}")
        }
    }
    
    fun isDarkThemeEnabledByDefault(): Boolean {
        return remoteConfig.getBoolean("dark_theme_enabled", true)
    }
    
    fun isDarkThemeEnabledAsFlow(): Flow<Boolean> {
        return remoteConfig.getBooleanAsFlow("dark_theme_enabled", true)
    }
}
