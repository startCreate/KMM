package com.example.kmm.shared.firebase

expect class RemoteConfigManager {
    suspend fun fetchAndActivate(): Boolean

    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean

    fun setDefaults(defaults: Map<String, Any>)
}

expect fun createRemoteConfigManager(): RemoteConfigManager
