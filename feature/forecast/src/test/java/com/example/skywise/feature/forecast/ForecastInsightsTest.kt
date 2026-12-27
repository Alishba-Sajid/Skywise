package com.example.skywise.feature.forecast

import com.example.skywise.domain.model.DailyForecast
import com.example.skywise.domain.model.TemperatureUnit
import com.example.skywise.domain.model.WeatherSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ForecastInsightsTest {
    private val today = DailyForecast("2026-12-27", 10.0, 20.0, 0, 10, 10.0, null, null, null)
    private val tomorrow = today.copy(date = "2026-12-28", maxTemp = 25.0, precipitationProbability = 80)

    @Test
    fun describesTheChangeInTheChosenUnit() {
        val fahrenheit = WeatherSettings(temperatureUnit = TemperatureUnit.FAHRENHEIT)
        val days = listOf(today, tomorrow)
        assertEquals("Tomorrow will be about 5° warmer than today.", ForecastInsights.describe(days, WeatherSettings()).first())
        assertEquals("Tomorrow will be about 9° warmer than today.", ForecastInsights.describe(days, fahrenheit).first())
    }

    @Test
    fun namesRainyAndWindyDays() {
        val insights = ForecastInsights.describe(listOf(today.copy(windSpeed = 50.0), tomorrow), WeatherSettings())
        assertEquals("Rain is likely on Mon.", insights[1])
        assertTrue(insights[2].startsWith("Strong wind on Sun"))
    }

    @Test
    fun handlesAnEmptyForecast() {
        assertTrue(ForecastInsights.describe(emptyList(), WeatherSettings()).isEmpty())
    }
}
