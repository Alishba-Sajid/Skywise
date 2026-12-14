package com.example.skywise.data.repository

import com.example.skywise.data.local.dao.WeatherCacheDao
import com.example.skywise.data.local.entity.WeatherCacheEntity
import com.example.skywise.data.mapper.toDomain
import com.example.skywise.data.remote.api.WeatherApiService
import com.example.skywise.data.remote.dto.WeatherResponseDto
import com.example.skywise.domain.model.WeatherInfo
import com.example.skywise.domain.repository.WeatherRepository
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

class WeatherRepositoryImpl(
    private val weatherApiService: WeatherApiService,
    private val weatherCacheDao: WeatherCacheDao
) : WeatherRepository {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    override suspend fun getWeather(
        latitude: Double,
        longitude: Double,
        cityName: String
    ): WeatherInfo {

        val response = try {
            weatherApiService.getWeather(
                latitude = latitude,
                longitude = longitude
            )
        } catch (exception: IOException) {
            return getCachedWeather(latitude, longitude) ?: throw exception
        } catch (exception: HttpException) {
            return getCachedWeather(latitude, longitude) ?: throw exception
        }

        val cachedAt = System.currentTimeMillis()

        weatherCacheDao.saveWeatherCache(
            WeatherCacheEntity(
                latitude = latitude,
                longitude = longitude,
                cityName = cityName,
                responseJson = json.encodeToString(response),
                cachedAt = cachedAt
            )
        )

        return response.toDomain(
            cityName = cityName,
            lastUpdated = cachedAt
        )
    }

    private suspend fun getCachedWeather(
        latitude: Double,
        longitude: Double
    ): WeatherInfo? {

        val cache = weatherCacheDao.getWeatherCache(
            latitude = latitude,
            longitude = longitude
        ) ?: return null

        val response = json.decodeFromString<WeatherResponseDto>(
            cache.responseJson
        )

        return response.toDomain(
            cityName = cache.cityName,
            lastUpdated = cache.cachedAt
        )
    }
}
