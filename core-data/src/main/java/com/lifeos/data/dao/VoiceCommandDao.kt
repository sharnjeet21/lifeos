package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import com.lifeos.domain.model.VoiceCommand
import com.lifeos.domain.model.VoiceCommandType
import kotlinx.coroutines.flow.Flow

@Dao
interface VoiceCommandDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(command: VoiceCommand): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(commands: List<VoiceCommand>)

    @Query("SELECT * FROM VoiceCommand WHERE id = :id")
    suspend fun getById(id: String): VoiceCommand?

    @Query("SELECT * FROM VoiceCommand WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getCommandsInRange(start: Long, end: Long): List<VoiceCommand>

    @Query("SELECT * FROM VoiceCommand WHERE type = :type ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getCommandsByType(type: VoiceCommandType, limit: Int): List<VoiceCommand>

    @Query("SELECT * FROM VoiceCommand WHERE executed = 0 ORDER BY timestamp DESC")
    suspend fun getPendingCommands(): List<VoiceCommand>

    @Query("SELECT * FROM VoiceCommand ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecentCommands(limit: Int): Flow<List<VoiceCommand>>

    @Query("SELECT * FROM VoiceCommand WHERE rawText LIKE '%' || :query || '%' ORDER BY timestamp DESC LIMIT :limit")
    suspend fun searchCommands(query: String, limit: Int): List<VoiceCommand>

    @Update
    suspend fun update(command: VoiceCommand): Int

    @Query("UPDATE VoiceCommand SET executed = 1, responseText = :response WHERE id = :id")
    suspend fun markExecuted(id: String, response: String): Int

    @Delete
    suspend fun delete(command: VoiceCommand): Int

    @Query("DELETE FROM VoiceCommand WHERE timestamp < :cutoff")
    suspend fun deleteOldCommands(cutoff: Long): Int
}