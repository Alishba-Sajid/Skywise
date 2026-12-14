package com.example.domain.repository

import com.example.domain.model.WeatherSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    fun getSettings(): Flow<WeatherSettings>

    suspend fun updateSettings(settings: WeatherSettings)
}
