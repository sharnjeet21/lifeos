package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import com.lifeos.domain.model.AIVectorEntry
import com.lifeos.domain.model.AIChatMessage
import com.lifeos.domain.model.PromptTemplate
import com.lifeos.domain.model.VectorSourceType
import kotlinx.coroutines.flow.Flow

@Dao
interface AIVectorEntryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: AIVectorEntry): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entries: List<AIVectorEntry>)
    
    @Query("SELECT * FROM AIVectorEntry WHERE sourceType = :sourceType AND sourceId = :sourceId")
    suspend fun getBySource(sourceType: String, sourceId: String): List<AIVectorEntry>
    
    @Query("DELETE FROM AIVectorEntry WHERE sourceType = :sourceType AND sourceId = :sourceId")
    suspend fun deleteBySource(sourceType: String, sourceId: String): Int
    
    @Query("SELECT * FROM AIVectorEntry ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentEntries(limit: Int): List<AIVectorEntry>
}

@Dao
interface AIChatMessageDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(message: AIChatMessage): Long
    
    @Query("SELECT * FROM AIChatMessage WHERE sessionId = :sessionId ORDER BY timestamp ASC LIMIT :limit")
    suspend fun getHistory(sessionId: String, limit: Int): List<AIChatMessage>
    
    @Query("SELECT * FROM AIChatMessage WHERE sessionId = :sessionId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastMessage(sessionId: String): AIChatMessage?
    
    @Query("DELETE FROM AIChatMessage WHERE sessionId = :sessionId")
    suspend fun deleteSession(sessionId: String): Int
}

@Dao
interface PromptTemplateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(template: PromptTemplate): Long
    
    @Query("SELECT * FROM PromptTemplate WHERE category = :category")
    suspend fun getByCategory(category: String?): List<PromptTemplate>
    
    @Query("SELECT * FROM PromptTemplate")
    suspend fun getAll(): List<PromptTemplate>
}
