package com.nova.di

import com.nova.presentation.apod.ApodViewModel
import com.nova.presentation.auth.AuthViewModel
import com.nova.presentation.journal.JournalViewModel
import com.nova.presentation.mars.MarsViewModel
import com.nova.presentation.neo.NeoViewModel
import org.koin.core.context.startKoin
import org.koin.core.parameter.parametersOf
import org.koin.mp.KoinPlatform.getKoin

fun initKoin() {
    startKoin {
        modules(sharedModule, databaseModule)
    }
}

// Convenience factories called from Swift
fun getApodViewModel(): ApodViewModel   = getKoin().get()
fun getMarsViewModel(): MarsViewModel   = getKoin().get()
fun getNeoViewModel(): NeoViewModel     = getKoin().get()
fun getAuthViewModel(): AuthViewModel   = getKoin().get()
fun getJournalViewModel(): JournalViewModel = getKoin().get()
