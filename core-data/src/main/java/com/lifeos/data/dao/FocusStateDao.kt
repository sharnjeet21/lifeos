package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lifeos.domain.model.FocusState
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusStateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(state: FocusState): Long
    
    @Query("SELECT * FROM FocusState WHERE id = 1")
    suspend fun getState(): FocusState?
    
    @Update
    suspend fun update(state: FocusState): Int
}
