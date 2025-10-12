package com.example.kmm.shared.firebase

import com.google.firebase.crashlytics.FirebaseCrashlytics

actual class CrashlyticsManager(private val crashlytics: FirebaseCrashlytics) {

    actual fun log(message: String) {
        crashlytics.log(message)
    }
    
    actual fun logException(throwable: Throwable) {
        crashlytics.recordException(throwable)
    }
}

actual fun createCrashlyticsManager(): CrashlyticsManager =
    CrashlyticsManager(FirebaseCrashlytics.getInstance())
