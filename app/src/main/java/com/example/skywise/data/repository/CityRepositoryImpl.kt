package com.example.skywise.data.repository

import com.example.skywise.data.local.dao.CityDao
import com.example.skywise.data.mapper.toDomain
import com.example.skywise.data.mapper.toEntity
import com.example.skywise.data.remote.api.GeocodingApiService
import com.example.skywise.domain.model.City
import com.example.skywise.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CityRepositoryImpl(
    private val geocodingApiService: GeocodingApiService,
    private val cityDao: CityDao
) : CityRepository {

    override suspend fun searchCities(query: String): List<City> {
        if (query.isBlank()) return emptyList()

        val response = geocodingApiService.searchCities(
            cityName = query.trim()
        )

        return response.toDomain()
    }

    override fun getSavedCities(): Flow<List<City>> {
        return cityDao.getSavedCities().map { cities ->
            cities.map { city ->
                city.toDomain()
            }
        }
    }

    override suspend fun saveCity(city: City) {
        cityDao.insertCity(city.toEntity())
    }

    override suspend fun removeCity(city: City) {
        cityDao.deleteCity(
            latitude = city.latitude,
            longitude = city.longitude
        )
    }
}
