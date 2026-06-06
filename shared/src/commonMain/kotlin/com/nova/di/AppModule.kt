package com.nova.di

import com.nova.data.network.NasaApiClient
import com.nova.data.repository.ApodRepository
import com.nova.data.repository.AuthRepository
import com.nova.data.repository.JournalRepository
import com.nova.data.repository.MarsRepository
import com.nova.data.repository.NeoRepository
import com.nova.presentation.apod.ApodViewModel
import com.nova.presentation.auth.AuthViewModel
import com.nova.presentation.journal.JournalViewModel
import com.nova.presentation.mars.MarsViewModel
import com.nova.presentation.neo.NeoViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val sharedModule = module {
    // Network
    single { NasaApiClient() }

    // Repositories
    single { ApodRepository(get()) }
    single { MarsRepository(get()) }
    single { NeoRepository(get()) }
    single { AuthRepository(get()) }
    single { JournalRepository(get()) }

    // ViewModels
    factoryOf(::ApodViewModel)
    factoryOf(::MarsViewModel)
    factoryOf(::NeoViewModel)
    factoryOf(::AuthViewModel)
    factoryOf(::JournalViewModel)
}
