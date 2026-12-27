package com.example.skywise.feature.forecast

import com.example.skywise.core.common.formatWind
import com.example.skywise.core.common.shortDay
import com.example.skywise.domain.model.DailyForecast
import com.example.skywise.domain.model.TemperatureUnit
import com.example.skywise.domain.model.WeatherSettings
import kotlin.math.abs
import kotlin.math.roundToInt

internal object ForecastInsights {
    private const val NOTICEABLE_CHANGE_CELSIUS = 2.0
    private const val LIKELY_RAIN_PERCENT = 50
    private const val WINDY_KMH = 39.0

    fun describe(daily: List<DailyForecast>, settings: WeatherSettings): List<String> {
        if (daily.isEmpty()) return emptyList()
        return listOfNotNull(
            temperatureChange(daily, settings.temperatureUnit),
            rain(daily),
            wind(daily, settings)
        )
    }

    private fun temperatureChange(daily: List<DailyForecast>, unit: TemperatureUnit): String? {
        if (daily.size < 2) return null
        val change = daily[1].maxTemp - daily[0].maxTemp
        if (abs(change) < NOTICEABLE_CHANGE_CELSIUS) return "Tomorrow will be about as warm as today."
        val degrees = abs(if (unit == TemperatureUnit.FAHRENHEIT) change * 9 / 5 else change).roundToInt()
        return "Tomorrow will be about $degrees° ${if (change > 0) "warmer" else "cooler"} than today."
    }

    private fun rain(daily: List<DailyForecast>): String {
        val rainyDays = daily.filter { (it.precipitationProbability ?: 0) >= LIKELY_RAIN_PERCENT }
        return when (rainyDays.size) {
            0 -> "No day is likely to be rainy."
            daily.size -> "Rain is likely every day."
            else -> "Rain is likely on ${rainyDays.joinToString(", ") { it.date.shortDay() }}."
        }
    }

    private fun wind(daily: List<DailyForecast>, settings: WeatherSettings): String? {
        val windiest = daily.maxBy { it.windSpeed ?: 0.0 }
        val speed = windiest.windSpeed?.takeIf { it >= WINDY_KMH } ?: return null
        return "Strong wind on ${windiest.date.shortDay()}, up to ${speed.formatWind(settings.windSpeedUnit)}."
    }
}
