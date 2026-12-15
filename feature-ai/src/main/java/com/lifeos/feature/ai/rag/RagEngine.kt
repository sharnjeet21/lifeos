package com.lifeos.feature.ai.rag

import android.app.Application
import android.util.Log
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.ml.embedding.EmbeddingGenerator
import com.lifeos.ml.llm.LocalLLM
import com.lifeos.ml.vector.VectorDatabase
import com.lifeos.domain.model.AIChatMessage
import com.lifeos.domain.model.AIContextPrompt
import com.lifeos.domain.model.AIResponse
import com.lifeos.domain.model.AICitation
import com.lifeos.domain.model.AIVectorEntry
import com.lifeos.domain.model.ChatRole
import com.lifeos.domain.model.HealthMetricType
import com.lifeos.domain.model.PromptTemplate
import com.lifeos.domain.model.VectorSourceType
import com.lifeos.domain.repository.AIRepository
import com.lifeos.domain.repository.LifeLogRepository
import com.lifeos.domain.repository.CalendarRepository
import com.lifeos.domain.repository.FinanceRepository
import com.lifeos.domain.repository.HealthRepository
import com.lifeos.domain.repository.NotificationRepository
import com.lifeos.domain.repository.HabitRepository
import com.lifeos.domain.repository.NutritionRepository
import com.lifeos.domain.repository.MeditationRepository
import com.lifeos.domain.repository.SocialRepository
import com.lifeos.domain.repository.TravelRepository
import com.lifeos.domain.repository.LearningRepository
import com.lifeos.domain.repository.HomeRepository
import com.lifeos.domain.repository.SchedulerRepository
import com.lifeos.domain.repository.BackupRepository
import com.lifeos.domain.repository.VoiceRepository
import com.lifeos.domain.repository.SafetyRepository
import com.lifeos.domain.repository.FocusRepository
import com.lifeos.domain.repository.ContextRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

@Singleton
class RagEngine @Inject constructor(
    private val application: Application,
    private val embeddingGenerator: EmbeddingGenerator,
    private val localLLM: LocalLLM,
    private val vectorDatabase: VectorDatabase,
    private val aiRepository: AIRepository,
    private val lifeLogRepository: LifeLogRepository,
    private val calendarRepository: CalendarRepository,
    private val financeRepository: FinanceRepository,
    private val healthRepository: HealthRepository,
    private val notificationRepository: NotificationRepository,
    private val habitRepository: HabitRepository,
    private val nutritionRepository: NutritionRepository,
    private val meditationRepository: MeditationRepository,
    private val socialRepository: SocialRepository,
    private val travelRepository: TravelRepository,
    private val learningRepository: LearningRepository,
    private val homeRepository: HomeRepository,
    private val schedulerRepository: SchedulerRepository,
    private val backupRepository: BackupRepository,
    private val voiceRepository: VoiceRepository,
    private val safetyRepository: SafetyRepository,
    private val focusRepository: FocusRepository,
    private val contextRepository: ContextRepository,
    private val scope: CoroutineScope
) {
    // Chat state
    private val _currentSessionId = MutableStateFlow<String>(UUID.randomUUID().toString())
    val currentSessionId: StateFlow<String> = _currentSessionId
    
    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing
    
    private val _messages = MutableStateFlow<List<AIChatMessage>>(emptyList())
    val messages: StateFlow<List<AIChatMessage>> = _messages

    /** Ephemeral error from the last streaming run (null when healthy). */
    private val _streamError = MutableStateFlow<String?>(null)
    val streamError: StateFlow<String?> = _streamError
    
    // Initialize components — each component is initialized independently so one
    // failure never blocks the others. Every component has its own stub fallback,
    // so the chat always works even if some ML components can't load.
    suspend fun initialize(): Result<Unit> = withIO {
        android.util.Log.d("RagEngine", "initialize: starting component init")
        embeddingGenerator.initialize().let {
            if (it is Result.Failure) android.util.Log.w("RagEngine", "Embedding init failed: ${it.exception.message}")
        }
        localLLM.initialize().let {
            android.util.Log.d("RagEngine", "LLM init result: $it, isReady=${localLLM.isReady()}")
        }
        vectorDatabase.initialize().let {
            if (it is Result.Failure) android.util.Log.w("RagEngine", "VectorDB init failed: ${it.exception.message}")
        }
        android.util.Log.d("RagEngine", "initialize: done. embed=${embeddingGenerator.isReady()}, llm=${localLLM.isReady()}, vec=${vectorDatabase.isReady()}")
        // Index recent feature data into the vector DB so semantic search can find it
        indexFeatureData()
        Result.success(Unit)
    }

    /**
     * Indexes recent data from all feature modules into the vector database
     * so semantic search over past data works. Each source is bounded and
     * failures are swallowed so one broken module doesn't block the rest.
     */
    suspend fun indexFeatureData(): Result<Unit> = withContext(Dispatchers.IO) {
        if (!embeddingGenerator.isReady() || !vectorDatabase.isReady()) {
            Log.w("LifeOS-AI", "indexFeatureData: embedder or vector DB not ready, skipping")
            return@withContext Result.success(Unit)
        }
        val now = Instant.now()
        val weekAgo = now.minusSeconds(7 * 24 * 3600L)
        val today = LocalDate.now()
        val dayStart = today.atStartOfDay(ZoneId.systemDefault()).toInstant()
        val dayEnd = today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()
        var indexedCount = 0

        suspend fun indexEntry(sourceType: VectorSourceType, sourceId: String, content: String) {
            if (content.isBlank()) return
            try {
                val embeddingResult = embeddingGenerator.generateEmbedding(content)
                val embedding = embeddingResult.getOrNull() ?: return
                if (embedding.isEmpty()) return
                val entry = AIVectorEntry(
                    timestamp = now,
                    content = content,
                    contentHash = computeHash(content),
                    embedding = embedding,
                    sourceType = sourceType,
                    sourceId = sourceId,
                    metadata = emptyMap()
                )
                vectorDatabase.insert(entry)
                indexedCount++
            } catch (e: Exception) {
                Log.w("LifeOS-AI", "indexFeatureData: failed to index entry: ${e.message}")
            }
        }

        // Index recent lifelog entries
        try {
            lifeLogRepository.getEntries(weekAgo, now).getOrNull()?.take(10)?.forEach { entry ->
                indexEntry(VectorSourceType.LIFELOG, entry.id.toString(), "[Lifelog ${entry.type}] ${entry.title}: ${entry.description ?: ""}")
            }
        } catch (_: Exception) {}

        // Index recent calendar events
        try {
            calendarRepository.getEvents(dayStart, dayEnd.plusSeconds(7 * 24 * 3600L)).getOrNull()?.take(10)?.forEach { event ->
                indexEntry(VectorSourceType.CALENDAR, event.id, "[Calendar] ${event.title} at ${event.startDateTime} — ${event.description}")
            }
        } catch (_: Exception) {}

        // Index today's finance transactions
        try {
            financeRepository.getTransactions(dayStart, dayEnd).getOrNull()?.take(10)?.forEach { txn ->
                indexEntry(VectorSourceType.FINANCE, txn.id.toString(), "[Finance ${txn.type}] ${txn.amount} ${txn.currency} — ${txn.category} at ${txn.merchant ?: txn.description ?: ""}")
            }
        } catch (_: Exception) {}

        // Index recent health data
        try {
            healthRepository.getSleepSessions(weekAgo, now).getOrNull()?.take(3)?.forEach { sleep ->
                indexEntry(VectorSourceType.HEALTH, sleep.id, "[Sleep] ${sleep.totalDurationMinutes} min, score ${sleep.sleepScore ?: "N/A"}")
            }
            healthRepository.getWorkoutSessions(weekAgo, now).getOrNull()?.take(3)?.forEach { workout ->
                indexEntry(VectorSourceType.HEALTH, workout.id, "[Workout] ${workout.activityType} ${workout.durationSeconds / 60} min, ${workout.caloriesBurned ?: 0} kcal")
            }
        } catch (_: Exception) {}

        // Index today's habits
        try {
            val activeHabits = habitRepository.getActiveHabits().getOrNull() ?: emptyList()
            val todayStatus = habitRepository.getTodaysCompletionStatus().getOrNull() ?: emptyMap()
            activeHabits.take(10).forEach { habit ->
                val completed = todayStatus[habit.id] == true
                val streak = habitRepository.getHabitStreak(habit.id).getOrNull()
                indexEntry(VectorSourceType.HABIT, habit.id, "[Habit] ${habit.title}: ${if (completed) "completed" else "pending"} (streak: ${streak?.currentStreak ?: 0})")
            }
        } catch (_: Exception) {}

        // Index today's nutrition
        try {
            val meals = nutritionRepository.getMealsForDate(today).getOrNull() ?: emptyList()
            meals.take(5).forEach { meal ->
                indexEntry(VectorSourceType.NUTRITION, meal.id, "[Nutrition ${meal.mealType}] ${meal.foodItems.joinToString(", ") { it.foodName }} - ${meal.totalNutrients.calories.toInt()} kcal")
            }
        } catch (_: Exception) {}

        // Index recent meditation sessions
        try {
            meditationRepository.getRecentSessions(5).getOrNull()?.forEach { entry ->
                indexEntry(VectorSourceType.MEDITATION, entry.id, "[Meditation] session ${entry.sessionId} ${entry.durationMinutes} min on ${entry.date}")
            }
        } catch (_: Exception) {}

        // Index recent social interactions
        try {
            socialRepository.getRecentInteractions(5).getOrNull()?.forEach { interaction ->
                indexEntry(VectorSourceType.SOCIAL, interaction.id, "[Social] ${interaction.type.name} with ${interaction.contactId} at ${interaction.date}")
            }
        } catch (_: Exception) {}

        // Index upcoming trips
        try {
            travelRepository.getUpcomingTrips().getOrNull()?.take(3)?.forEach { trip ->
                indexEntry(VectorSourceType.TRAVEL, trip.id, "[Travel] ${trip.title} (${trip.startDate} to ${trip.endDate}) - ${trip.status.name}")
            }
        } catch (_: Exception) {}

        // Index active learning skills
        try {
            learningRepository.getActiveSkillTrees().getOrNull()?.take(3)?.forEach { skill ->
                indexEntry(VectorSourceType.LEARNING, skill.id, "[Learning] ${skill.title} - ${skill.category.name}")
            }
        } catch (_: Exception) {}

        Log.d("LifeOS-AI", "indexFeatureData: indexed $indexedCount entries")
        Result.success(Unit)
    }

    /**
     * Periodically re-indexes feature data (call this on a schedule, e.g. every hour).
     */
    fun startPeriodicIndexing(intervalMinutes: Long = 60) {
        scope.launch {
            while (true) {
                kotlinx.coroutines.delay(intervalMinutes * 60 * 1000L)
                indexFeatureData()
            }
        }
    }

    // Chat methods
    fun newChatSession() {
        _currentSessionId.value = UUID.randomUUID().toString()
        _messages.value = emptyList()
    }
    
    suspend fun sendMessage(content: String): Result<AIResponse> {
        // Ensure engine is initialized — await it so the LLM is actually ready before generating.
        // LocalLLM.initialize() now always returns success (stub fallback on failure),
        // so this is safe and guarantees generateResponse() won't hit the "not initialized" path.
        if (!embeddingGenerator.isReady() || !localLLM.isReady() || !vectorDatabase.isReady()) {
            Log.d("LifeOS-AI", "sendMessage: components not ready, initializing... embed=${embeddingGenerator.isReady()}, llm=${localLLM.isReady()}, vec=${vectorDatabase.isReady()}")
            initialize()
        }
        // Belt-and-suspenders: if the LLM still isn't ready (e.g. initialize() threw),
        // force-init it so generateResponse() falls through to the stub response.
        if (!localLLM.isReady()) {
            Log.d("LifeOS-AI", "sendMessage: LLM not ready, force init")
            localLLM.initialize()
        }

        _isProcessing.value = true
        val sessionId = _currentSessionId.value

        Log.d("LifeOS-AI", "sendMessage: entry, text='${content.take(60)}', session=$sessionId")

        // Save user message
        val userMessage = AIChatMessage(
            sessionId = sessionId,
            role = ChatRole.USER,
            content = content,
            timestamp = Instant.now(),
            modelUsed = "user",
            tokensUsed = null
        )
        val insertUserResult = aiRepository.insertChatMessage(userMessage)
        when (insertUserResult) {
            is Result.Failure -> {
                _isProcessing.value = false
                return Result.failure(insertUserResult.exception)
            }
            is Result.Success -> Unit
        }

        // Update local state
        val currentMessages = _messages.value
        _messages.value = currentMessages + userMessage

        // Retrieve relevant context using embeddings
        Log.d("LifeOS-AI", "sendMessage: generating embedding for query")
        val embeddingResult = embeddingGenerator.generateEmbedding(content)
        var contextEntries: List<AIVectorEntry> = emptyList()

        when (embeddingResult) {
            is Result.Success -> {
                val searchResult = vectorDatabase.searchSimilar(embeddingResult.value, 5)
                when (searchResult) {
                    is Result.Success -> {
                        contextEntries = searchResult.value
                        Log.d("LifeOS-AI", "sendMessage: vector search returned ${contextEntries.size} entries")
                    }
                    is Result.Failure -> Log.w("LifeOS-AI", "sendMessage: vector search failed: ${searchResult.exception.message}")
                    else -> Unit
                }
            }
            is Result.Failure -> Log.w("LifeOS-AI", "sendMessage: embedding failed: ${embeddingResult.exception.message}")
            else -> Unit
        }

        // Build context prompt — now includes live data from ALL app components
        Log.d("LifeOS-AI", "sendMessage: gathering live context")
        val liveContext = gatherLiveContext()
        // Include recent conversation history for conversational context
        val historyEntries = try {
            val history = aiRepository.getChatHistory(sessionId, 6).getOrNull() ?: emptyList()
            history.takeLast(6).map { msg ->
                AIVectorEntry(
                    timestamp = msg.timestamp,
                    content = "${msg.role.name.lowercase()}: ${msg.content}",
                    contentHash = computeHash("${msg.role.name}:${msg.content}"),
                    embedding = FloatArray(0),
                    sourceType = VectorSourceType.CONTEXT,
                    sourceId = msg.id,
                    metadata = emptyMap()
                )
            }
        } catch (e: Exception) {
            Log.w("LifeOS-AI", "sendMessage: failed to load history: ${e.message}")
            emptyList()
        }
        val allContext = (contextEntries + liveContext + historyEntries).distinctBy { it.contentHash }
        Log.d("LifeOS-AI", "sendMessage: total context entries=${allContext.size} (vector=${contextEntries.size}, live=${liveContext.size}, history=${historyEntries.size})")
        val contextPrompt = buildContextPrompt(content, allContext)

        // Generate response — LocalLLM.generateResponse now auto-initializes and falls back
        // to a stub on any error, so this should always return Success with real content.
        // Log readiness for diagnostics.
        Log.d("LifeOS-AI", "sendMessage: llmReady=${localLLM.isReady()}, generating response for: ${content.take(50)}")
        val responseResult = localLLM.generateResponse(contextPrompt)
        Log.d("LifeOS-AI", "sendMessage: responseResult is ${if (responseResult is Result.Success) "Success(contentLen=${responseResult.value.content.length}, model=${responseResult.value.modelUsed})" else "Failure: ${(responseResult as? Result.Failure)?.exception?.message}"}")
        val response = when (responseResult) {
            is Result.Success -> responseResult.value
            is Result.Failure -> {
                // This should never happen now, but if it does, provide a helpful message
                Log.e("LifeOS-AI", "generateResponse returned Failure: ${responseResult.exception.message}", responseResult.exception)
                AIResponse(
                    content = "I'm processing your request. Ask me about your schedule, health, finances, or recent activity!",
                    citations = emptyList(),
                    modelUsed = "fallback",
                    tokensUsed = 0,
                    latencyMs = 0
                )
            }
            else -> AIResponse(
                content = "I'm processing your request. Ask me about your schedule, health, finances, or recent activity!",
                citations = emptyList(),
                modelUsed = "fallback",
                tokensUsed = 0,
                latencyMs = 0
            )
        }

        // Save assistant message
        val assistantMessage = AIChatMessage(
            sessionId = sessionId,
            role = ChatRole.ASSISTANT,
            content = response.content,
            timestamp = Instant.now(),
            modelUsed = response.modelUsed,
            tokensUsed = response.tokensUsed
        )
        aiRepository.insertChatMessage(assistantMessage)

        // Update local state
        _messages.value = _messages.value + assistantMessage
        _isProcessing.value = false
        Log.d("LifeOS-AI", "sendMessage: done, isProcessing=false, messagesCount=${_messages.value.size}")

        return Result.success(response)
    }

    /**
     * Streaming version of sendMessage that updates the UI in real-time as tokens arrive.
     * Returns a Job that completes when streaming finishes.
     *
     * @param content The user message content
     * @param scope Optional CoroutineScope to launch the stream on. If not provided,
     *              uses the internal singleton scope (for backward compatibility with
     *              non-ViewModel callers like NotificationSummarizer).
     */
    fun sendMessageStream(content: String, scope: CoroutineScope? = null): Job {
        val launchScope = scope ?: this.scope
        return launchScope.launch {
            // Ensure engine is initialized
            if (!embeddingGenerator.isReady() || !localLLM.isReady() || !vectorDatabase.isReady()) {
                Log.d("LifeOS-AI", "sendMessageStream: components not ready, initializing... embed=${embeddingGenerator.isReady()}, llm=${localLLM.isReady()}, vec=${vectorDatabase.isReady()}")
                initialize()
            }
            if (!localLLM.isReady()) {
                Log.d("LifeOS-AI", "sendMessageStream: LLM not ready, force init")
                localLLM.initialize()
            }

            _isProcessing.value = true
            val sessionId = _currentSessionId.value

            Log.d("LifeOS-AI", "sendMessageStream: entry, text='${content.take(60)}', session=$sessionId")

            // Save user message
            val userMessage = AIChatMessage(
                sessionId = sessionId,
                role = ChatRole.USER,
                content = content,
                timestamp = Instant.now(),
                modelUsed = "user",
                tokensUsed = null
            )
            val insertUserResult = aiRepository.insertChatMessage(userMessage)
            when (insertUserResult) {
                is Result.Failure -> {
                    _isProcessing.value = false
                    return@launch
                }
                is Result.Success -> Unit
            }

            // Update local state with user message
            val currentMessages = _messages.value
            _messages.value = currentMessages + userMessage

            // Retrieve relevant context using embeddings
            Log.d("LifeOS-AI", "sendMessageStream: generating embedding for query")
            val embeddingResult = embeddingGenerator.generateEmbedding(content)
            var contextEntries: List<AIVectorEntry> = emptyList()

            when (embeddingResult) {
                is Result.Success -> {
                    val searchResult = vectorDatabase.searchSimilar(embeddingResult.value, 5)
                    when (searchResult) {
                        is Result.Success -> {
                            contextEntries = searchResult.value
                            Log.d("LifeOS-AI", "sendMessageStream: vector search returned ${contextEntries.size} entries")
                        }
                        is Result.Failure -> Log.w("LifeOS-AI", "sendMessageStream: vector search failed: ${searchResult.exception.message}")
                        else -> Unit
                    }
                }
                is Result.Failure -> Log.w("LifeOS-AI", "sendMessageStream: embedding failed: ${embeddingResult.exception.message}")
                else -> Unit
            }

            // Build conversation history from recent messages in this session (last 6 = 3 exchanges)
            // so the model can maintain conversational context like ChatGPT.
            val historyEntries = try {
                val history = aiRepository.getChatHistory(sessionId, 6).getOrNull() ?: emptyList()
                history.takeLast(6).map { msg ->
                    AIVectorEntry(
                        timestamp = msg.timestamp,
                        content = "${msg.role.name.lowercase()}: ${msg.content}",
                        contentHash = computeHash("${msg.role.name}:${msg.content}"),
                        embedding = FloatArray(0),
                        sourceType = VectorSourceType.CONTEXT,
                        sourceId = msg.id,
                        metadata = emptyMap()
                    )
                }
            } catch (e: Exception) {
                Log.w("LifeOS-AI", "sendMessageStream: failed to load history: ${e.message}")
                emptyList()
            }
            Log.d("LifeOS-AI", "sendMessageStream: history entries=${historyEntries.size}")

            // Build context prompt with live data
            Log.d("LifeOS-AI", "sendMessageStream: gathering live context")
            val liveContext = gatherLiveContext()
            val allContext = (contextEntries + liveContext + historyEntries).distinctBy { it.contentHash }
            Log.d("LifeOS-AI", "sendMessageStream: total context entries=${allContext.size} (vector=${contextEntries.size}, live=${liveContext.size})")
            val contextPrompt = buildContextPrompt(content, allContext)

            // Create empty assistant message placeholder
            var assistantMessage = AIChatMessage(
                sessionId = sessionId,
                role = ChatRole.ASSISTANT,
                content = "",
                timestamp = Instant.now(),
                modelUsed = "qwen2.5-0.5b-q4k-llamacpp-streaming",
                tokensUsed = 0
            )
            _messages.value = _messages.value + assistantMessage

            // Generate the response (non-streaming — the streaming path
            // (generateWithContextStream) crashes natively inside libllama.so
            // at llama_sampler_sample; the one-shot generateWithContext path works).
            var finalContent = ""
            var finalModelUsed = ""
            var finalTokensUsed = 0
            var finalLatencyMs = 0L
            var finalCitations: List<AICitation> = emptyList()
            var streamError: Throwable? = null

            val contextPromptForLLM = contextPrompt
            val generateResult = localLLM.generateResponse(contextPromptForLLM)

            when (generateResult) {
                is Result.Success -> {
                    val response = generateResult.value
                    finalContent = response.content
                    finalModelUsed = response.modelUsed
                    finalTokensUsed = response.tokensUsed
                    finalLatencyMs = response.latencyMs
                    if (response.citations.isNotEmpty()) {
                        finalCitations = response.citations
                    }
                    // Update the assistant message in place
                    assistantMessage = assistantMessage.copy(content = response.content)
                    val messages = _messages.value
                    if (messages.isNotEmpty() && messages.last().role == ChatRole.ASSISTANT) {
                        _messages.value = messages.dropLast(1) + assistantMessage
                    }
                    Log.d("LifeOS-AI", "sendMessageStream: generation done, contentLen=${response.content.length}")
                }
                is Result.Failure -> {
                    streamError = generateResult.exception
                    Log.e("LifeOS-AI", "Generation error: ${generateResult.exception.message}", generateResult.exception)
                }
            }

            // Save final message to database — only if the model actually produced
            // content. A failed/empty stream must NOT persist a fake assistant reply
            // (previously the literal "Error generating response"), because
            // loadHistory() reloads every persisted message verbatim when the
            // chat screen is re-entered.
            if (finalContent.isNotBlank()) {
                val finalMessage = AIChatMessage(
                    sessionId = sessionId,
                    role = ChatRole.ASSISTANT,
                    content = finalContent,
                    timestamp = Instant.now(),
                    citations = finalCitations,
                    modelUsed = finalModelUsed.ifBlank { "qwen2.5-0.5b-q4k-llamacpp-streaming" },
                    tokensUsed = finalTokensUsed
                )
                aiRepository.insertChatMessage(finalMessage)

                // Update local state with final message
                _messages.value = _messages.value.dropLast(1) + finalMessage
            } else {
                // Drop the in-memory placeholder; no assistant row is persisted.
                _messages.value = _messages.value.dropLast(1)
            }

            // Handle error state (in-memory only — never persisted as an assistant message)
            val error = streamError
            if (error != null) {
                _streamError.value = error.message ?: "Stream error"
                val errorMessage = AIChatMessage(
                    sessionId = sessionId,
                    role = ChatRole.SYSTEM,
                    content = "Stream error: ${error.message}",
                    timestamp = Instant.now(),
                    modelUsed = "system",
                    tokensUsed = null
                )
                _messages.value = _messages.value + errorMessage
            } else {
                _streamError.value = null
            }

            _isProcessing.value = false
            Log.d("LifeOS-AI", "sendMessageStream: done, isProcessing=false, messagesCount=${_messages.value.size}")
        }
    }

    private fun buildContextPrompt(userQuery: String, contextEntries: List<AIVectorEntry>): AIContextPrompt {
        return AIContextPrompt(
            // System prompt: friendly conversational chatbot + data insights when asked.
            // Context (if any) is passed separately via the `context` param, so the model
            // can use it for insights while still chatting naturally.
            systemPrompt = "You are LifeOS AI, a friendly personal assistant inside the LifeOS app. " +
                "Chat naturally like a helpful friend — answer greetings, small talk, and questions conversationally. " +
                "When the user asks about their data, life, health, finance, calendar, notes, or anything specific to their app, " +
                "use the provided context to give concrete, personal insights. " +
                "Keep answers short and clear.",
            userQuery = userQuery,
            retrievedContext = contextEntries,
            maxTokens = 256,
            temperature = 0.3f,
            includeTimestamp = true
        )
    }

    /**
     * Gathers live context from every LifeOS feature module so the AI chat
     * always has current data: notifications, notes/lifelog/memories,
     * calendar events, finance, and health. Failures in any single source
     * are swallowed so one broken module never blocks the chat.
     */
    private suspend fun gatherLiveContext(): List<AIVectorEntry> = withContext(Dispatchers.IO) {
        val now = Instant.now()
        val weekAgo = now.minusSeconds(7 * 24 * 3600L)
        val today = LocalDate.now()
        val dayStart = today.atStartOfDay(ZoneId.systemDefault()).toInstant()
        val dayEnd = today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()
        val entries = mutableListOf<AIVectorEntry>()

        fun add(sourceType: VectorSourceType, content: String) {
            if (content.isBlank()) return
            entries += AIVectorEntry(
                timestamp = now,
                content = content,
                contentHash = computeHash(content),
                embedding = FloatArray(0),
                sourceType = sourceType,
                sourceId = UUID.randomUUID().toString(),
                metadata = emptyMap()
            )
        }

        // Notifications (recent 20)
        try {
            val notes = notificationRepository.getAll().getOrNull()?.take(20) ?: emptyList()
            if (notes.isNotEmpty()) {
                add(VectorSourceType.CONTEXT, "[Notifications]\n" + notes.joinToString("\n") { "- ${it.appName}: ${it.title} — ${it.text}" })
            }
        } catch (_: Exception) {}

        // Lifelog entries / notes (last 7 days)
        try {
            val logs = lifeLogRepository.getEntries(weekAgo, now).getOrNull() ?: emptyList()
            logs.take(15).forEach { add(VectorSourceType.LIFELOG, "[Lifelog ${it.type}] ${it.title}: ${it.description ?: ""}") }
        } catch (_: Exception) {}

        // Memories
        try {
            val memories = lifeLogRepository.getMemories(weekAgo, now).getOrNull() ?: emptyList()
            memories.take(10).forEach { add(VectorSourceType.NOTE, "[Memory] ${it.title}: ${it.content}") }
        } catch (_: Exception) {}

        // Calendar events (today + next 7 days)
        try {
            val events = calendarRepository.getEvents(dayStart, dayEnd.plusSeconds(7 * 24 * 3600L)).getOrNull() ?: emptyList()
            events.take(15).forEach { add(VectorSourceType.CALENDAR, "[Calendar] ${it.title} at ${it.startDateTime} — ${it.description}") }
        } catch (_: Exception) {}

        // Finance (today's transactions + active budgets)
        try {
            val txns = financeRepository.getTransactions(dayStart, dayEnd).getOrNull() ?: emptyList()
            txns.take(15).forEach { add(VectorSourceType.FINANCE, "[Finance ${it.type}] ${it.amount} ${it.currency} — ${it.category} at ${it.merchant ?: it.description ?: ""}") }
            val budgets = financeRepository.getActiveBudgets().getOrNull() ?: emptyList()
            budgets.take(5).forEach { add(VectorSourceType.FINANCE, "[Budget] ${it.name} (${it.category}): limit ${it.amount}") }
        } catch (_: Exception) {}

        // Health (latest vitals + recent sleep/workouts)
        try {
            for (metric in HealthMetricType.entries.take(6)) {
                val latest = healthRepository.getLatestVital(metric).getOrNull()
                if (latest != null) add(VectorSourceType.HEALTH, "[Health ${metric.name}] ${latest.value} ${latest.unit} at ${latest.timestamp}")
            }
            val sleep = healthRepository.getSleepSessions(weekAgo, now).getOrNull() ?: emptyList()
            sleep.take(3).forEach { add(VectorSourceType.HEALTH, "[Sleep] ${it.totalDurationMinutes} min, score ${it.sleepScore ?: "N/A"}") }
            val workouts = healthRepository.getWorkoutSessions(weekAgo, now).getOrNull() ?: emptyList()
            workouts.take(3).forEach { add(VectorSourceType.HEALTH, "[Workout] ${it.activityType} ${it.durationSeconds / 60} min, ${it.caloriesBurned ?: 0} kcal") }
        } catch (_: Exception) {}

        // Habits (today's habits with completion status + current streaks)
        try {
            val activeHabits = habitRepository.getActiveHabits().getOrNull() ?: emptyList()
            val todayStatus = habitRepository.getTodaysCompletionStatus().getOrNull() ?: emptyMap()
            val streakEntries = mutableListOf<String>()
            activeHabits.take(10).forEach { habit ->
                val completed = todayStatus[habit.id] == true
                val streakResult = habitRepository.getHabitStreak(habit.id).getOrNull()
                val streakInfo = streakResult?.let { " (streak: ${it.currentStreak}/${it.longestStreak})" } ?: ""
                streakEntries.add("[Habit] ${habit.title}: ${if (completed) "✅ Done" else "⏳ Pending"}$streakInfo")
            }
            if (streakEntries.isNotEmpty()) {
                add(VectorSourceType.HABIT, streakEntries.joinToString("\n"))
            }
        } catch (_: Exception) {}

        // Nutrition (today's meals, calorie/macro totals)
        try {
            val today = LocalDate.now()
            val meals = nutritionRepository.getMealsForDate(today).getOrNull() ?: emptyList()
            val nutrientSummary = nutritionRepository.getDailyNutrientSummary(today).getOrNull()
            val waterIntake = nutritionRepository.getTodayWaterIntake().getOrNull() ?: 0
            val nutritionEntries = mutableListOf<String>()
            meals.take(5).forEach { meal ->
                nutritionEntries.add("[Nutrition ${meal.mealType}] ${meal.foodItems.joinToString(", ") { it.foodName }} - ${meal.totalNutrients.calories.toInt()} kcal")
            }
            if (nutrientSummary != null) {
                nutritionEntries.add("[Nutrition Total] ${nutrientSummary.calories.toInt()} kcal, P:${nutrientSummary.protein.toInt()}g C:${nutrientSummary.carbohydrates.toInt()}g F:${nutrientSummary.fat.toInt()}g")
            }
            nutritionEntries.add("[Nutrition Water] ${waterIntake} ml")
            if (nutritionEntries.isNotEmpty()) {
                add(VectorSourceType.NUTRITION, nutritionEntries.joinToString("\n"))
            }
        } catch (_: Exception) {}

        // Meditation (recent sessions, total minutes this week)
        try {
            val recentSessions = meditationRepository.getRecentSessions(5).getOrNull() ?: emptyList()
            val streak = meditationRepository.getCurrentStreak().getOrNull()
            val weeklyMinutes = meditationRepository.getTotalMinutesThisWeek().getOrNull() ?: 0
            val meditationEntries = mutableListOf<String>()
            recentSessions.forEach { entry ->
                meditationEntries.add("[Meditation] ${entry.durationMinutes} min on ${entry.date}")
            }
            meditationEntries.add("[Meditation Weekly] ${weeklyMinutes} min total${streak?.let { ", streak: ${it.currentStreak} days" } ?: ""}")
            if (meditationEntries.isNotEmpty()) {
                add(VectorSourceType.MEDITATION, meditationEntries.joinToString("\n"))
            }
        } catch (_: Exception) {}

        // Safety (emergency contacts count, recent SOS events)
        try {
            val contacts = safetyRepository.getEmergencyContacts().getOrNull() ?: emptyList()
            val recentEvents = safetyRepository.getSafetyEvents(weekAgo, now).getOrNull()?.take(5) ?: emptyList()
            val safetyEntries = mutableListOf<String>()
            safetyEntries.add("[Safety] ${contacts.size} emergency contacts")
            recentEvents.forEach { event ->
                safetyEntries.add("[Safety Event] ${event.type} at ${event.timestamp} - ${if (event.resolved) "Resolved" else "Active"}")
            }
            if (safetyEntries.isNotEmpty()) {
                add(VectorSourceType.SAFETY, safetyEntries.joinToString("\n"))
            }
        } catch (_: Exception) {}

        // Social (recent interactions, favorites)
        try {
            val favorites = socialRepository.getFavoriteContacts().getOrNull() ?: emptyList()
            val recentInteractions = socialRepository.getRecentInteractions(5).getOrNull() ?: emptyList()
            val socialEntries = mutableListOf<String>()
            socialEntries.add("[Social] ${favorites.size} favorite contacts")
            recentInteractions.forEach { interaction ->
                socialEntries.add("[Social] ${interaction.type.name} with ${interaction.contactId} at ${interaction.date}")
            }
            if (socialEntries.isNotEmpty()) {
                add(VectorSourceType.SOCIAL, socialEntries.joinToString("\n"))
            }
        } catch (_: Exception) {}

        // Travel (upcoming trips, documents)
        try {
            val upcomingTrips = travelRepository.getUpcomingTrips().getOrNull() ?: emptyList()
            val travelEntries = mutableListOf<String>()
            upcomingTrips.take(3).forEach { trip ->
                travelEntries.add("[Travel] ${trip.title} (${trip.startDate} to ${trip.endDate}) - ${trip.status.name}")
            }
            if (travelEntries.isNotEmpty()) {
                add(VectorSourceType.TRAVEL, travelEntries.joinToString("\n"))
            }
        } catch (_: Exception) {}

        // Learning (current skills being learned, progress)
        try {
            val activeSkills = learningRepository.getActiveSkillTrees().getOrNull() ?: emptyList()
            val learningEntries = mutableListOf<String>()
            activeSkills.take(3).forEach { skill ->
                val progress = learningRepository.getSkillProgress(skill.id).getOrNull() ?: emptyList()
                val xp = progress.sumOf { it.totalXp }
                learningEntries.add("[Learning] ${skill.title}: ${xp} XP")
            }
            if (learningEntries.isNotEmpty()) {
                add(VectorSourceType.LEARNING, learningEntries.joinToString("\n"))
            }
        } catch (_: Exception) {}

        // Home (device states, rooms)
        try {
            val onlineDevices = homeRepository.getOnlineDevices().getOrNull() ?: emptyList()
            val rooms = homeRepository.getAllRooms().getOrNull() ?: emptyList()
            val homeEntries = mutableListOf<String>()
            homeEntries.add("[Home] ${rooms.size} rooms, ${onlineDevices.size} online devices")
            onlineDevices.take(5).forEach { device ->
                homeEntries.add("[Home Device] ${device.name} (${device.roomId}) - ${device.state.name}")
            }
            if (homeEntries.isNotEmpty()) {
                add(VectorSourceType.HOME, homeEntries.joinToString("\n"))
            }
        } catch (_: Exception) {}

        // Focus (today's focus sessions, total minutes)
        try {
            val today = LocalDate.now()
            val sessions = focusRepository.getSessions(
                today.atStartOfDay(ZoneId.systemDefault()).toInstant(),
                today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()
            ).getOrNull() ?: emptyList()
            val totalMinutes = sessions.sumOf { it.actualDurationMinutes }
            val focusEntries = mutableListOf<String>()
            sessions.take(3).forEach { session ->
                focusEntries.add("[Focus] ${session.type.name} ${session.actualDurationMinutes} min - ${session.taskName ?: "General"}")
            }
            focusEntries.add("[Focus Daily] ${totalMinutes} min total")
            if (focusEntries.isNotEmpty()) {
                add(VectorSourceType.FOCUS, focusEntries.joinToString("\n"))
            }
        } catch (_: Exception) {}

        // Context (recent context events)
        try {
            val recentContext = contextRepository.getRecentContextEvents(5).getOrNull() ?: emptyList()
            val contextEntries = mutableListOf<String>()
            recentContext.forEach { event ->
                contextEntries.add("[Context] ${event.contextType} (${event.activityType})")
            }
            if (contextEntries.isNotEmpty()) {
                add(VectorSourceType.CONTEXT, contextEntries.joinToString("\n"))
            }
        } catch (_: Exception) {}

        // Scheduler (today's schedule/time blocks)
        try {
            val today = LocalDate.now()
            val schedule = schedulerRepository.getScheduleForDate(today).getOrNull()
            val schedulerEntries = mutableListOf<String>()
            schedule?.let { s ->
                s.events.take(3).forEach { event ->
                    schedulerEntries.add("[Schedule] ${event.title} at ${event.startDateTime}")
                }
                s.focusBlocks.take(3).forEach { block ->
                    val startTime = Instant.ofEpochMilli(block.startTime).atZone(ZoneId.systemDefault()).toLocalTime()
                    val endTime = Instant.ofEpochMilli(block.endTime).atZone(ZoneId.systemDefault()).toLocalTime()
                    schedulerEntries.add("[FocusBlock] ${block.taskName ?: "Focus"} $startTime-$endTime")
                }
            }
            if (schedulerEntries.isNotEmpty()) {
                add(VectorSourceType.SCHEDULER, schedulerEntries.joinToString("\n"))
            }
        } catch (_: Exception) {}

        // Backup (recent backup records)
        try {
            val recentBackups = backupRepository.getRecentBackupRecords(3).getOrNull() ?: emptyList()
            val lastSuccess = backupRepository.getLastSuccessfulBackup().getOrNull()
            val backupEntries = mutableListOf<String>()
            backupEntries.add("[Backup] Last success: ${lastSuccess?.endTime?.let { "✅ at $it" } ?: "Never"}")
            recentBackups.forEach { record ->
                backupEntries.add("[Backup] ${record.configName} - ${record.status.name} (${record.compressedSizeBytes / 1024} KB)")
            }
            if (backupEntries.isNotEmpty()) {
                add(VectorSourceType.BACKUP, backupEntries.joinToString("\n"))
            }
        } catch (_: Exception) {}

        // Voice (recent voice commands)
        try {
            val recentCommands = voiceRepository.getRecentCommands(5).getOrNull() ?: emptyList()
            val voiceEntries = mutableListOf<String>()
            recentCommands.forEach { cmd ->
                voiceEntries.add("[Voice] ${cmd.type.name}: \"${cmd.rawText.take(50)}\" - ${if (cmd.executed) "✅" else "⏳"}")
            }
            if (voiceEntries.isNotEmpty()) {
                add(VectorSourceType.VOICE, voiceEntries.joinToString("\n"))
            }
        } catch (_: Exception) {}

        entries
    }
    
    private fun computeHash(content: String): String {
        return try {
            MessageDigest.getInstance("SHA-256").digest(content.toByteArray()).joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            content.hashCode().toString()
        }
    }
    
    // Vector database methods
    suspend fun indexLifeLogEntry(entryId: String, content: String): Result<Unit> = withIO {
        val embeddingResult = embeddingGenerator.generateEmbedding(content)
        when (embeddingResult) {
            is Result.Failure -> return@withIO Result.failure(embeddingResult.exception)
            is Result.Success -> Unit
        }
        
        val vectorEntry = AIVectorEntry(
            timestamp = Instant.now(),
            content = content,
            contentHash = computeHash(content),
            embedding = embeddingResult.value,
            sourceType = VectorSourceType.LIFELOG,
            sourceId = entryId,
            metadata = emptyMap()
        )
        val insertResult = aiRepository.insertVectorEntry(vectorEntry)
        when (insertResult) {
            is Result.Failure -> return@withIO Result.failure(insertResult.exception)
            is Result.Success -> Unit
        }
        Result.success(Unit)
    }
    
    suspend fun indexCalendarEvent(eventId: String, content: String): Result<Unit> = withIO {
        val embeddingResult = embeddingGenerator.generateEmbedding(content)
        when (embeddingResult) {
            is Result.Failure -> return@withIO Result.failure(embeddingResult.exception)
            is Result.Success -> Unit
        }
        
        val vectorEntry = AIVectorEntry(
            timestamp = Instant.now(),
            content = content,
            contentHash = computeHash(content),
            embedding = embeddingResult.value,
            sourceType = VectorSourceType.CALENDAR,
            sourceId = eventId,
            metadata = emptyMap()
        )
        val insertResult = aiRepository.insertVectorEntry(vectorEntry)
        when (insertResult) {
            is Result.Failure -> return@withIO Result.failure(insertResult.exception)
            is Result.Success -> Unit
        }
        Result.success(Unit)
    }
    
    suspend fun searchContext(query: String, topK: Int = 5): Result<List<AIVectorEntry>> = withIO {
        val embeddingResult = embeddingGenerator.generateEmbedding(query)
        return@withIO when (embeddingResult) {
            is Result.Failure -> Result.failure(embeddingResult.exception)
            is Result.Success -> vectorDatabase.searchSimilar(embeddingResult.value, topK)
            else -> Result.failure(IllegalStateException("Unexpected Result type"))
        }
    }
    
    fun getMessages(): List<AIChatMessage> = _messages.value
    
    fun close() {
        embeddingGenerator.close()
        localLLM.close()
        vectorDatabase.close()
    }
}
