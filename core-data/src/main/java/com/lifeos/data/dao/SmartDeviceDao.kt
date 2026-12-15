package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.SmartDevice
import kotlinx.coroutines.flow.Flow

@Dao
interface SmartDeviceDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(device: SmartDevice): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(devices: List<SmartDevice>)
    
    @Query("SELECT * FROM SmartDevice WHERE isConnected = 1 ORDER BY name ASC")
    suspend fun getConnectedDevices(): List<SmartDevice>
    
    @Query("SELECT * FROM SmartDevice ORDER BY name ASC")
    suspend fun getAllDevices(): List<SmartDevice>
    
    @Query("SELECT * FROM SmartDevice ORDER BY name ASC")
    fun observeDevices(): Flow<List<SmartDevice>>
    
    @Update
    suspend fun update(device: SmartDevice): Int
    
    @Delete
    suspend fun delete(device: SmartDevice): Int
    
    @Query("DELETE FROM SmartDevice WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
