package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeos.domain.model.EmergencyInfo

@Dao
interface EmergencyInfoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(info: EmergencyInfo): Long
    
    @Query("SELECT * FROM EmergencyInfo LIMIT 1")
    suspend fun getInfo(): EmergencyInfo?
}
