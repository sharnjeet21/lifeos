package com.lifeos.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeos.domain.model.FocusSession
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: FocusSession): Long
    
    @Query("SELECT * FROM focus_sessions WHERE start_time BETWEEN :start AND :end ORDER BY start_time DESC")
    suspend fun getSessionsInRange(start: Long, end: Long): List<FocusSession>
    
    @Query("SELECT * FROM focus_sessions WHERE status = 'RUNNING' OR status = 'PAUSED' ORDER BY start_time DESC LIMIT 1")
    suspend fun getActiveSession(): FocusSession?
    
    @Query("SELECT * FROM focus_sessions WHERE status = 'RUNNING' OR status = 'PAUSED' ORDER BY start_time DESC LIMIT 1")
    fun observeActiveSession(): Flow<FocusSession?>
    
    suspend fun update(session: FocusSession): Int
    
    @Query("SELECT SUM(duration_minutes) FROM focus_sessions WHERE status = 'COMPLETED' AND date(start_time/1000, 'unixepoch') = date(:date/1000, 'unixepoch')")
    suspend fun getDailyFocusMinutes(date: Long): Int?
    
    @Query("SELECT * FROM focus_sessions WHERE status = 'COMPLETED' AND date(start_time/1000, 'unixepoch') = date(:date/1000, 'unixepoch')")
    suspend fun getDailySessionsCompleted(date: Long): List<FocusSession>
}
