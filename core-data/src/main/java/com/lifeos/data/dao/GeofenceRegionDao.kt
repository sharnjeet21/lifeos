package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.GeofenceRegion
import kotlinx.coroutines.flow.Flow

@Dao
interface GeofenceRegionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(region: GeofenceRegion): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(regions: List<GeofenceRegion>)
    
    @Query("SELECT * FROM GeofenceRegion WHERE isActive = 1 ORDER BY name ASC")
    suspend fun getActiveRegions(): List<GeofenceRegion>
    
    @Query("SELECT * FROM GeofenceRegion ORDER BY name ASC")
    suspend fun getAllRegions(): List<GeofenceRegion>
    
    @Update
    suspend fun update(region: GeofenceRegion): Int
    
    @Delete
    suspend fun delete(region: GeofenceRegion): Int
    
    @Query("DELETE FROM GeofenceRegion WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
