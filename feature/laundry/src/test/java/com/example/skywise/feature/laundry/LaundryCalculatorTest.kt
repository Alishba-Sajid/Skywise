package com.example.skywise.feature.laundry

import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.CurrentWeather
import com.example.skywise.domain.model.HourlyForecast
import com.example.skywise.domain.model.WeatherBundle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class LaundryCalculatorTest {

    @Test
    fun warmDryBreezyDayIsExcellent() {
        val result = LaundryCalculator.evaluate(weather(startHour = 9))
        assertEquals("Excellent time for laundry", result.status)
        assertTrue(result.bestWindow, result.bestWindow.startsWith("Today"))
    }

    @Test
    fun rainyDayIsNotRecommended() {
        val result = LaundryCalculator.evaluate(weather(startHour = 9, rain = 90, humidity = 90))
        assertEquals("Laundry not recommended", result.status)
        assertTrue(result.bestWindow.startsWith("No good time"))
    }

    @Test
    fun afterSunsetTheBestTimeIsTomorrow() {
        val result = LaundryCalculator.evaluate(weather(startHour = 20))
        assertTrue(result.bestWindow, result.bestWindow.startsWith("Tomorrow"))
        assertTrue(result.reasons.any { it.contains("no daylight left") })
    }

    @Test
    fun missingHourlyDataDoesNotCrash() {
        assertEquals(0, LaundryCalculator.evaluate(weather(startHour = 9).copy(hourly = emptyList())).score)
    }

    private fun weather(startHour: Int, rain: Int = 0, humidity: Int = 40): WeatherBundle {
        val start = LocalDateTime.of(2026, 12, 27, startHour, 0)
        val hourly = List(24) {
            val time = start.plusHours(it.toLong())
            HourlyForecast(time.toString(), 28.0, 0, rain, 15.0, time.hour in 7..17, humidity, 10)
        }
        val current = CurrentWeather(28.0, 28.0, humidity, 15.0, 3.0, 0, startHour in 7..17, rain, null, null)
        return WeatherBundle(City("Karachi", latitude = 24.9, longitude = 67.0), current, hourly, emptyList(), null, 0)
    }
}
