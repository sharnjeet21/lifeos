package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lifeos.domain.model.SOSConfiguration

@Dao
interface SOSConfigurationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(config: SOSConfiguration): Long
    
    @Query("SELECT * FROM SOSConfiguration WHERE id = 1")
    suspend fun getConfig(): SOSConfiguration?
    
    @Update
    suspend fun update(config: SOSConfiguration): Int
}
