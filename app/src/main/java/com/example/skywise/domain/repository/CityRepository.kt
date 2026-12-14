package com.example.skywise.domain.repository

import com.example.skywise.domain.model.City
import kotlinx.coroutines.flow.Flow

interface CityRepository {

    suspend fun searchCities(query: String): List<City>

    fun getSavedCities(): Flow<List<City>>

    suspend fun saveCity(city: City)

    suspend fun removeCity(city: City)
}
