package com.example.skywise.domain.model

data class CurrentWeather(
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val windSpeed: Double,
    val weatherCode: Int,
    val isDay: Boolean
)

data class HourlyForecast(
    val time: String,
    val temperature: Double,
    val rainProbability: Int,
    val weatherCode: Int
)

data class DailyForecast(
    val date: String,
    val minTemperature: Double,
    val maxTemperature: Double,
    val rainProbability: Int,
    val weatherCode: Int
)

data class WeatherInfo(
    val cityName: String,
    val currentWeather: CurrentWeather,
    val hourlyForecast: List<HourlyForecast>,
    val dailyForecast: List<DailyForecast>,
    val lastUpdated: Long
)
