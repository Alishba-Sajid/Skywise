package com.example.skywise.feature.home

import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings

data class HomeUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSettingsLoaded: Boolean = false,
    val settings: WeatherSettings = WeatherSettings(),
    val city: City? = null,
    val weather: WeatherBundle? = null,
    val error: String? = null,
    val locationPermissionDenied: Boolean = false,
    val usingCached: Boolean = false,
    val statusMessage: String? = null
)
