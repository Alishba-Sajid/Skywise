package com.example.skywise.domain.repository

import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings

interface WeatherRepository {
    suspend fun getWeather(city: City, settings: WeatherSettings, forceRefresh: Boolean = false): Result<WeatherBundle>
    suspend fun getCachedWeather(city: City): WeatherBundle?
}
