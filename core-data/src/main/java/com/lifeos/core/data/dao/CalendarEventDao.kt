package com.lifeos.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.lifeos.domain.model.CalendarEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: CalendarEvent): Long
    
    @Query("SELECT * FROM calendar_events WHERE start_time BETWEEN :start AND :end ORDER BY start_time ASC")
    suspend fun getEventsInRange(start: Long, end: Long): List<CalendarEvent>
    
    @Query("SELECT * FROM calendar_events WHERE start_time >= :now ORDER BY start_time ASC LIMIT :limit")
    suspend fun getUpcomingEvents(now: Long, limit: Int): List<CalendarEvent>
    
    @Query("SELECT * FROM calendar_events ORDER BY start_time ASC")
    fun observeAllEvents(): Flow<List<CalendarEvent>>
    
    suspend fun update(event: CalendarEvent): Int
    
    suspend fun delete(event: CalendarEvent): Int
    
    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteById(id: Long): Int
    
    @Query("SELECT * FROM calendar_events WHERE external_id = :externalId LIMIT 1")
    suspend fun getByExternalId(externalId: String): CalendarEvent?
    
    @Query("SELECT * FROM calendar_events WHERE is_auto_created = 1 AND start_time BETWEEN :start AND :end ORDER BY start_time ASC")
    suspend fun getAutoCreatedEvents(start: Long, end: Long): List<CalendarEvent>
}
