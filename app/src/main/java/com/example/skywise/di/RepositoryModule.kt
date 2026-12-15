package com.example.skywise.di

import com.example.skywise.core.network.api.AirQualityApiService
import com.example.skywise.core.network.api.GeocodingApiService
import com.example.skywise.core.network.api.WeatherApiService
import com.example.skywise.core.database.dao.CityDao
import com.example.skywise.core.database.dao.TripDao
import com.example.skywise.core.database.dao.WeatherCacheDao
import com.example.skywise.data.repository.AirQualityRepositoryImpl
import com.example.skywise.data.repository.CityRepositoryImpl
import com.example.skywise.data.repository.TripRepositoryImpl
import com.example.skywise.data.repository.WeatherRepositoryImpl
import com.example.domain.repository.AirQualityRepository
import com.example.domain.repository.CityRepository
import com.example.domain.repository.TripRepository
import com.example.domain.repository.WeatherRepository
import com.example.domain.repository.SettingsRepository
import com.example.skywise.core.datastore.repository.DataStoreSettingsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val repositoryModule = module  {

    single<WeatherRepository> {
        WeatherRepositoryImpl(
            weatherApiService = get<WeatherApiService>(),
            weatherCacheDao = get<WeatherCacheDao>()
        )
    }

    single<AirQualityRepository> {
        AirQualityRepositoryImpl(
            airQualityApiService = get<AirQualityApiService>()
        )
    }

    single<CityRepository> {
        CityRepositoryImpl(
            geocodingApiService = get<GeocodingApiService>(),
            cityDao = get<CityDao>()
        )
    }

    single<TripRepository> {
        TripRepositoryImpl(
            tripDao = get<TripDao>(),
            weatherRepository = get<WeatherRepository>()
        )
    }

    single<SettingsRepository> {
        DataStoreSettingsRepository(
            context = androidContext()
        )
    }
}
