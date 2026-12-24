package com.example.skywise.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CurrentWeather(
    val temperature: Double,
    val apparentTemperature: Double,
    val humidity: Int,
    val windSpeed: Double,
    val uvIndex: Double?,
    val weatherCode: Int,
    val isDay: Boolean,
    val precipitationProbability: Int?,
    val sunrise: String?,
    val sunset: String?
)
