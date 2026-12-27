package com.example.skywise.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class HourlyForecast(
    val time: String,
    val temperature: Double,
    val weatherCode: Int,
    val precipitationProbability: Int?,
    val windSpeed: Double?,
    val isDay: Boolean,
    val humidity: Int? = null,
    val cloudCover: Int? = null
)
