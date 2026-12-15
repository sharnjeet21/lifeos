package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

@Entity(tableName = "AIVectorEntry")
data class AIVectorEntry(

 @PrimaryKey

 val id: Long = 0,
    val timestamp: Instant = Instant.now(),
    val content: String,
    val contentHash: String,
    val embedding: FloatArray,
    val sourceType: VectorSourceType,
    val sourceId: String,
    val metadata: Map<String, String> = emptyMap(),
    // Non-persisted field for similarity score
    val similarity: Float = 0f
)

enum class VectorSourceType {
    LIFELOG, CALENDAR, MESSAGE, NOTE, EMAIL, DOCUMENT, CONVERSATION,
    HEALTH, FINANCE, FOCUS, CONTEXT, SAFETY, DEVICE, LOCATION,
    HABIT, NUTRITION, MEDITATION, SOCIAL, TRAVEL, LEARNING, HOME, SCHEDULER, BACKUP, VOICE
}

@Entity(tableName = "AIChatMessage")
data class AIChatMessage(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val sessionId: String,
    val role: ChatRole,
    val content: String,
    val timestamp: Instant = Instant.now(),
    val citations: List<AICitation> = emptyList(),
    val modelUsed: String,
    val tokensUsed: Int?
)

data class AICitation(
    val sourceType: VectorSourceType,
    val sourceId: String,
    val excerpt: String,
    val relevanceScore: Float
)

data class AIContextPrompt(
    val systemPrompt: String,
    val userQuery: String,
    val retrievedContext: List<AIVectorEntry>,
    val maxTokens: Int = 2048,
    val temperature: Float = 0.7f,
    val includeTimestamp: Boolean = true
)

data class AIResponse(
    val content: String,
    val citations: List<AICitation>,
    val modelUsed: String,
    val tokensUsed: Int,
    val latencyMs: Long
)

@Entity(tableName = "PromptTemplate")
data class PromptTemplate(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val name: String,
    val description: String,
    val systemPrompt: String,
    val userPromptTemplate: String,
    val requiredVariables: List<String> = emptyList(),
    val category: PromptCategory
)

enum class PromptCategory {
    SUMMARIZATION, PLANNING, ANALYSIS, CREATIVE, CODING, HEALTH, FINANCE, PRODUCTIVITY
}

enum class ChatRole {
    USER, ASSISTANT, SYSTEM, TOOL
}
