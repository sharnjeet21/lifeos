package com.lifeos.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeos.domain.model.SleepSession
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: SleepSession): Long
    
    @Query("SELECT * FROM sleep_sessions WHERE start_time BETWEEN :start AND :end ORDER BY start_time DESC")
    suspend fun getSessionsInRange(start: Long, end: Long): List<SleepSession>
    
    @Query("SELECT * FROM sleep_sessions ORDER BY start_time DESC LIMIT :limit")
    suspend fun getRecentSessions(limit: Int): List<SleepSession>
}
