package com.example.skywise.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skywise.domain.model.TemperatureUnit
import com.example.skywise.domain.model.ThemeMode
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.domain.model.WindSpeedUnit
import com.example.skywise.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SettingsIntent {
    data class SetTemperatureUnit(val unit: TemperatureUnit) : SettingsIntent
    data class SetWindSpeedUnit(val unit: WindSpeedUnit) : SettingsIntent
    data class SetThemeMode(val mode: ThemeMode) : SettingsIntent
    data class SetAutoLocation(val enabled: Boolean) : SettingsIntent
}

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {

    val uiState: StateFlow<WeatherSettings?> =
        repository.settingsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onIntent(intent: SettingsIntent) {
        viewModelScope.launch {
            when (intent) {
                is SettingsIntent.SetTemperatureUnit -> repository.updateTemperatureUnit(intent.unit)
                is SettingsIntent.SetWindSpeedUnit -> repository.updateWindSpeedUnit(intent.unit)
                is SettingsIntent.SetThemeMode -> repository.updateThemeMode(intent.mode)
                is SettingsIntent.SetAutoLocation -> repository.updateAutoLocation(intent.enabled)
            }
        }
    }
}
