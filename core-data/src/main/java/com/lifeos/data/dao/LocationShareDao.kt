package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.LocationShare
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationShareDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(share: LocationShare): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(shares: List<LocationShare>)
    
    @Query("SELECT * FROM LocationShare WHERE isActive = 1 ORDER BY timestamp DESC")
    suspend fun getActiveShares(): List<LocationShare>
    
    @Query("SELECT * FROM LocationShare ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentShares(limit: Int): List<LocationShare>
    
    @Update
    suspend fun update(share: LocationShare): Int
    
    @Delete
    suspend fun delete(share: LocationShare): Int
    
    @Query("DELETE FROM LocationShare WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
