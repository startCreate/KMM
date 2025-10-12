package com.example.kmm.shared.firebase

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

actual class RemoteConfigManager {
    private val remoteConfig = FirebaseRemoteConfig.getInstance()
    
    actual suspend fun fetchAndActivate(): Boolean {
        return remoteConfig.fetchAndActivate().await()
    }
    
    actual fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return remoteConfig.getBoolean(key)
    }
    
    actual fun getBooleanAsFlow(key: String, defaultValue: Boolean): Flow<Boolean> = flow {
        emit(getBoolean(key, defaultValue))
    }
    
    actual fun setDefaults(defaults: Map<String, Any>) {
        remoteConfig.setDefaultsAsync(defaults)
    }
}

actual fun createRemoteConfigManager(): RemoteConfigManager = RemoteConfigManager()
