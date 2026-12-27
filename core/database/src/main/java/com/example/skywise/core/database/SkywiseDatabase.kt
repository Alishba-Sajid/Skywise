package com.example.skywise.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.skywise.core.database.dao.CityDao
import com.example.skywise.core.database.dao.TripDao
import com.example.skywise.core.database.dao.WeatherCacheDao
import com.example.skywise.core.database.entity.SavedCityEntity
import com.example.skywise.core.database.entity.TripEntity
import com.example.skywise.core.database.entity.WeatherCacheEntity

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
