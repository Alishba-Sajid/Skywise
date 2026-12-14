package com.example.domain.repository

import com.example.domain.model.WeatherInfo

interface WeatherRepository {

    suspend fun getWeather(
        latitude: Double,
        longitude: Double,
        cityName: String
    ): WeatherInfo
}
