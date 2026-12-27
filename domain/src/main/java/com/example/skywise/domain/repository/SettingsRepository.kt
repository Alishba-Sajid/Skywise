package com.example.skywise.domain.repository

import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.TemperatureUnit
import com.example.skywise.domain.model.ThemeMode
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.domain.model.WindSpeedUnit
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settingsFlow: Flow<WeatherSettings>
    suspend fun updateTemperatureUnit(unit: TemperatureUnit)
    suspend fun updateWindSpeedUnit(unit: WindSpeedUnit)
    suspend fun updateThemeMode(mode: ThemeMode)
    suspend fun updateAutoLocation(enabled: Boolean)
    suspend fun setDefaultCity(city: City)
    suspend fun setLastDetectedCity(city: City)
}
