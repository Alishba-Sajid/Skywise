package com.example.skywise.domain.repository

import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.DailyForecast
import com.example.skywise.domain.model.WeatherBundle

interface WeatherRepository {
   suspend fun getWeather(city: City): Result<WeatherBundle>

    suspend fun getCachedWeather(city: City): WeatherBundle?

    suspend fun getDailyForecast(city: City, days: Int): Result<List<DailyForecast>>
}
