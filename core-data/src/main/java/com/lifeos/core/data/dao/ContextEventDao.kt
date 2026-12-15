package com.lifeos.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.lifeos.domain.model.ContextEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface ContextEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: ContextEvent): Long
    
    @Query("SELECT * FROM context_events ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentEvents(limit: Int): List<ContextEvent>
    
    @Query("SELECT * FROM context_events WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getEventsInRange(start: Long, end: Long): List<ContextEvent>
    
    @Query("SELECT * FROM context_events WHERE context_type = :type ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getEventsByType(type: String, limit: Int): List<ContextEvent>
    
    @Query("SELECT * FROM context_events ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestEvent(): ContextEvent?
    
    @Query("DELETE FROM context_events WHERE timestamp < :cutoff")
    suspend fun deleteOldEvents(cutoff: Long): Int
    
    @Query("SELECT * FROM context_events ORDER BY timestamp DESC LIMIT 1")
    fun observeCurrentContext(): Flow<ContextEvent>
}
