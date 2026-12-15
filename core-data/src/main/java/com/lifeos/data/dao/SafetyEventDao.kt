package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeos.domain.model.SafetyEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface SafetyEventDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(event: SafetyEvent): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(events: List<SafetyEvent>)
    
    @Query("SELECT * FROM SafetyEvent ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentEvents(limit: Int): List<SafetyEvent>
    
    @Query("SELECT * FROM SafetyEvent WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getEventsInRange(start: Long, end: Long): List<SafetyEvent>
    
    @Query("SELECT * FROM SafetyEvent WHERE type = :type ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getEventsByType(type: String, limit: Int): List<SafetyEvent>
    
    @Query("DELETE FROM SafetyEvent WHERE timestamp < :cutoff")
    suspend fun deleteOldEvents(cutoff: Long): Int
}
