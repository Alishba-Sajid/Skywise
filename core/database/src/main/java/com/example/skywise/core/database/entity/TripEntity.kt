package com.example.skywise.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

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
