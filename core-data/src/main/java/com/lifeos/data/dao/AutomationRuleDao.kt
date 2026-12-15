package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.AutomationRule
import com.lifeos.domain.model.AutomationExecution
import kotlinx.coroutines.flow.Flow

@Dao
interface AutomationRuleDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(rule: AutomationRule): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(rules: List<AutomationRule>)
    
    @Query("SELECT * FROM AutomationRule ORDER BY createdAt DESC")
    suspend fun getAllRules(): List<AutomationRule>
    
    @Query("SELECT * FROM AutomationRule WHERE isEnabled = 1 ORDER BY createdAt DESC")
    suspend fun getEnabledRules(): List<AutomationRule>
    
    @Query("SELECT * FROM AutomationRule ORDER BY createdAt DESC")
    fun observeRules(): Flow<List<AutomationRule>>
    
    @Update
    suspend fun update(rule: AutomationRule): Int
    
    @Delete
    suspend fun delete(rule: AutomationRule): Int
    
    @Query("DELETE FROM AutomationRule WHERE id = :id")
    suspend fun deleteById(id: Long): Int
    
    @Query("SELECT * FROM AutomationRule WHERE id = :id")
    suspend fun getById(id: Long): AutomationRule?
}

@Dao
interface AutomationExecutionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(execution: AutomationExecution): Long
    
    @Query("SELECT * FROM AutomationExecution WHERE ruleId = :ruleId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getExecutionsForRule(ruleId: Long, limit: Int): List<AutomationExecution>
    
    @Query("SELECT * FROM AutomationExecution ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentExecutions(limit: Int): List<AutomationExecution>
    
    @Query("DELETE FROM AutomationExecution WHERE timestamp < :cutoff")
    suspend fun deleteOldExecutions(cutoff: Long): Int
    
    @Query("SELECT * FROM AutomationExecution WHERE success = 0 ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getFailedExecutions(limit: Int): List<AutomationExecution>
}
