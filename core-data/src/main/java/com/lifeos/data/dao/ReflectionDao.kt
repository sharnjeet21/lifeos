package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.Reflection
import kotlinx.coroutines.flow.Flow

@Dao
interface ReflectionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(reflection: Reflection): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(reflections: List<Reflection>)
    
    @Query("SELECT * FROM Reflection ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentReflections(limit: Int): List<Reflection>
    
    @Query("SELECT * FROM Reflection WHERE type = :type ORDER BY timestamp DESC")
    suspend fun getReflectionsByType(type: String): List<Reflection>
    
    @Query("SELECT * FROM Reflection ORDER BY timestamp DESC")
    fun observeReflections(): Flow<List<Reflection>>
    
    @Update
    suspend fun update(reflection: Reflection): Int
    
    @Delete
    suspend fun delete(reflection: Reflection): Int
    
    @Query("DELETE FROM Reflection WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
