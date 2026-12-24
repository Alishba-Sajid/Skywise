package com.example.skywise.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class WeatherBundle(
    val city: City,
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val airQuality: AirQuality?,
    val fetchedAt: Long
)
