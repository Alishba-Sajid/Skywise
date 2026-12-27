package com.example.skywise.data.repository

import com.example.skywise.core.database.dao.WeatherCacheDao
import com.example.skywise.core.database.entity.WeatherCacheEntity
import com.example.skywise.data.mapper.toDailyForecasts
import com.example.skywise.data.mapper.toDomain
import com.example.skywise.data.remote.OpenMeteoAirQualityApi
import com.example.skywise.data.remote.OpenMeteoForecastApi
import com.example.skywise.data.remote.apiCall
import com.example.skywise.domain.model.AirQuality
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.DailyForecast
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.repository.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WeatherRepositoryImpl(
    private val forecastApi: OpenMeteoForecastApi,
    private val airApi: OpenMeteoAirQualityApi,
    private val cacheDao: WeatherCacheDao,
    private val json: Json
) : WeatherRepository {

    override suspend fun getWeather(city: City): Result<WeatherBundle> = apiCall {
        coroutineScope {
            val airQuality = async { getAirQuality(city) }
            val forecast = forecastApi.getForecast(city.latitude, city.longitude)
            forecast.toDomain(city, airQuality.await()).also { cache(it) }
        }
    }

    override suspend fun getDailyForecast(city: City, days: Int): Result<List<DailyForecast>> = apiCall {
        forecastApi.getForecast(city.latitude, city.longitude, forecastDays = days).toDailyForecasts()
    }

    override suspend fun getCachedWeather(city: City): WeatherBundle? = withContext(Dispatchers.IO) {
        cacheDao.get(city.key)?.let { entity ->
            runCatching { json.decodeFromString<WeatherBundle>(entity.payloadJson) }.getOrNull()
        }
    }

    private suspend fun getAirQuality(city: City): AirQuality? =
        apiCall { airApi.getAirQuality(city.latitude, city.longitude).toDomain() }.getOrNull()

    private suspend fun cache(bundle: WeatherBundle) = withContext(Dispatchers.IO) {
        cacheDao.upsert(
            WeatherCacheEntity(
                cityKey = bundle.city.key,
                cityName = bundle.city.name,
                country = bundle.city.country,
                admin1 = bundle.city.admin1,
                latitude = bundle.city.latitude,
                longitude = bundle.city.longitude,
                timezone = bundle.city.timezone,
                payloadJson = json.encodeToString(bundle),
                fetchedAt = bundle.fetchedAt
            )
        )
    }
}
