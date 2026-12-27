package com.example.skywise.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_cities")
data class SavedCityEntity(
    @PrimaryKey val key: String,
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
