package com.example.skywise.di

import com.example.skywise.core.database.databaseModule
import com.example.skywise.core.datastore.dataStoreModule
import com.example.skywise.core.location.locationModule
import com.example.skywise.core.network.networkModule
import com.example.skywise.data.di.dataModule
import com.example.skywise.domain.usecase.SelectCityUseCase
import com.example.skywise.feature.cities.CitiesViewModel
import com.example.skywise.feature.home.HomeViewModel
import com.example.skywise.feature.settings.SettingsViewModel
import com.example.skywise.feature.trip.TripPlannerViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    includes(networkModule, databaseModule, dataStoreModule, locationModule, dataModule)

    factory { SelectCityUseCase(get(), get()) }

    viewModel { HomeViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { CitiesViewModel(get(), get(), get()) }
    viewModel { TripPlannerViewModel(get(), get(), get(), get()) }
    viewModel { SettingsViewModel(get()) }
}
