package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeos.domain.model.FallDetectionConfig

@Dao
interface FallDetectionConfigDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(config: FallDetectionConfig): Long
    
    @Query("SELECT * FROM FallDetectionConfig LIMIT 1")
    suspend fun getConfig(): FallDetectionConfig?
}
