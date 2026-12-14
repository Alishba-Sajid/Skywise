package com.example.skywise.data.mapper

import com.example.skywise.data.remote.dto.WeatherResponseDto
import com.example.skywise.domain.model.CurrentWeather
import com.example.skywise.domain.model.DailyForecast
import com.example.skywise.domain.model.HourlyForecast
import com.example.skywise.domain.model.WeatherInfo


fun WeatherResponseDto.toDomain(
    cityName: String,
    lastUpdated: Long = System.currentTimeMillis()
): WeatherInfo {


    val currentWeather = CurrentWeather(
        temperature = current.temperature,
        feelsLike = current.feelsLike,
        humidity = current.humidity,
        windSpeed = current.windSpeed,
        weatherCode = current.weatherCode,
        isDay = current.isDay == 1
    )

    val hourlyForecast = hourly.time.indices.map { index ->
        HourlyForecast(
            time = hourly.time[index],
            temperature = hourly.temperature[index],
            rainProbability = hourly.rainProbability[index],
            weatherCode = hourly.weatherCode[index]
        )
    }

    val dailyForecast = daily.time.indices.map { index ->
        DailyForecast(
            date = daily.time[index],
            minTemperature = daily.minTemperature[index],
            maxTemperature = daily.maxTemperature[index],
            rainProbability = daily.rainProbability[index],
            weatherCode = daily.weatherCode[index]
        )
    }

    return WeatherInfo(
        cityName = cityName,
        currentWeather = currentWeather,
        hourlyForecast = hourlyForecast,
        dailyForecast = dailyForecast,
        lastUpdated = lastUpdated
    )
}
