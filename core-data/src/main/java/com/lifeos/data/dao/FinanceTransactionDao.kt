package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lifeos.domain.model.FinanceTransaction
import com.lifeos.domain.model.Budget
import com.lifeos.domain.model.TransactionCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceTransactionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(transaction: FinanceTransaction): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(transactions: List<FinanceTransaction>)
    
    @Query("SELECT * FROM FinanceTransaction WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getTransactionsInRange(start: Long, end: Long): List<FinanceTransaction>
    
    @Query("SELECT * FROM FinanceTransaction WHERE category = :category AND timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getTransactionsByCategory(category: String, start: Long, end: Long): List<FinanceTransaction>
    
    @Query("SELECT * FROM FinanceTransaction ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecentTransactions(limit: Int): Flow<List<FinanceTransaction>>
    
    @Query("SELECT * FROM FinanceTransaction WHERE isRecurring = 1 AND recurringRule IS NOT NULL ORDER BY timestamp DESC")
    suspend fun getRecurringTransactions(): List<FinanceTransaction>
    
    @Query("SELECT SUM(amount) FROM FinanceTransaction WHERE type = 'INCOME' AND timestamp BETWEEN :start AND :end")
    suspend fun getTotalIncome(start: Long, end: Long): Double?
    
    @Query("SELECT SUM(amount) FROM FinanceTransaction WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end")
    suspend fun getTotalExpense(start: Long, end: Long): Double?
    
    @Query("SELECT category, SUM(amount) as total FROM FinanceTransaction WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end GROUP BY category ORDER BY total DESC")
    suspend fun getExpensesByCategory(start: Long, end: Long): List<CategoryTotal>
    
    @Query("SELECT merchant, SUM(amount) as total FROM FinanceTransaction WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end GROUP BY merchant ORDER BY total DESC LIMIT 10")
    suspend fun getTopMerchants(start: Long, end: Long): List<MerchantTotal>
    
    @Update
    suspend fun update(transaction: FinanceTransaction): Int
    
    @Query("DELETE FROM FinanceTransaction WHERE id = :id")
    suspend fun deleteById(id: Long): Int
    
    data class CategoryTotal(val category: String, val total: Double)
    data class MerchantTotal(val merchant: String, val total: Double)
}

@Dao
interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(budget: Budget): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(budgets: List<Budget>)
    
    @Query("SELECT * FROM Budget WHERE isActive = 1 AND periodStart <= :now AND periodEnd >= :now")
    suspend fun getActiveBudgets(now: Long): List<Budget>
    
    @Query("SELECT * FROM Budget WHERE periodStart BETWEEN :start AND :end")
    suspend fun getBudgetsInPeriod(start: Long, end: Long): List<Budget>
    
    @Update
    suspend fun update(budget: Budget): Int
    
    @Query("DELETE FROM Budget WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
