package com.lifeos.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeos.domain.model.Budget
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: Budget): Long
    
    @Query("SELECT * FROM budgets WHERE is_active = 1 AND start_date <= :now AND (end_date IS NULL OR end_date >= :now) ORDER BY start_date DESC")
    suspend fun getActiveBudgets(now: Long): List<Budget>
    
    @Query("UPDATE budgets SET spent = :spent WHERE id = :budgetId")
    suspend fun updateSpent(budgetId: Long, spent: Double): Int
    
    @Query("SELECT * FROM budgets WHERE category = :category AND is_active = 1 AND start_date <= :now AND (end_date IS NULL OR end_date >= :now) LIMIT 1")
    suspend fun getBudgetForCategory(category: String, now: Long): Budget?
}
