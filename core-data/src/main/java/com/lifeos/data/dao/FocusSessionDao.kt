package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lifeos.domain.model.FocusSession
import com.lifeos.domain.model.FocusSettings
import com.lifeos.domain.model.AppUsageStats
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(session: FocusSession): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(sessions: List<FocusSession>)
    
    @Query("SELECT * FROM FocusSession WHERE startTime BETWEEN :start AND :end ORDER BY startTime DESC")
    suspend fun getSessionsInRange(start: Long, end: Long): List<FocusSession>
    
    @Query("SELECT * FROM FocusSession WHERE endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    suspend fun getActiveSession(): FocusSession?
    
    @Query("SELECT * FROM FocusSession WHERE endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    fun observeActiveSession(): Flow<FocusSession?>
    
    @Update
    suspend fun update(session: FocusSession): Int
    
    @Query("SELECT SUM(actualDurationMinutes) FROM FocusSession WHERE date(startTime/1000, 'unixepoch') = date(:date/1000, 'unixepoch') AND isCompleted = 1")
    suspend fun getDailyFocusMinutes(date: Long): Int?
    
    @Query("SELECT COUNT(*) FROM FocusSession WHERE date(startTime/1000, 'unixepoch') = date(:date/1000, 'unixepoch') AND isCompleted = 1")
    suspend fun getDailySessionsCompleted(date: Long): Int
}

@Dao
interface FocusSettingsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(settings: FocusSettings): Long
    
    @Query("SELECT * FROM FocusSettings WHERE id = 1")
    suspend fun getSettings(): FocusSettings?
    
    @Query("SELECT * FROM FocusSettings WHERE id = 1")
    fun observeSettings(): Flow<FocusSettings?>
}

@Dao
interface AppUsageStatsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stats: AppUsageStats): Long
    
    @Query("SELECT * FROM AppUsageStats WHERE lastTimeUsed BETWEEN :start AND :end ORDER BY totalTimeMs DESC")
    suspend fun getStatsInRange(start: Long, end: Long): List<AppUsageStats>
    
    @Query("SELECT * FROM AppUsageStats ORDER BY totalTimeMs DESC LIMIT :limit")
    suspend fun getTopApps(limit: Int): List<AppUsageStats>
}
