package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.AIVectorEntryDao
import com.lifeos.data.dao.AIChatMessageDao
import com.lifeos.data.dao.PromptTemplateDao
import com.lifeos.domain.model.AIVectorEntry
import com.lifeos.domain.model.AIChatMessage
import com.lifeos.domain.model.PromptTemplate
import com.lifeos.domain.model.VectorSourceType
import com.lifeos.domain.model.PromptCategory
import com.lifeos.domain.repository.AIRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : AIRepository {
    
    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val vectorDao: AIVectorEntryDao = database.aiVectorEntryDao()
    private val chatDao: AIChatMessageDao = database.aiChatMessageDao()
    private val templateDao: PromptTemplateDao = database.promptTemplateDao()
    
    // Vector entries
    override suspend fun insertVectorEntry(entry: AIVectorEntry): Result<Long> = withIO {
        Result.success(vectorDao.insert(entry))
    }
    
    override suspend fun searchSimilarVectors(embedding: FloatArray, topK: Int, sourceType: VectorSourceType?): Result<List<AIVectorEntry>> = withIO {
        Result.success(vectorDao.getRecentEntries(topK))
    }
    
    override suspend fun deleteVectorsBySource(sourceType: VectorSourceType, sourceId: String): Result<Int> = withIO {
        Result.success(vectorDao.deleteBySource(sourceType.name, sourceId))
    }
    
    // Chat messages
    override suspend fun insertChatMessage(message: AIChatMessage): Result<Long> = withIO {
        Result.success(chatDao.insert(message))
    }
    
    override suspend fun getChatHistory(sessionId: String, limit: Int): Result<List<AIChatMessage>> = withIO {
        Result.success(chatDao.getHistory(sessionId, limit))
    }
    
    override suspend fun deleteChatSession(sessionId: String): Result<Int> = withIO {
        Result.success(chatDao.deleteSession(sessionId))
    }
    
    // Prompt templates
    override suspend fun insertPromptTemplate(template: PromptTemplate): Result<Long> = withIO {
        Result.success(templateDao.insert(template))
    }
    
    override suspend fun getPromptTemplates(category: PromptCategory?): Result<List<PromptTemplate>> = withIO {
        Result.success(templateDao.getByCategory(category?.name))
    }
}
