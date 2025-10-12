package com.example.kmm.shared.firebase


// iOS implementation of CrashlyticsManager, currently just logs to the console.
actual class CrashlyticsManager {
    actual fun log(message: String) {
        println("Crashlytics Log: $message")
    }
    
    actual fun logException(throwable: Throwable) {
        println("Crashlytics Exception: ${throwable.message}")
    }
}

actual fun createCrashlyticsManager(): CrashlyticsManager = CrashlyticsManager()
