package com.example.kmm.shared.data.local.database

import app.cash.sqldelight.db.SqlDriver

expect class DatabaseFactory {
    fun createDriver(): SqlDriver
}

fun createDatabase(databaseFactory: DatabaseFactory): GamesDatabase {
    val driver = databaseFactory.createDriver()
    return GamesDatabase(driver)
}
