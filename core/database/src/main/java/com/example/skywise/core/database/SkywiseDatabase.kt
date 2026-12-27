package com.example.skywise.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.skywise.core.database.dao.CityDao
import com.example.skywise.core.database.dao.TripDao
import com.example.skywise.core.database.dao.WeatherCacheDao
import com.example.skywise.core.database.entity.SavedCityEntity
import com.example.skywise.core.database.entity.TripEntity
import com.example.skywise.core.database.entity.WeatherCacheEntity

@Database(
    entities = [SavedCityEntity::class, WeatherCacheEntity::class, TripEntity::class],
    version = 2,
    exportSchema = false
)
abstract class SkywiseDatabase : RoomDatabase() {
    abstract fun cityDao(): CityDao
    abstract fun weatherCacheDao(): WeatherCacheDao
    abstract fun tripDao(): TripDao
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DELETE FROM weather_cache")
    }
}
