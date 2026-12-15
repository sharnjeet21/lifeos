package com.lifeos.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeos.domain.model.FocusBlock
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusBlockDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(block: FocusBlock): Long
    
    @Query("SELECT * FROM focus_blocks WHERE start_time BETWEEN :start AND :end ORDER BY start_time ASC")
    suspend fun getBlocksInRange(start: Long, end: Long): List<FocusBlock>
    
    @Query("SELECT * FROM focus_blocks WHERE status = 'ACTIVE' ORDER BY start_time ASC LIMIT 1")
    suspend fun getActiveBlock(): FocusBlock?
    
    @Query("SELECT * FROM focus_blocks WHERE status = 'ACTIVE' ORDER BY start_time ASC LIMIT 1")
    fun observeActiveBlock(): Flow<FocusBlock?>
    
    suspend fun update(block: FocusBlock): Int
}
