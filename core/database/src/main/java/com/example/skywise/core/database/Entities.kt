package com.example.skywise.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_cities")
data class SavedCityEntity(
    @PrimaryKey val key: String, // "lat,lon" rounded
    val name: String,
    val country: String,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double,
    val timezone: String?,
    val isDefault: Boolean = false,
    val isCurrentLocation: Boolean = false,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val cityKey: String,
    val cityName: String,
    val country: String,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double,
    val timezone: String?,
    val payloadJson: String,
    val fetchedAt: Long
)

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val destinationName: String,
    val destinationCountry: String,
    val destinationAdmin1: String?,
    val latitude: Double,
    val longitude: Double,
    val timezone: String?,
    val startDate: String,
    val endDate: String,
    val notes: String?
)
