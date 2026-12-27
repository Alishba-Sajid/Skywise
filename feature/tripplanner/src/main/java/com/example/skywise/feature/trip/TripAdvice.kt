package com.example.skywise.feature.trip

import com.example.skywise.core.common.WeatherCondition
import com.example.skywise.core.common.weatherCondition
import com.example.skywise.domain.model.DailyForecast

internal object TripAdvice {
    fun suggest(days: List<DailyForecast>): List<String> = buildList {
        val isSevere = days.any {
            weatherCondition(it.weatherCode) == WeatherCondition.THUNDERSTORM || (it.windSpeed ?: 0.0) >= 62
        }
        if (isSevere) add("Severe weather is possible. Review your travel plans before you leave.")
        if (days.any { (it.precipitationProbability ?: 0) >= 40 }) add("Carry an umbrella, because rain is expected.")
        if (days.any { it.maxTemp >= 30 }) add("Drink enough water and use sun protection.")
        if (days.any { it.minTemp <= 10 }) add("Pack warm clothes.")
        if (!isSevere && days.any { (it.windSpeed ?: 0.0) >= 39 }) add("Strong wind is expected. Plan outdoor activities with care.")
        if (isEmpty() && days.isNotEmpty()) add("The weather looks comfortable for your trip.")
    }
}
