package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeos.domain.model.TimelineEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface TimelineEntryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: TimelineEntry): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entries: List<TimelineEntry>)
    
    @Query("SELECT * FROM TimelineEntry WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp ASC")
    suspend fun getEntriesInRange(start: Long, end: Long): List<TimelineEntry>
    
    @Query("SELECT * FROM TimelineEntry ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentEntries(limit: Int): List<TimelineEntry>
    
    @Query("SELECT * FROM TimelineEntry ORDER BY timestamp ASC")
    fun observeEntries(): Flow<List<TimelineEntry>>
}
