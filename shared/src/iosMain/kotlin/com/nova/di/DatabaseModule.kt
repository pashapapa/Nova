package com.nova.di

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.nova.shared.db.NovaDatabase
import org.koin.dsl.module

actual fun platformDatabaseModule() = module {
    single {
        NovaDatabase(NativeSqliteDriver(NovaDatabase.Schema, "nova.db"))
    }
}
