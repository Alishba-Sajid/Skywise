package com.example.skywise.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_cities")
data class CityEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val adminArea: String?,
    val timezone: String?
)
