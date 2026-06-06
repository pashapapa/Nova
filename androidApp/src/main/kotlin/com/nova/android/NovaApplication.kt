package com.nova.android

import android.app.Application
import android.content.Context
import com.nova.di.databaseModule
import com.nova.di.sharedModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module

class NovaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@NovaApplication)
            modules(
                sharedModule,
                databaseModule,
                module { single<Context> { this@NovaApplication } }
            )
        }
    }
}
