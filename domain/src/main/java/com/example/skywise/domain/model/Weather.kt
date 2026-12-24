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

@Serializable
data class HourlyForecast(
    val time: String,
    val temperature: Double,
    val weatherCode: Int,
    val precipitationProbability: Int?,
    val windSpeed: Double?,
    val isDay: Boolean
)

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

@Serializable
data class AirQuality(
    val aqi: Int?,
    val pm25: Double?,
    val pm10: Double?,
    val ozone: Double?,
    val nitrogenDioxide: Double?,
    val sulphurDioxide: Double?,
    val carbonMonoxide: Double?,
    val category: String
)
