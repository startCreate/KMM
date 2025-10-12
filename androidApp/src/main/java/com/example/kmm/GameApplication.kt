package com.example.kmm

import android.app.Application
import com.example.kmm.shared.data.config.ThemeConfigManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class GameApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val themeConfigManager: ThemeConfigManager by inject()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@GameApplication)
            modules(com.example.kmm.di.appModule)
        }

        applicationScope.launch {
            themeConfigManager.initializeThemeSettings()
        }
    }

}
