package com.example.skywise.domain.repository

import com.example.skywise.domain.model.WeatherSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    fun getSettings(): Flow<WeatherSettings>

    suspend fun updateSettings(settings: WeatherSettings)
}
