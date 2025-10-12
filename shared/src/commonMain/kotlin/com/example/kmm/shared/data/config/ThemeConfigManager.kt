package com.example.kmm.shared.data.config

import com.example.kmm.shared.data.local.AppPreferencesManager
import com.example.kmm.shared.firebase.CrashlyticsManager
import kotlinx.coroutines.flow.first

class ThemeConfigManager(
    private val appConfig: AppConfigManager,
    private val preferencesManager: AppPreferencesManager,
    private val crashlytics: CrashlyticsManager
) {

    suspend fun initializeThemeSettings() {
        try {
            appConfig.initialize()
            val isUserSelected = preferencesManager.isThemeUserSelected.first()

            if (!isUserSelected) {
                val defaultDarkTheme = appConfig.isDarkThemeEnabledByDefault()
                preferencesManager.setDarkThemeFromRemoteConfig(defaultDarkTheme)
                crashlytics.log("Set default theme from Remote Config: $defaultDarkTheme")
            }
        } catch (e: Exception) {
            crashlytics.logException(e)
            val isUserSelected = preferencesManager.isThemeUserSelected.first()
            if (!isUserSelected) {
                preferencesManager.setDarkThemeFromRemoteConfig(true)
            }
        }
    }
}
