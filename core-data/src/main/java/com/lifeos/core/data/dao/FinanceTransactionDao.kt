package com.lifeos.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeos.domain.model.FinanceTransaction
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceTransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: FinanceTransaction): Long
    
    @Query("SELECT * FROM finance_transactions WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getTransactionsInRange(start: Long, end: Long): List<FinanceTransaction>
    
    @Query("SELECT * FROM finance_transactions WHERE category = :category AND timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getTransactionsByCategory(category: String, start: Long, end: Long): List<FinanceTransaction>
    
    @Query("SELECT * FROM finance_transactions ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecentTransactions(limit: Int): Flow<List<FinanceTransaction>>
    
    @Query("SELECT * FROM finance_transactions WHERE is_recurring = 1 ORDER BY timestamp DESC")
    suspend fun getRecurringTransactions(): List<FinanceTransaction>
    
    @Query("SELECT SUM(amount) FROM finance_transactions WHERE amount > 0 AND timestamp BETWEEN :start AND :end")
    suspend fun getTotalIncome(start: Long, end: Long): Double?
    
    @Query("SELECT SUM(ABS(amount)) FROM finance_transactions WHERE amount < 0 AND timestamp BETWEEN :start AND :end")
    suspend fun getTotalExpense(start: Long, end: Long): Double?
    
    @Query("SELECT category, SUM(ABS(amount)) as total FROM finance_transactions WHERE amount < 0 AND timestamp BETWEEN :start AND :end GROUP BY category ORDER BY total DESC")
    suspend fun getExpenseByCategory(start: Long, end: Long): List<CategoryTotal>
    
    @Query("SELECT merchant, SUM(ABS(amount)) as total, COUNT(*) as count FROM finance_transactions WHERE amount < 0 AND merchant IS NOT NULL AND timestamp BETWEEN :start AND :end GROUP BY merchant ORDER BY total DESC LIMIT 10")
    suspend fun getTopMerchants(start: Long, end: Long): List<MerchantTotal>
    
    suspend fun update(transaction: FinanceTransaction): Int
    
    data class CategoryTotal(val category: String, val total: Double)
    data class MerchantTotal(val merchant: String, val total: Double, val count: Int)
}
