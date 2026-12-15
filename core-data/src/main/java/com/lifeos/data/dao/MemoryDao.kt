package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.Memory
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(memory: Memory): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(memories: List<Memory>)
    
    @Query("SELECT * FROM Memory ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentMemories(limit: Int): List<Memory>
    
    @Query("SELECT * FROM Memory WHERE isFavorite = 1 ORDER BY timestamp DESC")
    suspend fun getFavorites(): List<Memory>
    
    @Query("SELECT * FROM Memory ORDER BY timestamp DESC")
    fun observeMemories(): Flow<List<Memory>>
    
    @Update
    suspend fun update(memory: Memory): Int
    
    @Delete
    suspend fun delete(memory: Memory): Int
    
    @Query("DELETE FROM Memory WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
