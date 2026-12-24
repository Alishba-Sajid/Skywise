package com.example.skywise.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SavedCityEntity::class, WeatherCacheEntity::class, TripEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SkywiseDatabase : RoomDatabase() {
    abstract fun cityDao(): CityDao
    abstract fun weatherCacheDao(): WeatherCacheDao
    abstract fun tripDao(): TripDao
}
