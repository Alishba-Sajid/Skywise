package com.example.skywise.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.skywise.core.database.entity.TripEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: TripEntity)

    @Query("SELECT * FROM saved_trips ORDER BY startDate ASC")
    fun getSavedTrips(): Flow<List<TripEntity>>

    @Delete
    suspend fun deleteTrip(trip: TripEntity)
}
