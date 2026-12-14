package com.example.skywise.domain.model

enum class TemperatureUnit {
    CELSIUS,
    FAHRENHEIT
}

enum class WindSpeedUnit {
    KMH,
    MPH,
    MS
}

enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

data class WeatherSettings(
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val windSpeedUnit: WindSpeedUnit = WindSpeedUnit.KMH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultCity: City? = null
)