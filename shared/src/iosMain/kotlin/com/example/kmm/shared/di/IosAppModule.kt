package com.example.kmm.shared.di

import com.example.kmm.shared.iosDataStoreModule
import org.koin.dsl.module

val iosAppModule = module {
    includes(sharedModule, firebaseModule, iosDataStoreModule)
}
