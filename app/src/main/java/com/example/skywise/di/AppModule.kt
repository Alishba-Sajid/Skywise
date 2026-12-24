package com.example.skywise.di

import com.example.skywise.core.database.databaseModule
import com.example.skywise.core.datastore.dataStoreModule
import com.example.skywise.core.network.networkModule
import com.example.skywise.data.di.dataModule
import com.example.skywise.core.location.locationModule
import com.example.skywise.feature.home.MainViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    includes(networkModule, databaseModule, dataStoreModule, locationModule, dataModule)
    viewModel { MainViewModel(get(), get(), get(), get(), get()) }
}
