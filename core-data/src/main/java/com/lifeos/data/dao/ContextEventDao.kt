package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeos.domain.model.ContextEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface ContextEventDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(event: ContextEvent): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(events: List<ContextEvent>)
    
    @Query("SELECT * FROM ContextEvent ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentEvents(limit: Int): List<ContextEvent>
    
    @Query("SELECT * FROM ContextEvent ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecentEvents(limit: Int): Flow<List<ContextEvent>>
    
    @Query("SELECT * FROM ContextEvent WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getEventsInRange(start: Long, end: Long): List<ContextEvent>
    
    @Query("SELECT * FROM ContextEvent WHERE contextType = :type ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getEventsByType(type: String, limit: Int): List<ContextEvent>
    
    @Query("DELETE FROM ContextEvent WHERE timestamp < :cutoff")
    suspend fun deleteOldEvents(cutoff: Long): Int
    
    @Query("SELECT * FROM ContextEvent ORDER BY timestamp DESC LIMIT 1")
    fun observeLatestEvent(): Flow<ContextEvent?>
}
