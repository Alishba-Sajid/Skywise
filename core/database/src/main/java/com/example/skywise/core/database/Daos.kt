package com.example.skywise.core.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {
    @Query("SELECT * FROM saved_cities ORDER BY isDefault DESC, savedAt DESC")
    fun observeCities(): Flow<List<SavedCityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(city: SavedCityEntity)

    @Query("DELETE FROM saved_cities WHERE `key` = :key")
    suspend fun deleteByKey(key: String)

    @Query("UPDATE saved_cities SET isDefault = 0")
    suspend fun clearDefault()

    @Query("UPDATE saved_cities SET isDefault = 1 WHERE `key` = :key")
    suspend fun markDefault(key: String)

    @Transaction
    suspend fun setDefault(key: String) {
        clearDefault()
        markDefault(key)
    }
}

@Dao
interface WeatherCacheDao {
    @Query("SELECT * FROM weather_cache WHERE cityKey = :key LIMIT 1")
    suspend fun get(key: String): WeatherCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WeatherCacheEntity)
}

@Dao
interface TripDao {
    @Query("SELECT * FROM trips ORDER BY startDate DESC, id DESC")
    fun observeTrips(): Flow<List<TripEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TripEntity)

    @Query("DELETE FROM trips WHERE id = :id")
    suspend fun delete(id: Long)
}
