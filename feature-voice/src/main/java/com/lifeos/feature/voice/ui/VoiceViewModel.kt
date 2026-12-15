package com.lifeos.feature.voice.ui

import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.common.Result
import com.lifeos.domain.model.VoiceCommand
import com.lifeos.domain.model.VoiceCommandType
import com.lifeos.domain.model.VoiceNote
import com.lifeos.domain.model.VoiceSessionState
import com.lifeos.feature.voice.engine.VoiceEngine
import dagger.hilt.android.scopes.ActivityRetainedScoped
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VoiceViewModel @Inject constructor(
    private val voiceEngine: VoiceEngine
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow(VoiceUiState())
    val uiState: kotlinx.coroutines.flow.StateFlow<VoiceUiState> = _uiState.asStateFlow()

    // Event channel for one-time events (navigation, toasts, etc.)
    private val _events = Channel<VoiceEvent>(Channel.UNLIMITED)
    val events = _events.receiveAsFlow()

    init {
        observeEngineState()
    }

    private fun observeEngineState() {
        viewModelScope.launch {
            voiceEngine.sessionState.collect { state ->
                _uiState.update { it.copy(sessionState = state) }
            }
        }
        viewModelScope.launch {
            voiceEngine.currentTranscript.collect { transcript ->
                _uiState.update { it.copy(currentTranscript = transcript) }
            }
        }
        viewModelScope.launch {
            voiceEngine.isInitialized.collect { initialized ->
                _uiState.update { it.copy(isInitialized = initialized) }
            }
        }
    }

    // User Events
    sealed interface VoiceEvent {
        data class Navigate(val route: String) : VoiceEvent
        data class ShowToast(val message: String) : VoiceEvent
        data class ShowError(val message: String) : VoiceEvent
        data object StartListening : VoiceEvent
        data object StopListening : VoiceEvent
        data object RecordVoiceNote : VoiceEvent
        data object OpenSettings : VoiceEvent
        data object OpenHistory : VoiceEvent
    }

    // UI State
    data class VoiceUiState(
        val sessionState: VoiceSessionState = VoiceSessionState.IDLE,
        val currentTranscript: String = "",
        val isInitialized: Boolean = false,
        val recentCommands: List<VoiceCommand> = emptyList(),
        val recentNotes: List<VoiceNote> = emptyList(),
        val isLoading: Boolean = false
    )

    // Actions
    fun onEvent(event: VoiceUiEvent) {
        when (event) {
            is VoiceUiEvent.StartListening -> startListening()
            is VoiceUiEvent.StopListening -> stopListening()
            is VoiceUiEvent.RecordVoiceNote -> recordVoiceNote()
            is VoiceUiEvent.OpenSettings -> _events.trySend(VoiceEvent.OpenSettings)
            is VoiceUiEvent.OpenHistory -> _events.trySend(VoiceEvent.OpenHistory)
            is VoiceUiEvent.LoadHistory -> loadHistory()
        }
    }

    sealed interface VoiceUiEvent {
        object StartListening : VoiceUiEvent
        object StopListening : VoiceUiEvent
        object RecordVoiceNote : VoiceUiEvent
        object OpenSettings : VoiceUiEvent
        object OpenHistory : VoiceUiEvent
        object LoadHistory : VoiceUiEvent
    }

    private fun startListening() {
        if (!_uiState.value.isInitialized) {
            _events.trySend(VoiceEvent.ShowError("Voice engine not initialized"))
            return
        }
        if (_uiState.value.sessionState != VoiceSessionState.IDLE) return

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch(Dispatchers.IO) {
            val result = voiceEngine.startListening()
            _uiState.update { it.copy(isLoading = false) }
            if (result.isFailure) {
                _events.trySend(VoiceEvent.ShowError("Failed to start listening: ${result.exceptionOrNull()?.message}"))
            }
        }
    }

    private fun stopListening() {
        if (_uiState.value.sessionState != VoiceSessionState.LISTENING) return

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch(Dispatchers.IO) {
            val result = voiceEngine.stopListening()
            _uiState.update { it.copy(isLoading = false) }
            if (result.isFailure) {
                _events.trySend(VoiceEvent.ShowError("Failed to process voice: ${result.exceptionOrNull()?.message}"))
            } else {
                // Reload history to show new command
                loadHistory()
                val command = result.getOrThrow()
                if (command.type == VoiceCommandType.NAVIGATE) {
                    val screen = command.entities["screen"] ?: "home"
                    _events.trySend(VoiceEvent.Navigate(route = screen))
                }
            }
        }
    }

    private fun recordVoiceNote() {
        if (!_uiState.value.isInitialized) {
            _events.trySend(VoiceEvent.ShowError("Voice engine not initialized"))
            return
        }
        if (_uiState.value.sessionState != VoiceSessionState.IDLE) return

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch(Dispatchers.IO) {
            val result = voiceEngine.recordVoiceNote()
            _uiState.update { it.copy(isLoading = false) }
            if (result.isFailure) {
                _events.trySend(VoiceEvent.ShowError("Failed to record note: ${result.exceptionOrNull()?.message}"))
            } else {
                _events.trySend(VoiceEvent.ShowToast("Voice note saved"))
                loadHistory()
            }
        }
    }

    private fun loadHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            // In production: query DAOs for recent commands/notes
            // For now, state will be updated via DAO Flow observation
        }
    }

    suspend fun initialize(): Result<Unit> {
        return voiceEngine.initialize()
    }

    override fun onCleared() {
        voiceEngine.shutdown()
        super.onCleared()
    }
}