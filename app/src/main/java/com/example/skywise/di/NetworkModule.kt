package com.example.skywise.di

import com.example.skywise.core.network.RetrofitClient
import com.example.skywise.core.network.api.AirQualityApiService
import com.example.skywise.core.network.api.GeocodingApiService
import com.example.skywise.core.network.api.WeatherApiService
import org.koin.dsl.module

val networkModule = module {

    single<WeatherApiService> {
        RetrofitClient.create(
            "https://api.open-meteo.com/"
        ).create(WeatherApiService::class.java)
    }

    single<AirQualityApiService> {
        RetrofitClient.create(
            "https://air-quality-api.open-meteo.com/"
        ).create(AirQualityApiService::class.java)
    }

    single<GeocodingApiService> {
        RetrofitClient.create(
            "https://geocoding-api.open-meteo.com/"
        ).create(GeocodingApiService::class.java)
    }
}
