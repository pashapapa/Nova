package com.nova.di

import com.nova.shared.db.NovaDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

expect fun platformDatabaseModule(): Module

val databaseModule = module {
    includes(platformDatabaseModule())
}
