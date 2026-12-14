package com.example.skywise.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponseDto(
    val current: CurrentWeatherDto,
    val hourly: HourlyForecastDto,
    val daily: DailyForecastDto
)

@Serializable
data class CurrentWeatherDto(
    val time: String,

    @SerialName("temperature_2m")
    val temperature: Double,

    @SerialName("apparent_temperature")
    val feelsLike: Double,

    @SerialName("relative_humidity_2m")
    val humidity: Int,

    @SerialName("wind_speed_10m")
    val windSpeed: Double,

    @SerialName("weather_code")
    val weatherCode: Int,

    @SerialName("is_day")
    val isDay: Int
)

@Serializable
data class HourlyForecastDto(
    val time: List<String>,

    @SerialName("temperature_2m")
    val temperature: List<Double>,

    @SerialName("precipitation_probability")
    val rainProbability: List<Int>,

    @SerialName("weather_code")
    val weatherCode: List<Int>
)

@Serializable
data class DailyForecastDto(
    val time: List<String>,

    @SerialName("temperature_2m_min")
    val minTemperature: List<Double>,

    @SerialName("temperature_2m_max")
    val maxTemperature: List<Double>,

    @SerialName("precipitation_probability_max")
    val rainProbability: List<Int>,

    @SerialName("weather_code")
    val weatherCode: List<Int>
)
