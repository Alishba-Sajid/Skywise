package com.example.skywise.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.skywise.data.local.dao.CityDao
import com.example.skywise.data.local.dao.TripDao
import com.example.skywise.data.local.dao.WeatherCacheDao
import com.example.skywise.data.local.entity.CityEntity
import com.example.skywise.data.local.entity.TripEntity
import com.example.skywise.data.local.entity.WeatherCacheEntity

@Database(
    entities = [
        CityEntity::class,
        TripEntity::class,
        WeatherCacheEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SkywiseDatabase : RoomDatabase() {

    abstract fun cityDao(): CityDao

    abstract fun tripDao(): TripDao

    abstract fun weatherCacheDao(): WeatherCacheDao
}
