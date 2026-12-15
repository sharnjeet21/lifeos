package com.lifeos.feature.focus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.domain.model.FocusSession
import com.lifeos.domain.model.FocusSettings
import com.lifeos.domain.model.FocusType
import com.lifeos.feature.focus.timer.FocusTimerEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FocusViewModel @Inject constructor(
    private val engine: FocusTimerEngine
) : ViewModel() {

    // Expose the engine's StateFlows directly so they remain collectable
    // via collectAsStateWithLifecycle in the UI layer.
    val timerState: StateFlow<FocusTimerEngine.TimerState> = engine.timerState
    val remainingSeconds: StateFlow<Int> = engine.remainingSeconds
    val currentSession: StateFlow<FocusSession?> = engine.currentSession
    val currentPhase: StateFlow<FocusTimerEngine.TimerPhase> = engine.currentPhase

    init {
        // engine.initialize() is a suspend function (loads settings from repo).
        viewModelScope.launch {
            engine.initialize()
        }
    }

    fun startSession(
        type: FocusType,
        taskName: String? = null,
        durationMinutes: Int? = null
    ) {
        viewModelScope.launch {
            engine.startSession(type, taskName, durationMinutes)
        }
    }

    fun startBreak(isLongBreak: Boolean = false) {
        viewModelScope.launch {
            engine.startBreak(isLongBreak)
        }
    }

    fun pause() {
        viewModelScope.launch {
            engine.pause()
        }
    }

    fun stop(wasInterrupted: Boolean = false, interruptionReason: String? = null) {
        viewModelScope.launch {
            engine.stop(wasInterrupted, interruptionReason)
        }
    }

    fun skipPhase() {
        viewModelScope.launch {
            engine.skipPhase()
        }
    }

    fun updateSettings(settings: FocusSettings) {
        viewModelScope.launch {
            engine.updateSettings(settings)
        }
    }
}