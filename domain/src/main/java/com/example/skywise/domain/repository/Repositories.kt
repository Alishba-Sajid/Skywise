package com.example.skywise.domain.repository

import com.example.skywise.domain.model.*
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    suspend fun getWeather(city: City, settings: WeatherSettings, forceRefresh: Boolean = false): Result<WeatherBundle>
    suspend fun getCachedWeather(city: City): WeatherBundle?
}

interface CityRepository {
    suspend fun searchCities(query: String): Result<List<City>>
    suspend fun reverseGeocode(latitude: Double, longitude: Double): Result<City?>
    fun observeSavedCities(): Flow<List<City>>
    suspend fun saveCity(city: City)
    suspend fun deleteCity(city: City)
}

interface SettingsRepository {
    val settingsFlow: Flow<WeatherSettings>
    suspend fun updateTemperatureUnit(unit: TemperatureUnit)
    suspend fun updateWindSpeedUnit(unit: WindSpeedUnit)
    suspend fun updateThemeMode(mode: ThemeMode)
    suspend fun updateAutoLocation(enabled: Boolean)
    suspend fun setSelectedCity(city: City?)
}

interface LocationRepository {
    suspend fun getCurrentLocation(): Result<Pair<Double, Double>>
}

interface TripRepository {
    fun observeTrips(): Flow<List<Trip>>
    suspend fun saveTrip(trip: Trip)
    suspend fun deleteTrip(id: Long)
}
