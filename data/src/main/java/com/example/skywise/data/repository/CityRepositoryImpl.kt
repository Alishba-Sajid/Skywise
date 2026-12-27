package com.example.skywise.data.repository

import android.content.Context
import android.location.Address
import android.location.Geocoder
import com.example.skywise.core.common.resultOf
import com.example.skywise.core.database.dao.CityDao
import com.example.skywise.data.mapper.toDomain
import com.example.skywise.data.mapper.toEntity
import com.example.skywise.data.remote.OpenMeteoGeocodingApi
import com.example.skywise.data.remote.apiCall
import com.example.skywise.domain.model.City
import com.example.skywise.domain.repository.CityRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Locale

class CityRepositoryImpl(
    private val api: OpenMeteoGeocodingApi,
    private val dao: CityDao,
    private val context: Context
) : CityRepository {

    override suspend fun searchCities(query: String): Result<List<City>> = apiCall {
        if (query.isBlank()) emptyList() else api.searchCities(query.trim()).results.map { it.toDomain() }
    }

    override suspend fun reverseGeocode(latitude: Double, longitude: Double): City {
        val address = resultOf { findAddress(latitude, longitude) }.getOrNull()
        return City(
            name = address?.run { locality ?: subAdminArea ?: adminArea } ?: "Current location",
            country = address?.countryName.orEmpty(),
            admin1 = address?.adminArea,
            latitude = latitude,
            longitude = longitude,
            isCurrentLocation = true
        )
    }

    override fun observeSavedCities(): Flow<List<City>> =
        dao.observeCities().map { cities -> cities.map { it.toDomain() } }

    override suspend fun saveCity(city: City) = dao.upsert(city.toEntity())

    override suspend fun deleteCity(city: City) = dao.deleteByKey(city.key)

    private suspend fun findAddress(latitude: Double, longitude: Double): Address? =
        withContext(Dispatchers.IO) {
            @Suppress("DEPRECATION") // The replacement needs API 33.
            Geocoder(context, Locale.getDefault()).getFromLocation(latitude, longitude, 1)?.firstOrNull()
        }
}
