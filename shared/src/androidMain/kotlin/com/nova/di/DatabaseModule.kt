@file:JvmName("DatabaseModuleAndroid")

package com.nova.di

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.nova.shared.db.NovaDatabase
import org.koin.dsl.module

actual fun platformDatabaseModule() = module {
    single {
        val context = get<Context>()
        NovaDatabase(AndroidSqliteDriver(NovaDatabase.Schema, context, "nova.db"))
    }
}
