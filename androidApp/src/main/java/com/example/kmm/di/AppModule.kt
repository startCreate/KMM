package com.example.kmm.di

import com.example.kmm.data.androidDataModule
import com.example.kmm.shared.di.firebaseModule
import com.example.kmm.shared.di.sharedModule
import org.koin.dsl.module

val appModule = module {
    includes(sharedModule, firebaseModule, androidDataModule)
}
