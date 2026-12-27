package com.example.skywise.core.database.dao
import com.example.skywise.core.database.entity.SavedCityEntity

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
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
