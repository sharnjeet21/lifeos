package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import com.lifeos.domain.model.VoiceNote
import com.lifeos.domain.model.VectorSourceType
import kotlinx.coroutines.flow.Flow

@Dao
interface VoiceNoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: VoiceNote): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<VoiceNote>)

    @Query("SELECT * FROM VoiceNote WHERE id = :id")
    suspend fun getById(id: String): VoiceNote?

    @Query("SELECT * FROM VoiceNote WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getNotesInRange(start: Long, end: Long): List<VoiceNote>

    @Query("SELECT * FROM VoiceNote WHERE sourceType = :sourceType ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getNotesBySourceType(sourceType: VectorSourceType, limit: Int): List<VoiceNote>

    @Query("SELECT * FROM VoiceNote ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecentNotes(limit: Int): Flow<List<VoiceNote>>

    @Query("SELECT * FROM VoiceNote WHERE transcript LIKE '%' || :query || '%' ORDER BY timestamp DESC LIMIT :limit")
    suspend fun searchNotes(query: String, limit: Int): List<VoiceNote>

    @Query("SELECT * FROM VoiceNote WHERE tags LIKE '%' || :tag || '%' ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getNotesByTag(tag: String, limit: Int): List<VoiceNote>

    @Update
    suspend fun update(note: VoiceNote): Int

    @Delete
    suspend fun delete(note: VoiceNote): Int

    @Query("DELETE FROM VoiceNote WHERE timestamp < :cutoff")
    suspend fun deleteOldNotes(cutoff: Long): Int
}