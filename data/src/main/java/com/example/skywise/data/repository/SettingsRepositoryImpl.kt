package com.example.skywise.data.repository

import com.example.skywise.core.datastore.SettingsDataStore
import com.example.skywise.domain.model.*
import com.example.skywise.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class SettingsRepositoryImpl(private val store: SettingsDataStore) : SettingsRepository {
    override val settingsFlow: Flow<WeatherSettings> = store.settingsFlow
    override suspend fun updateTemperatureUnit(unit: TemperatureUnit) { store.setTemperatureUnit(unit) }
    override suspend fun updateWindSpeedUnit(unit: WindSpeedUnit) { store.setWindSpeedUnit(unit) }
    override suspend fun updateThemeMode(mode: ThemeMode) { store.setThemeMode(mode) }
    override suspend fun updateAutoLocation(enabled: Boolean) { store.setAutoLocation(enabled) }
    override suspend fun setDefaultCity(city: City) { store.setDefaultCity(city) }
    override suspend fun setLastDetectedCity(city: City) { store.setLastDetectedCity(city) }
}
