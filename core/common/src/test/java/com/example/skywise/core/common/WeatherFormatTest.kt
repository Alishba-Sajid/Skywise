package com.example.skywise.core.common

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherFormatTest {
    @Test
    fun greetingMatchesTimeOfDay() {
        assertEquals("Good Morning", greetingForHour(7))
        assertEquals("Good Afternoon", greetingForHour(14))
        assertEquals("Good Evening", greetingForHour(19))
        assertEquals("Good Night", greetingForHour(2))
    }

    @Test
    fun aqiCategories() {
        assertEquals("Good", aqiCategory(12))
        assertEquals("Moderate", aqiCategory(55))
        assertEquals("Extremely Poor", aqiCategory(120))
        assertEquals("Unavailable", aqiCategory(null))
    }

    @Test
    fun weatherDescriptions() {
        assertEquals("Clear sky", weatherDescription(0))
        assertEquals("Thunderstorm", weatherDescription(95))
        assertEquals("Snow", weatherDescription(73))
    }
}
