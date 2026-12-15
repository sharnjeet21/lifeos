package com.lifeos.feature.ai.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.common.Result
import com.lifeos.domain.model.AIChatMessage
import com.lifeos.domain.model.ChatRole
import com.lifeos.domain.repository.AIRepository
import com.lifeos.feature.ai.rag.RagEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.time.Instant


@HiltViewModel
class AIChatViewModel @Inject constructor(
    private val engine: RagEngine,
    private val repository: AIRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<AIChatMessage>>(emptyList())
    val messages: StateFlow<List<AIChatMessage>> = _messages

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing

    /** True while tokens are actively streaming into the last assistant message. */
    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming

    /** Ephemeral error surfaced from the stream — the screen can show it as a Snackbar. */
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private var streamingJob: Job? = null

    private var initialized = false

    override fun onCleared() {
        // Cancel the in-flight stream so it doesn't persist a fake "Error
        // generating response" message after the user has navigated away.
        streamingJob?.cancel()
        streamingJob = null
        super.onCleared()
    }

    init {
        viewModelScope.launch {
            // Initialize the RAG engine (embeddings, LLM, vector DB) and AWAIT it
            Log.d("LifeOS-AI", "AIChatViewModel.init: starting engine.initialize()")
            val initResult = engine.initialize()
            Log.d("LifeOS-AI", "AIChatViewModel.init: engine.initialize() result=$initResult")
        }
        viewModelScope.launch {
            loadHistory()
        }
        // Mirror the engine's message list in real time so sent/streamed messages
        // appear in the UI immediately without leaving and re-entering the screen.
        // The empty-guard keeps loadHistory()'s result from being wiped by the
        // engine's initial (often empty) state when the mirror starts first.
        viewModelScope.launch {
            engine.messages.collect { engineMessages ->
                if (engineMessages.isNotEmpty() || !initialized) {
                    _messages.value = engineMessages
                }
            }
        }
        // Mirror the engine's ephemeral stream error so the screen can Snackbar it.
        viewModelScope.launch {
            engine.streamError.collect { _error.value = it }
        }
    }

    private suspend fun loadHistory() {
        if (initialized) return
        initialized = true
        val sessionId = engine.currentSessionId.value
        val historyResult = repository.getChatHistory(sessionId, 100)
        if (historyResult is Result.Success) {
            // Always set (even if empty) so the UI shows a clean empty state,
            // never a stale loading spinner or leftover data.
            _messages.value = historyResult.value.sortedBy { it.timestamp }
        }
    }

    sealed interface UiEvent {
        data class SendMessage(val text: String) : UiEvent
        object NewSession : UiEvent
    }

    fun onEvent(event: UiEvent) {
        viewModelScope.launch {
            when (event) {
                is UiEvent.SendMessage -> sendMessageStream(event.text)
                UiEvent.NewSession -> newSession()
            }
        }
    }

    private fun sendMessageStream(text: String) {
        if (text.isBlank() || _isProcessing.value) return
        Log.d("LifeOS-AI", "AIChatViewModel.sendMessageStream: entry, text='${text.take(60)}', isProcessing=${_isProcessing.value}")

        // Cancel any existing streaming job
        streamingJob?.cancel()

        _isProcessing.value = true
        _isStreaming.value = true
        _error.value = null

        // Launch the stream on viewModelScope so onCleared() cancels it automatically
        // when the user navigates away mid-stream.
        streamingJob = engine.sendMessageStream(text, viewModelScope)

        // When the job completes, update processing state
        viewModelScope.launch {
            streamingJob?.join()
            _isProcessing.value = false
            _isStreaming.value = false
            Log.d("LifeOS-AI", "AIChatViewModel.sendMessageStream: done, isProcessing=false, messagesCount=${_messages.value.size}")
        }
    }

    /** Called by the screen to consume (and clear) the ephemeral error. */
    fun clearError() {
        _error.value = null
    }

    /** Non-streaming sendMessage for backward compatibility (used by NotificationSummarizer, etc.) */
    private suspend fun sendMessage(text: String) {
        if (text.isBlank() || _isProcessing.value) return
        Log.d("LifeOS-AI", "AIChatViewModel.sendMessage: entry, text='${text.take(60)}', isProcessing=${_isProcessing.value}")
        _isProcessing.value = true

        val result = engine.sendMessage(text)
        Log.d("LifeOS-AI", "AIChatViewModel.sendMessage: engine.sendMessage result=${if (result is Result.Success) "Success" else "Failure: ${(result as? Result.Failure)?.exception?.message}"}")
        if (result is Result.Failure) {
            _messages.value = _messages.value + AIChatMessage(
                sessionId = engine.currentSessionId.value,
                role = ChatRole.SYSTEM,
                content = "Error: ${result.exception?.message ?: "failed"}",
                timestamp = Instant.now(),
                modelUsed = "system",
                tokensUsed = null
            )
        } else {
            // Reflect the engine's persisted transcript (user + assistant)
            _messages.value = engine.messages.value.sortedBy { it.timestamp }
        }

        _isProcessing.value = false
        Log.d("LifeOS-AI", "AIChatViewModel.sendMessage: done, isProcessing=false, messagesCount=${_messages.value.size}")
    }

    private fun newSession() {
        engine.newChatSession()
        _messages.value = emptyList()
        _isProcessing.value = false
        initialized = false
    }
}