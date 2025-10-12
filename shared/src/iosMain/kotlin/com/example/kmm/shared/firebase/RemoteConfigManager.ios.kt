package com.example.kmm.shared.firebase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

// iOS placeholder implementation (Firebase iOS SDK not integrated yet)
actual class RemoteConfigManager {
    actual suspend fun fetchAndActivate(): Boolean {
        return true
    }
    
    actual fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return defaultValue
    }
    
    actual fun getBooleanAsFlow(key: String, defaultValue: Boolean): Flow<Boolean> = flow {
        emit(getBoolean(key, defaultValue))
    }
    
    actual fun setDefaults(defaults: Map<String, Any>) {
        println("Setting defaults: $defaults")
    }
}

actual fun createRemoteConfigManager(): RemoteConfigManager = RemoteConfigManager()
