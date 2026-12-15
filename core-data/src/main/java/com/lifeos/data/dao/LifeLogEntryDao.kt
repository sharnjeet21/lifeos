package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import com.lifeos.domain.model.LifeLogEntry
import com.lifeos.domain.model.LifeLogType
import kotlinx.coroutines.flow.Flow

@Dao
interface LifeLogEntryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: LifeLogEntry): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entries: List<LifeLogEntry>)
    
    @Query("SELECT * FROM LifeLogEntry WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getEntriesInRange(start: Long, end: Long): List<LifeLogEntry>
    
    @Query("SELECT * FROM LifeLogEntry WHERE date(timestamp/1000, 'unixepoch') = date(:date/1000, 'unixepoch') ORDER BY timestamp DESC")
    suspend fun getEntriesByDate(date: Long): List<LifeLogEntry>
    
    @Query("SELECT * FROM LifeLogEntry WHERE type = :type ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getEntriesByType(type: String, limit: Int): List<LifeLogEntry>
    
    @Query("SELECT * FROM LifeLogEntry ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecentEntries(limit: Int): Flow<List<LifeLogEntry>>
    
    // Full-text search would use FTS5 in production
    @Query("SELECT * FROM LifeLogEntry WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY timestamp DESC LIMIT :limit")
    suspend fun searchByText(query: String, limit: Int): List<LifeLogEntry>
    
    @Delete
    suspend fun delete(entry: LifeLogEntry): Int
}
