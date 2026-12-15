package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeos.domain.model.HealthMetricType
import com.lifeos.domain.model.HealthVital
import com.lifeos.domain.model.SleepSession
import com.lifeos.domain.model.WorkoutSession
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthVitalDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(vital: HealthVital): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(vitals: List<HealthVital>)
    
    @Query("SELECT * FROM HealthVital WHERE metricType = :type AND timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getVitalsByTypeAndRange(type: String, start: Long, end: Long): List<HealthVital>
    
    @Query("SELECT * FROM HealthVital WHERE metricType = :type ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestVital(type: String): HealthVital?
    
    @Query("SELECT * FROM HealthVital WHERE metricType = :type ORDER BY timestamp DESC LIMIT :limit")
    fun observeVitals(type: String, limit: Int): Flow<List<HealthVital>>
    
    @Query("DELETE FROM HealthVital WHERE timestamp < :cutoff")
    suspend fun deleteOldVitals(cutoff: Long): Int
}

// Sleep DAO
@Dao
interface SleepSessionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(session: SleepSession): Long
    
    @Query("SELECT * FROM SleepSession WHERE startTime BETWEEN :start AND :end ORDER BY startTime DESC")
    suspend fun getSessionsInRange(start: Long, end: Long): List<SleepSession>
    
    @Query("SELECT * FROM SleepSession ORDER BY startTime DESC LIMIT :limit")
    suspend fun getRecentSessions(limit: Int): List<SleepSession>
}

// Workout DAO
@Dao
interface WorkoutSessionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(session: WorkoutSession): Long
    
    @Query("SELECT * FROM WorkoutSession WHERE startTime BETWEEN :start AND :end ORDER BY startTime DESC")
    suspend fun getSessionsInRange(start: Long, end: Long): List<WorkoutSession>
    
    @Query("SELECT * FROM WorkoutSession ORDER BY startTime DESC LIMIT :limit")
    suspend fun getRecentSessions(limit: Int): List<WorkoutSession>
}
