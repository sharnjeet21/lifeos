package com.lifeos.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeos.domain.model.HealthMetricType
import com.lifeos.domain.model.HealthVital
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthVitalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vital: HealthVital): Long
    
    @Query("SELECT * FROM health_vitals WHERE metric_type = :type AND timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getVitalsByTypeAndRange(type: String, start: Long, end: Long): List<HealthVital>
    
    @Query("SELECT * FROM health_vitals WHERE metric_type = :type ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestVital(type: String): HealthVital?
    
    @Query("SELECT * FROM health_vitals WHERE metric_type = :type ORDER BY timestamp DESC LIMIT :limit")
    fun observeVitals(type: String, limit: Int): Flow<List<HealthVital>>
}
