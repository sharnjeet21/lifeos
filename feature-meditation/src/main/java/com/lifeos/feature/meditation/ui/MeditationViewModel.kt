package com.lifeos.feature.meditation.ui

import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.common.Result
import com.lifeos.domain.model.BreathingPattern
import com.lifeos.domain.model.MeditationEntry
import com.lifeos.domain.model.MeditationProgram
import com.lifeos.domain.model.MeditationSession
import com.lifeos.domain.model.MeditationStreak
import com.lifeos.domain.model.MeditationType
import com.lifeos.domain.model.DailyMeditationSummary
import com.lifeos.domain.model.Difficulty
import java.time.LocalDate
import com.lifeos.domain.model.ProgramCategory
import com.lifeos.feature.meditation.engine.MeditationEngine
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
class MeditationViewModel @Inject constructor(
    private val meditationEngine: MeditationEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(MeditationUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<MeditationEvent>(Channel.UNLIMITED)
    val events = _events.receiveAsFlow()

    init {
        observeEngine()
    }

    private fun observeEngine() {
        viewModelScope.launch {
            meditationEngine.isInitialized.collect { initialized ->
                _uiState.update { it.copy(isInitialized = initialized) }
                if (initialized) {
                    loadSessions()
                    loadStreak()
                }
            }
        }

        viewModelScope.launch {
            meditationEngine.currentSession.collect { session ->
                _uiState.update { it.copy(currentSession = session) }
            }
        }

        viewModelScope.launch {
            meditationEngine.isPlaying.collect { playing ->
                _uiState.update { it.copy(isPlaying = playing) }
            }
        }

        viewModelScope.launch {
            meditationEngine.sessionProgress.collect { progress ->
                _uiState.update { it.copy(sessionProgress = progress) }
            }
        }

        viewModelScope.launch {
            meditationEngine.breathingPhase.collect { phase ->
                _uiState.update { it.copy(breathingPhase = phase) }
            }
        }

        viewModelScope.launch {
            meditationEngine.dailySummary.collect { summary ->
                _uiState.update { it.copy(dailySummary = summary) }
            }
        }

        viewModelScope.launch {
            meditationEngine.streak.collect { streak ->
                _uiState.update { it.copy(streak = streak) }
            }
        }
    }

    sealed interface MeditationEvent {
        data class Navigate(val route: String) : MeditationEvent
        data class ShowToast(val message: String) : MeditationEvent
        data class ShowError(val message: String) : MeditationEvent
        data class SessionCompleted(val entry: MeditationEntry) : MeditationEvent
    }

    data class MeditationUiState(
        val isInitialized: Boolean = false,
        val isLoading: Boolean = false,
        val sessions: List<MeditationSession> = emptyList(),
        val programs: List<MeditationProgram> = emptyList(),
        val currentSession: MeditationSession? = null,
        val isPlaying: Boolean = false,
        val isPaused: Boolean = false,
        val sessionProgress: Float = 0f,
        val breathingPhase: MeditationEngine.BreathingPhase = MeditationEngine.BreathingPhase.IDLE,
        val dailySummary: DailyMeditationSummary? = null,
        val streak: MeditationStreak? = null,
        val selectedType: MeditationType? = null,
        val selectedDifficulty: Difficulty? = null,
        val showFavoritesOnly: Boolean = false
    )

    sealed interface MeditationUiEvent {
        data class StartSession(val session: MeditationSession) : MeditationUiEvent
        object PauseSession : MeditationUiEvent
        object ResumeSession : MeditationUiEvent
        object StopSession : MeditationUiEvent
        data class StartBreathing(val pattern: BreathingPattern) : MeditationUiEvent
        object StopBreathing : MeditationUiEvent
        data class CompleteSession(val moodBefore: com.lifeos.domain.model.Mood?, val moodAfter: com.lifeos.domain.model.Mood?) : MeditationUiEvent
        data class ToggleFavorite(val sessionId: String) : MeditationUiEvent
        object LoadSessions : MeditationUiEvent
        object LoadPrograms : MeditationUiEvent
        data class FilterByType(val type: MeditationType?) : MeditationUiEvent
        data class FilterByDifficulty(val difficulty: Difficulty?) : MeditationUiEvent
        data class ToggleFavorites(val show: Boolean) : MeditationUiEvent
        data class OpenSessionDetail(val session: MeditationSession) : MeditationUiEvent
        data class OpenProgram(val program: MeditationProgram) : MeditationUiEvent
        object OpenBreathingExercises : MeditationUiEvent
        object OpenSettings : MeditationUiEvent
        object OpenStats : MeditationUiEvent
    }

    fun onEvent(event: MeditationUiEvent) {
        when (event) {
            is MeditationUiEvent.StartSession -> startSession(event.session)
            is MeditationUiEvent.PauseSession -> pauseSession()
            is MeditationUiEvent.ResumeSession -> resumeSession()
            is MeditationUiEvent.StopSession -> stopSession()
            is MeditationUiEvent.StartBreathing -> startBreathing(event.pattern)
            is MeditationUiEvent.StopBreathing -> stopBreathing()
            is MeditationUiEvent.CompleteSession -> completeSession(event.moodBefore, event.moodAfter)
            is MeditationUiEvent.ToggleFavorite -> toggleFavorite(event.sessionId)
            is MeditationUiEvent.LoadSessions -> loadSessions()
            is MeditationUiEvent.LoadPrograms -> loadPrograms()
            is MeditationUiEvent.FilterByType -> { _uiState.update { it.copy(selectedType = event.type) }; loadSessions() }
            is MeditationUiEvent.FilterByDifficulty -> { _uiState.update { it.copy(selectedDifficulty = event.difficulty) }; loadSessions() }
            is MeditationUiEvent.ToggleFavorites -> { _uiState.update { it.copy(showFavoritesOnly = event.show) }; loadSessions() }
            is MeditationUiEvent.OpenSessionDetail -> _events.trySend(MeditationEvent.Navigate("meditation/session/${event.session.id}"))
            is MeditationUiEvent.OpenProgram -> _events.trySend(MeditationEvent.Navigate("meditation/program/${event.program.id}"))
            is MeditationUiEvent.OpenBreathingExercises -> _events.trySend(MeditationEvent.Navigate("meditation/breathing"))
            is MeditationUiEvent.OpenSettings -> _events.trySend(MeditationEvent.Navigate("meditation/settings"))
            is MeditationUiEvent.OpenStats -> _events.trySend(MeditationEvent.Navigate("meditation/stats"))
        }
    }

    private fun loadSessions() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch(Dispatchers.IO) {
            val result = meditationEngine.getSessions(
                type = _uiState.value.selectedType,
                difficulty = _uiState.value.selectedDifficulty,
                favoritesOnly = _uiState.value.showFavoritesOnly
            )
            _uiState.update { it.copy(isLoading = false) }
            if (result.isSuccess) {
                _uiState.update { it.copy(sessions = result.getOrNull() ?: emptyList()) }
            }
        }
    }

    private fun loadPrograms() {
        viewModelScope.launch(Dispatchers.IO) {
            val result = meditationEngine.getPrograms()
            if (result.isSuccess) {
                _uiState.update { it.copy(programs = result.getOrNull() ?: emptyList()) }
            }
        }
    }

    private fun loadStreak() {
        viewModelScope.launch(Dispatchers.IO) {
            // Streak is loaded via StateFlow from engine
        }
    }

    private fun startSession(session: MeditationSession) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = meditationEngine.startSession(session)
            if (result.isFailure) {
                _events.trySend(MeditationEvent.ShowError("Failed to start session: ${result.exceptionOrNull()?.message}"))
            }
        }
    }

    private fun pauseSession() {
        viewModelScope.launch(Dispatchers.IO) {
            meditationEngine.pauseSession()
        }
    }

    private fun resumeSession() {
        viewModelScope.launch(Dispatchers.IO) {
            meditationEngine.resumeSession()
        }
    }

    private fun stopSession() {
        viewModelScope.launch(Dispatchers.IO) {
            meditationEngine.stopSession()
        }
    }

    private fun startBreathing(pattern: BreathingPattern) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = meditationEngine.startBreathing(pattern)
            if (result.isFailure) {
                _events.trySend(MeditationEvent.ShowError("Failed to start breathing: ${result.exceptionOrNull()?.message}"))
            }
        }
    }

    private fun stopBreathing() {
        meditationEngine.stopBreathing()
    }

    private fun completeSession(moodBefore: com.lifeos.domain.model.Mood?, moodAfter: com.lifeos.domain.model.Mood?) {
        // Session completion is handled automatically by engine
        _events.trySend(MeditationEvent.ShowToast("Session completed!"))
    }

    private fun toggleFavorite(sessionId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            // In production: update session favorite status
        }
    }

    suspend fun initialize(): Result<Unit> {
        return meditationEngine.initialize()
    }

    override fun onCleared() {
        meditationEngine.shutdown()
        super.onCleared()
    }
}