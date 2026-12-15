package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.CalendarEvent
import com.lifeos.domain.model.FocusBlock
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: CalendarEvent): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<CalendarEvent>)
    
    @Query("SELECT * FROM CalendarEvent WHERE startDateTime BETWEEN :start AND :end ORDER BY startDateTime ASC")
    suspend fun getEventsInRange(start: Long, end: Long): List<CalendarEvent>
    
    @Query("SELECT * FROM CalendarEvent WHERE startDateTime >= :now ORDER BY startDateTime ASC LIMIT :limit")
    suspend fun getUpcomingEvents(now: Long, limit: Int): List<CalendarEvent>
    
    @Query("SELECT * FROM CalendarEvent ORDER BY startDateTime ASC")
    fun observeAllEvents(): Flow<List<CalendarEvent>>
    
    @Update
    suspend fun update(event: CalendarEvent): Int
    
    @Delete
    suspend fun delete(event: CalendarEvent): Int
    
    @Query("DELETE FROM CalendarEvent WHERE id = :id")
    suspend fun deleteById(id: String): Int
    
    @Query("SELECT * FROM CalendarEvent WHERE id = :id")
    suspend fun getById(id: String): CalendarEvent?

    suspend fun getEventsForDate(accountId: String, date: java.time.LocalDate): List<CalendarEvent> {
        val start = date.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() - 1
        return getEventsInRange(start, end)
    }

    suspend fun getEventsInRange(accountId: String, start: java.time.LocalDate, end: java.time.LocalDate): List<CalendarEvent> {
        val startMs = start.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endMs = end.plusDays(1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() - 1
        return getEventsInRange(startMs, endMs)
    }
}

@Dao
interface FocusBlockDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(block: FocusBlock): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(blocks: List<FocusBlock>)
    
    @Query("SELECT * FROM FocusBlock WHERE startTime BETWEEN :start AND :end ORDER BY startTime ASC")
    suspend fun getBlocksInRange(start: Long, end: Long): List<FocusBlock>
    
    @Query("SELECT * FROM FocusBlock WHERE date = :date ORDER BY startTime ASC")
    suspend fun getBlocksForDate(date: Long): List<FocusBlock>
    
    @Query("SELECT * FROM FocusBlock WHERE taskId = :taskId")
    suspend fun getBlocksForTask(taskId: String): List<FocusBlock>
    
    @Update
    suspend fun update(block: FocusBlock): Int
    
    @Delete
    suspend fun delete(block: FocusBlock): Int
    
    @Query("DELETE FROM FocusBlock WHERE taskId = :taskId")
    suspend fun deleteByTaskId(taskId: String): Int
}
