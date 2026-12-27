package com.example.skywise.feature.home

import com.example.skywise.domain.model.City

sealed interface HomeIntent {
    data object ScreenShown : HomeIntent
    data object Refresh : HomeIntent
    data object UseCurrentLocation : HomeIntent
    data object LocationPermissionDenied : HomeIntent
    data class SelectCity(val city: City) : HomeIntent
}
