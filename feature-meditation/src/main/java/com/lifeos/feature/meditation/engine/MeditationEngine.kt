package com.lifeos.feature.meditation.engine

import android.app.Application
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.lifeos.common.Result
import com.lifeos.data.dao.HrvDataDao
import com.lifeos.data.dao.MeditationEntryDao
import com.lifeos.data.dao.MeditationProgramDao
import com.lifeos.data.dao.MeditationReminderDao
import com.lifeos.data.dao.MeditationSessionDao
import com.lifeos.data.dao.MeditationStreakDao
import com.lifeos.domain.model.BackgroundTrack
import com.lifeos.domain.model.BreathingPattern
import com.lifeos.domain.model.Difficulty
import com.lifeos.domain.model.HrvDataPoint
import com.lifeos.domain.model.HrvSource
import com.lifeos.domain.model.MeditationEntry
import com.lifeos.domain.model.MeditationProgram
import com.lifeos.domain.model.MeditationReminder
import com.lifeos.domain.model.MeditationSession
import com.lifeos.domain.model.MeditationStreak
import com.lifeos.domain.model.MeditationType
import com.lifeos.domain.model.Mood
import com.lifeos.domain.model.ProgramCategory
import java.time.LocalDate
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel
import java.io.IOException
import java.time.Duration
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject

/**
 * Meditation Engine: Guided sessions, breathing exercises, ambient sounds, HRV correlation
 */
class MeditationEngine @Inject constructor(
    private val application: Application,
    private val sessionDao: MeditationSessionDao,
    private val entryDao: MeditationEntryDao,
    private val programDao: MeditationProgramDao,
    private val streakDao: MeditationStreakDao,
    private val reminderDao: MeditationReminderDao,
    private val hrvDao: HrvDataDao
) {

    private val TAG = "MeditationEngine"
    private val scope = CoroutineScope(Dispatchers.IO)

    // Initialization state
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized = _isInitialized.asStateFlow()

    // Media players
    private var voicePlayer: MediaPlayer? = null
    private var backgroundPlayer: MediaPlayer? = null
    private val audioManager = application.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var audioFocusRequest: AudioFocusRequest? = null

    // Vibrator for haptic breathing cues
    private val vibrator = application.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    // Current session state
    private val _currentSession = MutableStateFlow<MeditationSession?>(null)
    val currentSession = _currentSession.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused = _isPaused.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition = _currentPosition.asStateFlow()

    private val _breathingPhase = MutableStateFlow<BreathingPhase>(BreathingPhase.IDLE)
    val breathingPhase = _breathingPhase.asStateFlow()

    private val _sessionProgress = MutableStateFlow(0f)
    val sessionProgress = _sessionProgress.asStateFlow()

    private val _dailySummary = MutableStateFlow<com.lifeos.domain.model.DailyMeditationSummary?>(null)
    val dailySummary = _dailySummary.asStateFlow()

    private val _streak = MutableStateFlow<MeditationStreak?>(null)
    val streak = _streak.asStateFlow()

    suspend fun initialize(): Result<Unit> = try {
        loadStreak()
        loadDailySummary(LocalDate.now())
        scheduleReminders()
        initAudioFocus()
        _isInitialized.value = true
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // ========================================================================
    // Session Management
    // ========================================================================

    suspend fun getSessions(
        type: MeditationType? = null,
        difficulty: Difficulty? = null,
        favoritesOnly: Boolean = false
    ): Result<List<MeditationSession>> = try {
        val sessions = when {
            favoritesOnly -> sessionDao.getFavorites()
            type != null -> sessionDao.getByType(type)
            difficulty != null -> sessionDao.getByDifficulty()
            else -> sessionDao.getFavorites() // Default to favorites for now
        }
        Result.success(sessions)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun searchSessions(query: String): Result<List<MeditationSession>> = try {
        val sessions = sessionDao.search(query, 20)
        Result.success(sessions)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // ========================================================================
    // Audio Playback
    // ========================================================================

    @Suppress("DEPRECATION")
    private suspend fun initAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()

            audioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attributes)
                .setAcceptsDelayedFocusGain(true)
                .setOnAudioFocusChangeListener { focusChange ->
                    when (focusChange) {
                        AudioManager.AUDIOFOCUS_LOSS -> scope.launch { pauseSession() }
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> scope.launch { pauseSession() }
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                            voicePlayer?.setVolume(0.2f, 0.2f)
                            backgroundPlayer?.setVolume(0.1f, 0.1f)
                        }
                        AudioManager.AUDIOFOCUS_GAIN -> {
                            voicePlayer?.setVolume(1.0f, 1.0f)
                            backgroundPlayer?.setVolume(0.3f, 0.3f)
                        }
                    }
                }
                .build()
        } else {
            // Legacy path for API < 26: use the deprecated requestAudioFocus with a listener.
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                { focusChange ->
                    when (focusChange) {
                        AudioManager.AUDIOFOCUS_LOSS -> scope.launch { pauseSession() }
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> scope.launch { pauseSession() }
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                            voicePlayer?.setVolume(0.2f, 0.2f)
                            backgroundPlayer?.setVolume(0.1f, 0.1f)
                        }
                        AudioManager.AUDIOFOCUS_GAIN -> {
                            voicePlayer?.setVolume(1.0f, 1.0f)
                            backgroundPlayer?.setVolume(0.3f, 0.3f)
                        }
                    }
                },
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            )
        }
    }

    suspend fun startSession(session: MeditationSession): Result<Unit> {
        return try {
            _currentSession.value = session
            _isPlaying.value = true
            _isPaused.value = false
            _currentPosition.value = 0
            _sessionProgress.value = 0f

            // Request audio focus
            val focusRequest = audioFocusRequest ?: return Result.failure(Exception("Audio focus not initialized"))
            val focusResult = audioManager.requestAudioFocus(focusRequest)
            if (focusResult != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                return Result.failure(Exception("Could not gain audio focus"))
            }

            // Start voice player if audio available
            session.audioPath?.let { audioPath ->
                voicePlayer = MediaPlayer().apply {
                    setDataSource(audioPath)
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    setOnCompletionListener { scope.launch { onSessionComplete() } }
                    prepare()
                    start()
                }
            }

            // Start background track
            session.backgroundTrack?.takeIf { it != BackgroundTrack.NONE }?.let { track ->
                backgroundPlayer = MediaPlayer().apply {
                    setDataSource(track.audioPath)
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    isLooping = track.loop
                    setVolume(track.volume, track.volume)
                    prepare()
                    start()
                }
            }

            // Start progress tracking
            startProgressTracking(session)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun startProgressTracking(session: MeditationSession) {
        scope.launch {
            val totalDuration = session.durationMinutes * 60 * 1000L
            while (_isPlaying.value && !_isPaused.value) {
                val position = voicePlayer?.currentPosition ?: backgroundPlayer?.currentPosition ?: 0
                _currentPosition.value = position.toLong()
                _sessionProgress.value = (position.toFloat() / totalDuration).coerceIn(0f, 1f)

                if (position >= totalDuration) {
                    onSessionComplete()
                    break
                }

                kotlinx.coroutines.delay(1000)
            }
        }
    }

    suspend fun pauseSession(): Result<Unit> = try {
        _isPaused.value = true
        voicePlayer?.pause()
        backgroundPlayer?.pause()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun resumeSession(): Result<Unit> = try {
        _isPaused.value = false
        voicePlayer?.start()
        backgroundPlayer?.start()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun stopSession(): Result<Unit> = try {
        _isPlaying.value = false
        _isPaused.value = false

        voicePlayer?.apply {
            stop()
            release()
        }
        voicePlayer = null

        backgroundPlayer?.apply {
            stop()
            release()
        }
        backgroundPlayer = null

        audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }

        _currentSession.value = null
        _currentPosition.value = 0
        _sessionProgress.value = 0f

        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    private suspend fun onSessionComplete() {
        val session = _currentSession.value
        if (session != null) {
            completeSession(session)
        }
        stopSession()
    }

    // ========================================================================
    // Breathing Exercises
    // ========================================================================

    sealed interface BreathingPhase {
        object IDLE : BreathingPhase
        data class INHALE(val progress: Float) : BreathingPhase
        data class HOLD(val progress: Float) : BreathingPhase
        data class EXHALE(val progress: Float) : BreathingPhase
        data class HOLD_AFTER_EXHALE(val progress: Float) : BreathingPhase
        data class COMPLETE(val cycle: Int, val totalCycles: Int) : BreathingPhase
    }

    suspend fun startBreathing(pattern: BreathingPattern): Result<Unit> = try {
        scope.launch {
            _breathingPhase.value = BreathingPhase.INHALE(0f)

            repeat(pattern.cycles) { cycle ->
                // Inhale
                animateBreathingPhase(BreathingPhase.INHALE(0f), pattern.inhaleSeconds)
                if (!_isPlaying.value) return@launch

                // Hold
                if (pattern.holdSeconds > 0) {
                    animateBreathingPhase(BreathingPhase.HOLD(0f), pattern.holdSeconds)
                    if (!_isPlaying.value) return@launch
                }

                // Exhale
                animateBreathingPhase(BreathingPhase.EXHALE(0f), pattern.exhaleSeconds)
                if (!_isPlaying.value) return@launch

                // Hold after exhale
                if (pattern.holdAfterExhaleSeconds > 0) {
                    animateBreathingPhase(BreathingPhase.HOLD_AFTER_EXHALE(0f), pattern.holdAfterExhaleSeconds)
                    if (!_isPlaying.value) return@launch
                }

                _breathingPhase.value = BreathingPhase.COMPLETE(cycle + 1, pattern.cycles)
            }

            _breathingPhase.value = BreathingPhase.IDLE
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    private suspend fun animateBreathingPhase(phase: BreathingPhase, seconds: Int) {
        val steps = seconds * 10 // 100ms steps
        repeat(steps) { step ->
            if (!_isPlaying.value) return
            val progress = (step + 1).toFloat() / steps
            _breathingPhase.value = when (phase) {
                is BreathingPhase.INHALE -> BreathingPhase.INHALE(progress)
                is BreathingPhase.HOLD -> BreathingPhase.HOLD(progress)
                is BreathingPhase.EXHALE -> BreathingPhase.EXHALE(progress)
                is BreathingPhase.HOLD_AFTER_EXHALE -> BreathingPhase.HOLD_AFTER_EXHALE(progress)
                else -> phase
            }

            // Haptic feedback at phase transitions
            if (step == 0) {
                triggerHaptic(phase)
            }

            kotlinx.coroutines.delay(100)
        }
    }

    private fun triggerHaptic(phase: BreathingPhase) {
        val effect = when (phase) {
            is BreathingPhase.INHALE -> VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
            is BreathingPhase.EXHALE -> VibrationEffect.createWaveform(longArrayOf(0, 100, 50, 100), -1)
            else -> VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE)
        }
        vibrator.vibrate(effect)
    }

    fun stopBreathing() {
        _isPlaying.value = false
        _breathingPhase.value = BreathingPhase.IDLE
    }

    // ========================================================================
    // Session Completion & Tracking
    // ========================================================================

    private suspend fun completeSession(session: MeditationSession) {
        val entry = MeditationEntry(
            sessionId = session.id,
            date = LocalDate.now(),
            startTime = Instant.now().minusSeconds(session.durationMinutes * 60L),
            endTime = Instant.now(),
            durationMinutes = session.durationMinutes,
            completed = true
        )

        entryDao.insert(entry)
        updateStreak()
        loadDailySummary(LocalDate.now())
    }

    private suspend fun updateStreak() {
        val currentStreak = streakDao.getStreak() ?: MeditationStreak()
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        val todayCount = entryDao.countForDate(today)
        val yesterdayCount = entryDao.countForDate(yesterday)

        var newStreak = currentStreak.currentStreak
        var newLongest = currentStreak.longestStreak
        var newTotal = currentStreak.totalSessions + todayCount
        var newMinutes = currentStreak.totalMinutes + (entryDao.totalMinutesForDate(today) ?: 0)

        if (todayCount > 0) {
            if (yesterdayCount > 0 || currentStreak.currentStreak == 0) {
                newStreak = if (yesterdayCount > 0) currentStreak.currentStreak + 1 else 1
            }
        } else if (yesterdayCount == 0 && currentStreak.currentStreak > 0) {
            newStreak = 0
        }

        newLongest = maxOf(newLongest, newStreak)

        val updatedStreak = MeditationStreak(
            currentStreak = newStreak,
            longestStreak = newLongest,
            totalSessions = newTotal,
            totalMinutes = newMinutes,
            lastSessionDate = if (todayCount > 0) today else currentStreak.lastSessionDate,
            lastUpdated = Instant.now()
        )

        streakDao.insert(updatedStreak)
        _streak.value = updatedStreak
    }

    private fun loadStreak() {
        scope.launch {
            val streak = streakDao.getStreak()
            _streak.value = streak
        }
    }

    // ========================================================================
    // Daily Summary
    // ========================================================================

    private fun loadDailySummary(date: LocalDate) {
        scope.launch {
            val entries = entryDao.getEntriesForDate(date)
            val totalMinutes = entries.sumOf { it.durationMinutes }
            val types = entries.map { sessionDao.getById(it.sessionId)?.type }.filterNotNull().toSet()

            val summary = com.lifeos.domain.model.DailyMeditationSummary(
                date = date,
                sessions = entries,
                totalMinutes = totalMinutes,
                sessionCount = entries.size,
                types = types
            )

            _dailySummary.value = summary
        }
    }

    // ========================================================================
    // Programs
    // ========================================================================

    suspend fun getPrograms(category: ProgramCategory? = null): Result<List<MeditationProgram>> = try {
        val programs = category?.let { programDao.getByCategory(it) } ?: programDao.getAll()
        Result.success(programs)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // ========================================================================
    // HRV Tracking
    // ========================================================================

    suspend fun recordHrv(hrvMs: Int, heartRate: Int, source: HrvSource = HrvSource.MANUAL): Result<Unit> = try {
        val dataPoint = HrvDataPoint(
            timestamp = Instant.now(),
            hrvMs = hrvMs,
            heartRate = heartRate,
            source = source
        )
        hrvDao.insert(dataPoint)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getAverageHrv(date: LocalDate): Result<Double?> = try {
        val avg = hrvDao.getAverageHrvForDate(date)
        Result.success(avg)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // ========================================================================
    // Reminders
    // ========================================================================

    private fun scheduleReminders() {
        scope.launch {
            val reminders = reminderDao.getEnabledReminders()
            reminders.forEach { reminder ->
                scheduleReminder(reminder)
            }
        }
    }

    private fun scheduleReminder(reminder: MeditationReminder) {
        // Implementation similar to HabitEngine
    }

    // ========================================================================
    // Cleanup
    // ========================================================================

    fun shutdown() {
        // Cancel the engine scope first so no new coroutines can launch on it,
        // then stop playback and breathing on the main-safe path.
        scope.cancel()
        stopBreathing()
        runCatching {
            voicePlayer?.run { stop(); release() }
            backgroundPlayer?.run { stop(); release() }
        }
        voicePlayer = null
        backgroundPlayer = null
        _isPlaying.value = false
        _isPaused.value = false
        _breathingPhase.value = BreathingPhase.IDLE
    }
}