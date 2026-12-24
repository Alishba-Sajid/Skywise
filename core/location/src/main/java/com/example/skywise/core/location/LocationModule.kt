package com.example.skywise.core.location

import com.example.skywise.domain.repository.LocationRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val locationModule = module {
    single<LocationRepository> { LocationRepositoryImpl(androidContext()) }
}
