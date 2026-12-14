package com.example.skywise.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.skywise.core.database.entity.WeatherCacheEntity

@Dao
interface WeatherCacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWeatherCache(cache: WeatherCacheEntity)

    @Query(
        """
        SELECT * FROM weather_cache
        WHERE latitude = :latitude AND longitude = :longitude
        LIMIT 1
        """
    )
    suspend fun getWeatherCache(
        latitude: Double,
        longitude: Double
    ): WeatherCacheEntity?

    @Query("DELETE FROM weather_cache")
    suspend fun clearWeatherCache()
}
