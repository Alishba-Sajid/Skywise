package com.example.skywise.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.skywise.data.local.entity.CityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCity(city: CityEntity)

    @Query("SELECT * FROM saved_cities ORDER BY name ASC")
    fun getSavedCities(): Flow<List<CityEntity>>

    @Query(
        "DELETE FROM saved_cities WHERE latitude = :latitude AND longitude = :longitude"
    )
    suspend fun deleteCity(latitude: Double, longitude: Double)
}
