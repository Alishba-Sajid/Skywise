package com.example.skywise.core.common

import com.example.skywise.domain.model.AppException
import com.example.skywise.domain.model.TemperatureUnit
import com.example.skywise.domain.model.WindSpeedUnit
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class WeatherFormattingTest {
    @Test
    fun temperaturesAreConvertedToTheChosenUnit() {
        assertEquals("20°C", 20.0.formatTemp(TemperatureUnit.CELSIUS))
        assertEquals("68°F", 20.0.formatTemp(TemperatureUnit.FAHRENHEIT))
        assertEquals("32°F", 0.0.formatTemp(TemperatureUnit.FAHRENHEIT))
    }

    @Test
    fun windSpeedsAreConvertedToTheChosenUnit() {
        assertEquals("36 km/h", 36.0.formatWind(WindSpeedUnit.KMH))
        assertEquals("22 mph", 36.0.formatWind(WindSpeedUnit.MPH))
        assertEquals("10 m/s", 36.0.formatWind(WindSpeedUnit.MS))
    }

    @Test
    fun technicalErrorsAreNotShownToTheUser() {
        assertEquals("No internet connection.", IOException("failed to connect to /1.2.3.4").userMessage())
        assertEquals("Something went wrong. Please try again.", IllegalStateException("null pointer").userMessage())
        assertEquals("Location is off.", AppException("Location is off.").userMessage())
    }

    @Test
    fun weatherCodesMapToConditions() {
        assertEquals(WeatherCondition.CLEAR, weatherCondition(0))
        assertEquals(WeatherCondition.RAIN, weatherCondition(81))
        assertEquals(WeatherCondition.SNOW, weatherCondition(75))
        assertEquals(WeatherCondition.THUNDERSTORM, weatherCondition(96))
    }
}
