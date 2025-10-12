package com.example.kmm.shared.data.config

import com.example.kmm.shared.firebase.CrashlyticsManager
import com.example.kmm.shared.firebase.RemoteConfigManager

class AppConfigManager(
    private val remoteConfig: RemoteConfigManager,
    private val crashlytics: CrashlyticsManager,
) {

    suspend fun initialize() {
        mapOf(
            REMOTE_DARK_THEME_ENABLED to false
        ).let(remoteConfig::setDefaults)

        try {
            remoteConfig.fetchAndActivate()
        } catch (e: Exception) {
            println("Failed to fetch remote config: ${e.message}")
            crashlytics.logException(e)
        }
    }

    fun isDarkThemeEnabledByDefault(): Boolean =
        remoteConfig.getBoolean(REMOTE_DARK_THEME_ENABLED, true)

    companion object {
        const val REMOTE_DARK_THEME_ENABLED = "dark_theme_enabled"
    }
}
