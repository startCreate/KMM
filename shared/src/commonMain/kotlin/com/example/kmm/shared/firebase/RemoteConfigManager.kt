package com.example.kmm.shared.firebase

import kotlinx.coroutines.flow.Flow

expect class RemoteConfigManager {
    suspend fun fetchAndActivate(): Boolean
    
    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean
    fun getBooleanAsFlow(key: String, defaultValue: Boolean = false): Flow<Boolean>
    
    fun setDefaults(defaults: Map<String, Any>)
}

expect fun createRemoteConfigManager(): RemoteConfigManager
