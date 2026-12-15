package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.Investment
import kotlinx.coroutines.flow.Flow

@Dao
interface InvestmentDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(investment: Investment): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(investments: List<Investment>)
    
    @Query("SELECT * FROM Investment ORDER BY symbol ASC")
    suspend fun getAllInvestments(): List<Investment>
    
    @Query("SELECT * FROM Investment WHERE accountId = :accountId")
    suspend fun getInvestmentsByAccount(accountId: String): List<Investment>
    
    @Query("SELECT * FROM Investment ORDER BY symbol ASC")
    fun observeInvestments(): Flow<List<Investment>>
    
    @Update
    suspend fun update(investment: Investment): Int
    
    @Delete
    suspend fun delete(investment: Investment): Int
    
    @Query("DELETE FROM Investment WHERE id = :id")
    suspend fun deleteById(id: Long): Int
    
    @Query("UPDATE Investment SET currentPrice = :price WHERE id = :id")
    suspend fun updatePrice(id: Long, price: Double): Int
}
