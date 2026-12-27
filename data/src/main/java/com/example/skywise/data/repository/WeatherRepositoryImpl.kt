package com.example.skywise.data.repository

import com.example.skywise.core.common.userMessage
import com.example.skywise.core.database.dao.WeatherCacheDao
import com.example.skywise.core.database.entity.WeatherCacheEntity
import com.example.skywise.data.mapper.toDomain
import com.example.skywise.data.remote.OpenMeteoAirQualityApi
import com.example.skywise.data.remote.OpenMeteoForecastApi
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.domain.repository.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WeatherRepositoryImpl(
    private val forecastApi: OpenMeteoForecastApi,
    private val airApi: OpenMeteoAirQualityApi,
    private val cacheDao: WeatherCacheDao,
    private val json: Json
) : WeatherRepository {

    override suspend fun getWeather(city: City, settings: WeatherSettings, forceRefresh: Boolean): Result<WeatherBundle> {
        return runCatching {
            val forecast = forecastApi.getForecast(
                latitude = city.latitude,
                longitude = city.longitude,
                temperatureUnit = settings.temperatureUnit.apiValue,
                windSpeedUnit = settings.windSpeedUnit.apiValue
            )
            val air = runCatching {
                airApi.getAirQuality(latitude = city.latitude, longitude = city.longitude).toDomain()
            }.getOrNull()
            val bundle = forecast.toDomain(city = city, air = air)
            cache(bundle)
            bundle
        }
    }

    override suspend fun getCachedWeather(city: City): WeatherBundle? = withContext(Dispatchers.IO) {
        cacheDao.get(city.key)?.let { entity ->
            runCatching { json.decodeFromString<WeatherBundle>(entity.payloadJson) }.getOrNull()
        }
    }

    private suspend fun cache(bundle: WeatherBundle) = withContext(Dispatchers.IO) {
        val payload = json.encodeToString(bundle)
        cacheDao.upsert(
            WeatherCacheEntity(
                cityKey = bundle.city.key,
                cityName = bundle.city.name,
                country = bundle.city.country,
                admin1 = bundle.city.admin1,
                latitude = bundle.city.latitude,
                longitude = bundle.city.longitude,
                timezone = bundle.city.timezone,
                payloadJson = payload,
                fetchedAt = bundle.fetchedAt
            )
        )
    }
}
