package com.example.skywise.domain.repository

import com.example.skywise.domain.model.City
import kotlinx.coroutines.flow.Flow

interface CityRepository {
    suspend fun searchCities(query: String): Result<List<City>>
    suspend fun reverseGeocode(latitude: Double, longitude: Double): Result<City?>
    fun observeSavedCities(): Flow<List<City>>
    suspend fun saveCity(city: City)
    suspend fun deleteCity(city: City)
}
