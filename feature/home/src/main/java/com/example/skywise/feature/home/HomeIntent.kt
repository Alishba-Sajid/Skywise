package com.example.skywise.feature.home

import com.example.skywise.domain.model.City

sealed interface HomeIntent {
    data object Refresh : HomeIntent
    data object RequestLocation : HomeIntent
    data class LocationPermissionResult(val granted: Boolean) : HomeIntent
    data class LocationResolved(val lat: Double, val lon: Double) : HomeIntent
    data class LocationFailed(val message: String) : HomeIntent
    data class SelectCity(val city: City) : HomeIntent
    data object ClearMessage : HomeIntent
}
