package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.BreakReminder
import kotlinx.coroutines.flow.Flow

@Dao
interface BreakReminderDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(reminder: BreakReminder): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(reminders: List<BreakReminder>)
    
    @Query("SELECT * FROM BreakReminder WHERE isActive = 1 ORDER BY intervalMinutes ASC")
    suspend fun getActiveReminders(): List<BreakReminder>
    
    @Query("SELECT * FROM BreakReminder ORDER BY intervalMinutes ASC")
    suspend fun getAllReminders(): List<BreakReminder>
    
    @Update
    suspend fun update(reminder: BreakReminder): Int
    
    @Delete
    suspend fun delete(reminder: BreakReminder): Int
    
    @Query("DELETE FROM BreakReminder WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
