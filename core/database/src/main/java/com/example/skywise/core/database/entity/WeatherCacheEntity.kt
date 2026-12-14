package com.example.skywise.core.database.entity

import androidx.room.Entity

@Entity(
    tableName = "weather_cache",
    primaryKeys = ["latitude", "longitude"]
)
data class WeatherCacheEntity(

    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val responseJson: String,
    val cachedAt: Long
)
