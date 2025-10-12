package com.example.kmm.shared.firebase

expect class CrashlyticsManager {
    fun log(message: String)
    fun logException(throwable: Throwable)
}

expect fun createCrashlyticsManager(): CrashlyticsManager
