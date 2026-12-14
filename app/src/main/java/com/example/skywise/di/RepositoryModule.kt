package com.example.skywise.di

import com.example.skywise.data.remote.api.AirQualityApiService
import com.example.skywise.data.remote.api.GeocodingApiService
import com.example.skywise.data.remote.api.WeatherApiService
import com.example.skywise.data.local.dao.CityDao
import com.example.skywise.data.local.dao.TripDao
import com.example.skywise.data.local.dao.WeatherCacheDao
import com.example.skywise.data.repository.AirQualityRepositoryImpl
import com.example.skywise.data.repository.CityRepositoryImpl
import com.example.skywise.data.repository.TripRepositoryImpl
import com.example.skywise.data.repository.WeatherRepositoryImpl
import com.example.skywise.domain.repository.AirQualityRepository
import com.example.skywise.domain.repository.CityRepository
import com.example.skywise.domain.repository.TripRepository
import com.example.skywise.domain.repository.WeatherRepository
import org.koin.dsl.module

val repositoryModule = module {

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
}
