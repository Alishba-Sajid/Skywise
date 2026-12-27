package com.example.skywise.data.repository

import android.content.Context
import android.location.Geocoder
import com.example.skywise.core.database.dao.CityDao
import com.example.skywise.core.database.entity.SavedCityEntity
import com.example.skywise.data.mapper.toDomain
import com.example.skywise.data.remote.OpenMeteoGeocodingApi
import com.example.skywise.domain.model.City
import com.example.skywise.domain.repository.CityRepository
import kotlinx.coroutines.CancellationException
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

    override suspend fun searchCities(query: String): Result<List<City>> {
        return try {
            if (query.isBlank()) {
                return Result.success(emptyList())
            }

            val cities = api.searchCities(name = query.trim())
                .results
                .map { it.toDomain() }

            Result.success(cities)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun reverseGeocode(
        latitude: Double,
        longitude: Double
    ): Result<City?> {
        return try {
            val city = withContext(Dispatchers.IO) {
                try {
                    val geocoder = Geocoder(context, Locale.getDefault())

                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(latitude, longitude, 1)

                    val address = addresses?.firstOrNull()

                    if (address != null) {
                        val name = address.locality
                            ?: address.subAdminArea
                            ?: address.adminArea
                            ?: "Current location"

                        City(
                            name = name,
                            country = address.countryName.orEmpty(),
                            admin1 = address.adminArea,
                            latitude = latitude,
                            longitude = longitude,
                            timezone = null,
                            isCurrentLocation = true
                        )
                    } else {
                        null
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    City(
                        name = "Current location",
                        country = "",
                        admin1 = null,
                        latitude = latitude,
                        longitude = longitude,
                        timezone = null,
                        isCurrentLocation = true
                    )
                }
            }

            Result.success(city)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeSavedCities(): Flow<List<City>> =
        dao.observeCities().map { list ->
            list.map {
                City(
                    name = it.name,
                    country = it.country,
                    admin1 = it.admin1,
                    latitude = it.latitude,
                    longitude = it.longitude,
                    timezone = it.timezone,
                    isCurrentLocation = it.isCurrentLocation
                )
            }
        }

    override suspend fun saveCity(city: City) {
        dao.upsert(
            SavedCityEntity(
                key = city.key,
                name = city.name,
                country = city.country,
                admin1 = city.admin1,
                latitude = city.latitude,
                longitude = city.longitude,
                timezone = city.timezone,
                isDefault = false,
                isCurrentLocation = city.isCurrentLocation
            )
        )
    }

    override suspend fun deleteCity(city: City) {
        dao.deleteByKey(city.key)
    }
}
