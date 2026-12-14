package com.example.skywise.domain.repository

import com.example.skywise.domain.model.WeatherInfo

interface WeatherRepository {

    suspend fun getWeather(
        latitude: Double,
        longitude: Double,
        cityName: String
    ): WeatherInfo
}
