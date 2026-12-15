package com.lifeos.feature.focus.timer

import android.app.Application
import android.media.MediaPlayer
import android.os.Vibrator
import android.provider.Settings
import android.service.notification.StatusBarNotification
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.domain.model.FocusBlock
import com.lifeos.domain.model.FocusSession
import com.lifeos.domain.model.FocusSettings
import com.lifeos.domain.model.FocusType
import com.lifeos.domain.repository.FocusRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import java.time.Instant

@Singleton
class FocusTimerEngine @Inject constructor(
    private val application: Application,
    private val focusRepository: FocusRepository,
    private val scope: CoroutineScope
) {
    // Timer state
    private val _timerState = MutableStateFlow<TimerState>(TimerState.IDLE)
    val timerState: StateFlow<TimerState> = _timerState
    
    private val _remainingSeconds = MutableStateFlow(0)
    val remainingSeconds: StateFlow<Int> = _remainingSeconds
    
    private val _currentSession = MutableStateFlow<FocusSession?>(null)
    val currentSession: StateFlow<FocusSession?> = _currentSession
    
    private val _currentPhase = MutableStateFlow<TimerPhase>(TimerPhase.WORK)
    val currentPhase: StateFlow<TimerPhase> = _currentPhase
    
    private var settings: FocusSettings = FocusSettings(id = "1")
    private var sessionCount = 0
    private var timerJob: kotlinx.coroutines.Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    
    sealed interface TimerState {
        object IDLE : TimerState
        data class RUNNING(val phase: TimerPhase, val remainingSeconds: Int) : TimerState
        data class PAUSED(val phase: TimerPhase, val remainingSeconds: Int) : TimerState
        data class COMPLETED(val session: FocusSession) : TimerState
    }
    
    enum class TimerPhase {
        WORK, SHORT_BREAK, LONG_BREAK
    }
    
    // Initialize
    suspend fun initialize() {
        val result = focusRepository.getFocusSettings()
        when (result) {
            is Result.Success -> settings = result.value
            is Result.Failure -> settings = FocusSettings(id = "1")
        }
        vibrator = application.getSystemService(Vibrator::class.java)
    }
    
    // Start a focus session
    suspend fun startSession(type: FocusType, taskName: String? = null, durationMinutes: Int? = null): Result<Unit> = withIO {
        timerJob?.cancel()
        
        val workMinutes = durationMinutes ?: when (type) {
            FocusType.POMODORO -> settings.pomodoroWorkMinutes
            FocusType.DEEP_WORK -> settings.dailyGoalMinutes
            else -> settings.pomodoroWorkMinutes
        }
        
        val session = FocusSession(
            startTime = Instant.now(),
            plannedDurationMinutes = workMinutes,
            type = type,
            taskName = taskName,
            isCompleted = false,
            wasInterrupted = false,
            interruptionReason = null
        )
        
        _currentSession.value = session
        _currentPhase.value = TimerPhase.WORK
        _remainingSeconds.value = workMinutes * 60
        _timerState.value = TimerState.RUNNING(TimerPhase.WORK, workMinutes * 60)
        
        startTimer(workMinutes * 60)
        Result.success(Unit)
    }
    
    // Start break
    suspend fun startBreak(isLongBreak: Boolean = false): Result<Unit> = withIO {
        timerJob?.cancel()
        
        val breakMinutes = if (isLongBreak) {
            settings.pomodoroLongBreakMinutes
        } else {
            settings.pomodoroShortBreakMinutes
        }
        
        val phase = if (isLongBreak) TimerPhase.LONG_BREAK else TimerPhase.SHORT_BREAK
        _currentPhase.value = phase
        _remainingSeconds.value = breakMinutes * 60
        _timerState.value = TimerState.RUNNING(phase, breakMinutes * 60)
        
        startTimer(breakMinutes * 60)
        playBreakNotification()
        Result.success(Unit)
    }
    
    // Pause timer
    fun pause() {
        val current = _timerState.value
        when (current) {
            is TimerState.RUNNING -> {
                timerJob?.cancel()
                _timerState.value = TimerState.PAUSED(current.phase, current.remainingSeconds)
            }
            is TimerState.PAUSED -> {
                _timerState.value = TimerState.RUNNING(current.phase, current.remainingSeconds)
                startTimer(current.remainingSeconds)
            }
            else -> {}
        }
    }
    
    // Stop timer
    suspend fun stop(wasInterrupted: Boolean = false, interruptionReason: String? = null): Result<Unit> = withIO {
        timerJob?.cancel()
        timerJob = null
        
        val session = _currentSession.value
        if (session != null) {
            val endTime = Instant.now()
            val actualMinutes = ((endTime.toEpochMilli() - session.startTime.toEpochMilli()) / 60000).toInt()
            
            val completedSession = session.copy(
                endTime = endTime,
                actualDurationMinutes = actualMinutes,
                isCompleted = !wasInterrupted,
                wasInterrupted = wasInterrupted,
                interruptionReason = interruptionReason
            )
            
            focusRepository.insertSession(completedSession)
            
            if (!wasInterrupted) {
                _timerState.value = TimerState.COMPLETED(completedSession)
            } else {
                _timerState.value = TimerState.IDLE
            }
            _currentSession.value = null
        }
        Result.success(Unit)
    }
    
    // Skip current phase
    suspend fun skipPhase(): Result<Unit> = withIO {
        val current = _timerState.value
        when (current) {
            is TimerState.RUNNING -> {
                timerJob?.cancel()
                when (current.phase) {
                    TimerPhase.WORK -> {
                        sessionCount++
                        val isLongBreak = sessionCount % settings.pomodoroSessionsBeforeLongBreak == 0
                        startBreak(isLongBreak)
                    }
                    TimerPhase.SHORT_BREAK, TimerPhase.LONG_BREAK -> {
                        // Continue to next work session
                        val session = _currentSession.value
                        if (session != null) {
                            startSession(session.type, session.taskName, session.plannedDurationMinutes)
                        }
                    }
                }
            }
            else -> {}
        }
        Result.success(Unit)
    }
    
    private fun startTimer(totalSeconds: Int) {
        timerJob = scope.launch(Dispatchers.Default) {
            var remaining = totalSeconds
            while (remaining > 0 && isActive) {
                delay(1000)
                remaining--
                _remainingSeconds.value = remaining
                _timerState.value = TimerState.RUNNING(_currentPhase.value, remaining)
            }
            
            if (isActive) {
                onTimerComplete()
            }
        }
    }
    
    private fun onTimerComplete() {
        val current = _timerState.value
        when (current) {
            is TimerState.RUNNING -> {
                when (current.phase) {
                    TimerPhase.WORK -> {
                        sessionCount++
                        val isLongBreak = sessionCount % settings.pomodoroSessionsBeforeLongBreak == 0
                        if (settings.autoStartBreaks) {
                            scope.launch { startBreak(isLongBreak) }
                        } else {
                            playWorkCompleteNotification()
                            _timerState.value = TimerState.IDLE
                        }
                    }
                    TimerPhase.SHORT_BREAK, TimerPhase.LONG_BREAK -> {
                        if (settings.autoStartWork) {
                            val session = _currentSession.value
                            if (session != null) {
                                scope.launch { startSession(session.type, session.taskName, session.plannedDurationMinutes) }
                            }
                        } else {
                            _timerState.value = TimerState.IDLE
                        }
                    }
                }
            }
            else -> {}
        }
    }
    
    private fun playWorkCompleteNotification() {
        if (settings.playSound) {
            playSound(Settings.System.DEFAULT_NOTIFICATION_URI.toString())
        }
        if (settings.vibrate) {
            vibrator?.vibrate(android.os.VibrationEffect.createOneShot(500, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }
    
    private fun playBreakNotification() {
        if (settings.playSound) {
            playSound(Settings.System.DEFAULT_ALARM_ALERT_URI.toString())
        }
        if (settings.vibrate) {
            vibrator?.vibrate(android.os.VibrationEffect.createOneShot(1000, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }
    
    private fun playSound(uri: String) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer.create(application, android.net.Uri.parse(uri))
            mediaPlayer?.start()
        } catch (e: Exception) {
            // Ignore sound errors
        }
    }
    
    fun updateSettings(newSettings: FocusSettings) {
        settings = newSettings
    }
    
    fun cleanup() {
        timerJob?.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
