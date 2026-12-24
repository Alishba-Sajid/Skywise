package com.example.skywise.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class DailyForecast(
    val date: String,
    val minTemp: Double,
    val maxTemp: Double,
    val weatherCode: Int,
    val precipitationProbability: Int?,
    val windSpeed: Double?,
    val sunrise: String?,
    val sunset: String?,
    val uvIndexMax: Double?
)
