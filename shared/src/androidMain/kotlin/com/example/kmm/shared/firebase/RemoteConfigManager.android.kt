package com.example.kmm.shared.firebase

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlinx.coroutines.tasks.await

actual class RemoteConfigManager(private val remoteConfig: FirebaseRemoteConfig) {
    actual suspend fun fetchAndActivate(): Boolean = remoteConfig.fetchAndActivate().await()

    actual fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        remoteConfig.getBoolean(key)

    actual fun setDefaults(defaults: Map<String, Any>) {
        remoteConfig.setDefaultsAsync(defaults)
    }
}

actual fun createRemoteConfigManager(): RemoteConfigManager =
    RemoteConfigManager(FirebaseRemoteConfig.getInstance())
