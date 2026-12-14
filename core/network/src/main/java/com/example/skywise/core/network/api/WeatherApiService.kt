package com.example.skywise.core.network.api

import com.example.skywise.core.network.dto.WeatherResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,

        @Query("current")
        current: String = "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code,is_day",

        @Query("hourly")
        hourly: String = "temperature_2m,precipitation_probability,weather_code",

        @Query("daily")
        daily: String = "temperature_2m_min,temperature_2m_max,precipitation_probability_max,weather_code",

        @Query("forecast_days")
        forecastDays: Int = 7,

        @Query("timezone")
        timezone: String = "auto"
    ): WeatherResponseDto
}
