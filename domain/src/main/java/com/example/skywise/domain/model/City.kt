package com.example.skywise.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class City(
    val id: Long? = null,
    val name: String,
    val country: String = "",
    val admin1: String? = null,
    val latitude: Double,
    val longitude: Double,
    val timezone: String? = null,
    val isCurrentLocation: Boolean = false
) {
    val displayName: String get() = listOfNotNull(name.takeIf { it.isNotBlank() }, admin1?.takeIf { it.isNotBlank() }, country.takeIf { it.isNotBlank() }).distinct().joinToString(", ")
    val key: String get() = "%.4f,%.4f".format(latitude, longitude)
}

enum class TemperatureUnit(val label: String, val symbol: String, val apiParam: String) {
    CELSIUS("Celsius", "°C", "celsius"),
    FAHRENHEIT("Fahrenheit", "°F", "fahrenheit")
}

enum class WindSpeedUnit(val label: String, val symbol: String, val apiParam: String) {
    KMH("km/h", "km/h", "kmh"),
    MPH("mph", "mph", "mph"),
    MS("m/s", "m/s", "ms")
}

enum class ThemeMode(val label: String) { SYSTEM("System default"), LIGHT("Light"), DARK("Dark") }

@Serializable
data class WeatherSettings(
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val windSpeedUnit: WindSpeedUnit = WindSpeedUnit.KMH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val autoLocation: Boolean = true,
    val selectedCity: City? = null
)
