package com.example.skywise.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_trips")
data class TripEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val destinationName: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val adminArea: String?,
    val timezone: String?,

    val startDate: String,
    val endDate: String
)
