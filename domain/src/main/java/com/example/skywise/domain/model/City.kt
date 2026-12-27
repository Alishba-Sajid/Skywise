package com.example.skywise.domain.model

import kotlinx.serialization.Serializable
import java.util.Locale

@Serializable
data class City(
    val name: String,
    val country: String = "",
    val admin1: String? = null,
    val latitude: Double,
    val longitude: Double,
    val timezone: String? = null,
    val isCurrentLocation: Boolean = false
) {
    val displayName: String
        get() = listOfNotNull(
            name,
            admin1?.takeIf { it.isNotBlank() && it != name },
            country.takeIf { it.isNotBlank() }
        ).joinToString(", ")

    val shortName: String
        get() = listOf(name, country).filter { it.isNotBlank() }.joinToString(", ")

    val key: String
        get() = "%.2f_%.2f".format(Locale.US, latitude, longitude)
}

@Serializable
enum class TemperatureUnit(val label: String, val symbol: String, val apiValue: String) {
    CELSIUS("Celsius", "°C", "celsius"),
    FAHRENHEIT("Fahrenheit", "°F", "fahrenheit")
}

@Serializable
enum class WindSpeedUnit(val label: String, val symbol: String, val apiValue: String) {
    KMH("km/h", "km/h", "kmh"),
    MPH("mph", "mph", "mph"),
    MS("m/s", "m/s", "ms")
}

@Serializable
enum class ThemeMode(val label: String) { SYSTEM("System"), LIGHT("Light"), DARK("Dark") }

@Serializable
data class WeatherSettings(
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val windSpeedUnit: WindSpeedUnit = WindSpeedUnit.KMH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultCity: City? = null,
    val lastDetectedCity: City? = null,
    val autoLocation: Boolean = true
)