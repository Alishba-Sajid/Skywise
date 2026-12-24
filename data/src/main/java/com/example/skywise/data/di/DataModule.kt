package com.example.skywise.data.di

import com.example.skywise.core.network.createApi
import com.example.skywise.data.remote.OpenMeteoAirQualityApi
import com.example.skywise.data.remote.OpenMeteoForecastApi
import com.example.skywise.data.remote.OpenMeteoGeocodingApi
import com.example.skywise.data.repository.*
import com.example.skywise.domain.repository.*
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    single<OpenMeteoForecastApi> { createApi("https://api.open-meteo.com/", get(), get()) }
    single<OpenMeteoAirQualityApi> { createApi("https://air-quality-api.open-meteo.com/", get(), get()) }
    single<OpenMeteoGeocodingApi> { createApi("https://geocoding-api.open-meteo.com/", get(), get()) }

    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single<CityRepository> { CityRepositoryImpl(get(), get(), androidContext()) }
    single<WeatherRepository> { WeatherRepositoryImpl(get(), get(), get(), get()) }
    single<TripRepository> { TripRepositoryImpl(get()) }
}
