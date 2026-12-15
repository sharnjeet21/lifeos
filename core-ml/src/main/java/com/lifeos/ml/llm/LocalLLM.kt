package com.lifeos.ml.llm

import android.content.Context
import android.util.Log
import com.lifeos.common.Result
import com.lifeos.domain.model.AIContextPrompt
import com.lifeos.domain.model.AIResponse
import com.lifeos.domain.model.AICitation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.coroutines.resume

/**
 * Local LLM implementation using llama.cpp via Llamatik (com.llamatik:library-android).
 * Natively supports GGUF models — configured for Qwen2.5-0.5B (4-bit quantized, ~397 MB).
 * CPU backend only (gpuLayers = 0) for emulator/device compatibility.
 *
 * Access to Llamatik's LlamaBridge is via reflection (see [LlamaCppBridge]) because
 * Llamatik 1.x is compiled with Kotlin 2.2.x metadata that the project's Kotlin 2.0.21
 * compiler cannot read at compile time.
 */
class LocalLLM(private val context: Context) {
    private val isInitialized = AtomicReference(false)
    private var modelPath: String? = null

    companion object {
        private const val TAG = "LocalLLM"
        /** Qwen2.5-0.5B, 4-bit quantized GGUF (~397 MB). Place in src/main/assets/models/. */
        private const val MODEL_FILE_NAME = "qwen2.5-0.5b-q4_k_m.gguf"
        /** Conservative token cap for 4 GB RAM devices to keep KV cache small. */
        private const val MAX_TOKENS = 512
        /** Lower temperature (0.3) for factual responses, prevents hallucination */
        private const val TEMPERATURE = 0.3f
        private const val TOP_K = 40
        private const val TOP_P = 0.9f
        private const val REPEAT_PENALTY = 1.1f
        private const val CONTEXT_LENGTH = 2048
        private const val NUM_THREADS = 2
        /** CPU only — emulator has no GPU. */
        private const val GPU_LAYERS = 0

        /** Testing-phase Gemini API configuration (primary), with local Qwen2.5-0.5B as fallback. */
        private const val GEMINI_API_KEY = "" // Set via local config or BuildConfig; never commit API keys
        private const val GEMINI_MODEL = "gemini-2.5-flash"
        private const val GEMINI_ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/$GEMINI_MODEL:generateContent"
        private const val GEMINI_CONNECT_TIMEOUT_MS = 10_000
        private const val GEMINI_READ_TIMEOUT_MS = 20_000
    }

    suspend fun initialize(modelAssetName: String = MODEL_FILE_NAME): Result<Unit> = withContext(Dispatchers.IO) {
        Log.d(TAG, "initialize: starting")
        try {
            // Verify llama.cpp bridge is available
            if (!LlamaCppBridge.isAvailable()) {
                return@withContext Result.failure(IllegalStateException("llama.cpp (Llamatik) native library not available"))
            }

            // Copy model from assets to internal storage
            val modelFile = copyModelFromAssets(modelAssetName)
            modelPath = modelFile.absolutePath
            Log.d(TAG, "Model copied to: $modelPath, size=${modelFile.length()} bytes")

            // Validate model file is a loadable GGUF (checks header magic)
            val header = ByteArray(4)
            modelFile.inputStream().use { input -> input.read(header) }
            val headerStr = String(header, StandardCharsets.US_ASCII)
            Log.d(TAG, "Model header: '$headerStr'")
            if (headerStr != "GGUF") {
                Log.e(TAG, "Invalid GGUF header: expected 'GGUF', got '$headerStr'")
                return@withContext Result.failure(IllegalStateException("Invalid GGUF header: $headerStr"))
            }

            // Configure llama.cpp generation params (CPU backend, gpuLayers = 0)
            LlamaCppBridge.updateGenerateParams(
                temperature = TEMPERATURE,
                maxTokens = MAX_TOKENS,
                topP = TOP_P,
                topK = TOP_K,
                repeatPenalty = REPEAT_PENALTY,
                contextLength = CONTEXT_LENGTH,
                numThreads = NUM_THREADS,
                useMmap = true,
                flashAttention = true,
                batchSize = 512,
                gpuLayers = GPU_LAYERS,
            )

            // Load the GGUF model via llama.cpp JNI
            val loaded = LlamaCppBridge.initGenerateModel(modelPath!!)
            if (!loaded) {
                Log.e(TAG, "llama.cpp failed to load model: $modelPath")
                return@withContext Result.failure(IllegalStateException("llama.cpp initGenerateModel returned false for $modelPath"))
            }
            Log.i(TAG, "llama.cpp model loaded successfully: $modelPath")

            isInitialized.set(true)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "LocalLLM (Qwen) initialization failed", e)
            isInitialized.set(false)
            if (GEMINI_API_KEY.isNotBlank()) {
                Log.w(TAG, "Continuing with Gemini primary (local Qwen fallback unavailable)")
                Result.success(Unit)
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun generateResponse(prompt: AIContextPrompt): Result<AIResponse> = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        Log.d(TAG, "generateResponse: entry, query='${prompt.userQuery.take(60)}', contextEntries=${prompt.retrievedContext.size}")

        if (prompt.systemPrompt.isBlank()) {
            Log.e(TAG, "generateResponse: system prompt is blank, skipping generation")
            return@withContext Result.failure(IllegalArgumentException("Empty system prompt"))
        }
        if (prompt.userQuery.isBlank()) {
            Log.e(TAG, "generateResponse: user query is blank, skipping generation")
            return@withContext Result.failure(IllegalArgumentException("Empty user message"))
        }

        val contextString = buildContextString(prompt)

        // 1. Primary: Gemini API
        if (GEMINI_API_KEY.isNotBlank()) {
            val geminiText = generateViaGemini(prompt.systemPrompt, contextString, prompt.userQuery)
            if (!geminiText.isNullOrBlank()) {
                Log.d(TAG, "generateResponse: Gemini succeeded, len=${geminiText.length}")
                return@withContext buildAIResponse(prompt, geminiText, startTime, GEMINI_MODEL)
            }
            Log.w(TAG, "generateResponse: Gemini failed or returned empty, falling back to local Qwen")
        }

        // 2. Fallback: Local Qwen (llama.cpp)
        if (!isInitialized.get()) {
            val initResult = initialize()
            if (initResult is Result.Failure) {
                return@withContext Result.failure(initResult.exception)
            }
        }
        if (!isInitialized.get()) {
            return@withContext Result.failure(IllegalStateException("Gemini unavailable and local Qwen failed to load"))
        }

        Log.d(TAG, "generateResponse: using local Qwen fallback, contextLen=${contextString.length}")

        val result = try {
            LlamaCppBridge.generateWithContext(
                system = prompt.systemPrompt,
                context = contextString,
                user = prompt.userQuery
            )
        } catch (e: Exception) {
            Log.e(TAG, "generateResponse: LlamaCppBridge.generateWithContext threw", e)
            return@withContext Result.failure(e)
        }
        Log.d(TAG, "generateResponse: native result len=${result.length}, result100='${result.take(100)}'")

        val finalResult = buildAIResponse(prompt, result, startTime, "qwen2.5-0.5b-q4k-llamacpp")
        when (finalResult) {
            is Result.Success -> {
                Log.d(TAG, "generateResponse: done, contentLen=${finalResult.value.content.length}")
                return@withContext finalResult
            }
            is Result.Failure -> {
                Log.e(TAG, "generateResponse: buildAIResponse failed: ${finalResult.exception.message}")
                return@withContext finalResult
            }
        }
    }

    /**
     * Streaming generation that emits tokens as they arrive via a Flow.
     * Tries Gemini API first; falls back to local Qwen streaming on failure.
     */
    fun generateResponseStream(prompt: AIContextPrompt): kotlinx.coroutines.flow.Flow<Result<AIResponse>> = flow {
        if (prompt.systemPrompt.isBlank()) {
            Log.e(TAG, "generateResponseStream: system prompt is blank, skipping generation")
            emit(Result.failure(IllegalArgumentException("Empty system prompt")))
            return@flow
        }
        if (prompt.userQuery.isBlank()) {
            Log.e(TAG, "generateResponseStream: user query is blank, skipping generation")
            emit(Result.failure(IllegalArgumentException("Empty user message")))
            return@flow
        }

        val startTime = System.currentTimeMillis()
        val contextString = buildContextString(prompt)

        // 1. Primary: Gemini API
        if (GEMINI_API_KEY.isNotBlank()) {
            val geminiText = generateViaGemini(prompt.systemPrompt, contextString, prompt.userQuery)
            if (!geminiText.isNullOrBlank()) {
                emit(buildAIResponse(prompt, geminiText, startTime, GEMINI_MODEL))
                return@flow
            }
            Log.w(TAG, "generateResponseStream: Gemini failed, falling back to local Qwen")
        }

        // 2. Fallback: Local Qwen (llama.cpp)
        if (!isInitialized.get()) {
            val initResult = initialize()
            if (initResult is Result.Failure) {
                emit(Result.failure(initResult.exception))
                return@flow
            }
        }
        if (!isInitialized.get()) {
            emit(Result.failure(IllegalStateException("Gemini unavailable and local Qwen failed to load")))
            return@flow
        }

        // Log detailed info about what's being passed to native code
        Log.d(TAG, "generateResponseStream: systemPromptLen=${prompt.systemPrompt.length}, systemPrompt100='${prompt.systemPrompt.take(100)}'")
        Log.d(TAG, "generateResponseStream: contextLen=${contextString.length}, context100='${contextString.take(100)}'")
        Log.d(TAG, "generateResponseStream: queryLen=${prompt.userQuery.length}, query100='${prompt.userQuery.take(100)}'")

        val buffer = StringBuilder()
        val done = java.util.concurrent.atomic.AtomicBoolean(false)

        // Channel to communicate between the callback thread and the flow
        val channel = Channel<String>(kotlinx.coroutines.channels.Channel.CONFLATED)

        try {
            LlamaCppBridge.generateWithContextStream(
                system = prompt.systemPrompt.ifBlank { "You are a helpful assistant." },
                context = contextString,
                user = prompt.userQuery,
                onDelta = { token ->
                    buffer.append(token)
                    Log.d(TAG, "generateResponseStream: delta='${token.take(50)}', bufferLen=${buffer.length}")
                    channel.trySend(token)
                },
                onComplete = {
                    Log.d(TAG, "generateResponseStream: onComplete, bufferLen=${buffer.length}, buffer100='${buffer.toString().take(100)}'")
                    if (done.compareAndSet(false, true)) {
                        channel.close()
                    }
                },
                onError = { message ->
                    Log.e(TAG, "generateResponseStream: onError: $message, bufferLen=${buffer.length}, buffer100='${buffer.toString().take(100)}'")
                    if (done.compareAndSet(false, true)) {
                        Log.e(TAG, "llama.cpp generation error: $message")
                        channel.close(Exception("llama.cpp error: $message"))
                    }
                }
            )

            // Collect tokens from channel and emit partial responses
            for (token in channel) {
                // Emit partial response as we receive tokens
                emit(Result.success(AIResponse(
                    content = buffer.toString(),
                    citations = emptyList(), // Citations will be added in final response
                    modelUsed = "qwen2.5-0.5b-q4k-llamacpp-streaming",
                    tokensUsed = estimateTokens(buffer.toString()),
                    latencyMs = (System.currentTimeMillis() - startTime).toLong()
                )))
            }

            // Channel closed normally - emit final response with citations
            Log.d(TAG, "generateResponseStream: channel closed, final bufferLen=${buffer.length}, final100='${buffer.toString().take(100)}'")
            val finalResponse = buildAIResponse(prompt, buffer.toString(), startTime)
            when (finalResponse) {
                is Result.Success -> emit(finalResponse)
                is Result.Failure -> emit(finalResponse)
            }

        } catch (e: Exception) {
            Log.e(TAG, "Streaming generation failed", e)
            if (!done.get()) {
                emit(Result.failure(e))
            }
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Run llama.cpp generation via streaming, collecting tokens into a single string.
     * Suspends until onComplete or onError fires.
     */
    private suspend fun generateViaLlamaCpp(promptString: String): String =
        suspendCancellableCoroutine { cont ->
            val sb = StringBuilder()
            val done = AtomicBoolean(false)

            cont.invokeOnCancellation { LlamaCppBridge.cancelGenerate() }

            try {
                LlamaCppBridge.generateStream(
                    prompt = promptString,
                    onDelta = { token -> sb.append(token) },
                    onComplete = {
                        if (done.compareAndSet(false, true)) {
                            cont.resume(sb.toString())
                        }
                    },
                    onError = { message ->
                        if (done.compareAndSet(false, true)) {
                            Log.e(TAG, "llama.cpp generation error: $message")
                            cont.resume(sb.toString().ifEmpty { "Error: $message" })
                        }
                    }
                )
            } catch (e: Exception) {
                if (done.compareAndSet(false, true)) {
                    cont.resume(sb.toString())
                }
            }
        }

    private fun buildContextString(prompt: AIContextPrompt): String {
        if (prompt.retrievedContext.isEmpty()) return ""
        return buildString {
            append("Relevant context from the user's LifeOS data:\n")
            for (entry in prompt.retrievedContext) {
                append("- [").append(entry.sourceType.name).append("] ")
                append(entry.content).append("\n")
            }
        }
    }

    private fun generateViaGemini(
        systemPrompt: String,
        contextString: String,
        userQuery: String
    ): String? {
        var conn: HttpURLConnection? = null
        return try {
            val userContent = if (contextString.isNotBlank()) {
                "$contextString\nUser question: $userQuery"
            } else {
                userQuery
            }

            val payload = JSONObject().apply {
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
                })
                put("contents", JSONArray().put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().put(JSONObject().put("text", userContent)))
                }))
                put("generationConfig", JSONObject().apply {
                    put("temperature", TEMPERATURE.toDouble())
                    put("maxOutputTokens", MAX_TOKENS)
                })
            }

            conn = (URL("$GEMINI_ENDPOINT?key=$GEMINI_API_KEY").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = GEMINI_CONNECT_TIMEOUT_MS
                readTimeout = GEMINI_READ_TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            conn.outputStream.use { os ->
                os.write(payload.toString().toByteArray(StandardCharsets.UTF_8))
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (code !in 200..299) {
                Log.w(TAG, "Gemini HTTP $code: ${body.take(300)}")
                return null
            }

            val root = JSONObject(body)
            val candidates = root.optJSONArray("candidates") ?: return null
            if (candidates.length() == 0) return null
            val parts = candidates.getJSONObject(0)
                .optJSONObject("content")
                ?.optJSONArray("parts") ?: return null

            buildString {
                for (i in 0 until parts.length()) {
                    val part = parts.getJSONObject(i)
                    if (!part.optBoolean("thought", false)) {
                        append(part.optString("text", ""))
                    }
                }
            }.trim().ifEmpty { null }
        } catch (e: Exception) {
            Log.w(TAG, "Gemini request failed: ${e.message}")
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun buildAIResponse(
        prompt: AIContextPrompt,
        responseText: String,
        startTime: Long,
        modelUsed: String = "qwen2.5-0.5b-q4k-llamacpp"
    ): Result<AIResponse> {
        val latencyMs = System.currentTimeMillis() - startTime
        val citations = extractCitations(prompt, responseText)
        val tokensUsed = estimateTokens(responseText)

        val aiResponse = AIResponse(
            content = responseText,
            citations = citations,
            modelUsed = modelUsed,
            tokensUsed = tokensUsed,
            latencyMs = latencyMs.toLong()
        )
        return Result.success(aiResponse)
    }

    private fun buildPromptString(prompt: AIContextPrompt): String {
        val sb = StringBuilder()

        // System prompt (ChatML / Qwen2.5 format)
        sb.append("<|im_start|>system\n")
        sb.append(prompt.systemPrompt).append("\n")
        sb.append("<|im_end|>\n")

        // Conversation history (previous messages in this session, excluding the current query)
        // This lets the model maintain conversational context like ChatGPT.
        // NOTE: buildPromptString is only used for debugging — the actual generation
        // goes through generateWithContext(system, context, user) which applies the
        // model's built-in chat template, so history is passed via `context`.

        // Context entries
        if (prompt.retrievedContext.isNotEmpty()) {
            sb.append("<|im_start|>user\n")
            sb.append("Here is relevant context from your LifeOS data:\n\n")
            for (entry in prompt.retrievedContext) {
                sb.append("- [").append(entry.sourceType.name).append("] ")
                sb.append(entry.content).append("\n")
            }
            sb.append("Use this context to answer if the question relates to the user's data.\n")
            sb.append("<|im_end|>\n")
        }

        // User query
        sb.append("<|im_start|>user\n")
        sb.append(prompt.userQuery).append("\n")
        sb.append("<|im_end|>\n")

        // Model response prefix
        sb.append("<|im_start|>assistant\n")

        return sb.toString()
    }

    private fun extractCitations(prompt: AIContextPrompt, responseText: String): List<AICitation> {
        val citations = mutableListOf<AICitation>()

        for (entry in prompt.retrievedContext) {
            if (responseText.contains(entry.content.substring(0, minOf(50, entry.content.length)))) {
                citations.add(AICitation(
                    sourceType = entry.sourceType,
                    sourceId = entry.sourceId,
                    excerpt = entry.content.substring(0, minOf(200, entry.content.length)),
                    relevanceScore = 0.8f
                ))
            }
        }

        return citations
    }

    private fun estimateTokens(text: String): Int {
        // Rough estimation: ~4 chars per token for English
        return (text.length / 4).coerceAtLeast(1)
    }

    private fun copyModelFromAssets(assetName: String): File {
        // Assets are stored under assets/models/, but the asset name passed in is just the filename
        val assetPath = "models/$assetName"
        val modelFile = File(context.filesDir, assetName)
        if (modelFile.exists() && modelFile.length() > 0) {
            return modelFile
        }

        context.assets.open(assetPath).use { input ->
            FileOutputStream(modelFile).use { output ->
                input.copyTo(output)
            }
        }
        return modelFile
    }

    fun close() {
        try {
            LlamaCppBridge.shutdown()
        } catch (e: Exception) {
            Log.e(TAG, "Error during llama.cpp shutdown", e)
        }
        isInitialized.set(false)
    }

    fun isReady(): Boolean = isInitialized.get() || GEMINI_API_KEY.isNotBlank()
}
