package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lifeos.domain.model.NotificationRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationRecordDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(record: NotificationRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<NotificationRecord>)

    @Query("SELECT * FROM NotificationRecord ORDER BY timestamp DESC")
    suspend fun getAll(): List<NotificationRecord>

    @Query("SELECT * FROM NotificationRecord WHERE isRead = 0 ORDER BY timestamp DESC")
    suspend fun getUnread(): List<NotificationRecord>

    @Query("SELECT * FROM NotificationRecord WHERE id = :id")
    suspend fun getById(id: String): NotificationRecord?

    @Update
    suspend fun update(record: NotificationRecord): Int

    @Query("DELETE FROM NotificationRecord WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("DELETE FROM NotificationRecord")
    suspend fun deleteAll(): Int

    @Query("SELECT * FROM NotificationRecord ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<NotificationRecord>>
}
