package com.example.skywise.feature.home

import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isSettingsLoaded: Boolean = false,
    val settings: WeatherSettings = WeatherSettings(),
    val city: City? = null,
    val weather: WeatherBundle? = null,
    val error: String? = null,
    val locationIssue: LocationIssue? = null,
    val isOffline: Boolean = false
)

enum class LocationIssue(val message: String) {
    PERMISSION_DENIED("Location access is off. Allow it to see the weather where you are, or choose a city."),
    SERVICES_DISABLED("Location is turned off on this device. Turn it on, or choose a city."),
    NOT_FOUND("Your location could not be found. Try again, or choose a city.")
}
