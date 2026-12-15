package com.lifeos.feature.voice.engine

import android.app.Application
import android.content.Context
import android.media.MediaRecorder
import android.util.Log
import com.lifeos.common.Result
import com.lifeos.data.dao.VoiceCommandDao
import com.lifeos.data.dao.VoiceNoteDao
import com.lifeos.domain.model.AsrModelSize
import com.lifeos.domain.model.AsrSettings
import com.lifeos.domain.model.TtsSettings
import com.lifeos.domain.model.VoiceCommand
import com.lifeos.domain.model.VoiceCommandType
import com.lifeos.domain.model.VoiceAction
import com.lifeos.domain.model.VoiceNote
import com.lifeos.domain.model.VoiceResponse
import com.lifeos.domain.model.VoiceSessionState
import com.lifeos.domain.model.WakeWordSettings
import com.lifeos.ml.embedding.EmbeddingGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException
import java.time.Instant
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Voice Engine: Handles ASR (Whisper.cpp via ONNX), TTS (Piper), wake word detection,
 * command processing, and voice note recording.
 *
 * Architecture:
 * - ASR: Whisper.cpp (ONNX Runtime) - on-device speech-to-text
 * - TTS: Piper (ONNX Runtime) - on-device text-to-speech
 * - Wake Word: Simple keyword spotting (can be replaced with Porcupine/Picotron)
 * - Command Processing: Intent classification using EmbeddingGenerator + LocalLLM
 */
@Singleton
class VoiceEngine @Inject constructor(
    private val application: Application,
    private val voiceCommandDao: VoiceCommandDao,
    private val voiceNoteDao: VoiceNoteDao,
    private val embeddingGenerator: EmbeddingGenerator
) {

    private val TAG = "VoiceEngine"

    // State
    private val _sessionState = MutableStateFlow(VoiceSessionState.IDLE)
    val sessionState = _sessionState.asStateFlow()

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized = _isInitialized.asStateFlow()

    private val _currentTranscript = MutableStateFlow("")
    val currentTranscript = _currentTranscript.asStateFlow()

    // Settings
    private val asrSettings = AsrSettings()
    private val ttsSettings = TtsSettings()
    private val wakeWordSettings = WakeWordSettings()

    // Audio recording
    private var mediaRecorder: MediaRecorder? = null
    private var currentAudioFile: File? = null
    private val recordingScope = CoroutineScope(Dispatchers.IO)

    // Whisper/Piper would be initialized here in production
    // private var whisper: OrtSession? = null
    // private var piper: OrtSession? = null
    private val isModelLoaded = AtomicReference(false)

    // Wake word detection (simplified - production would use Porcupine/Picotron)
    private var wakeWordDetector: WakeWordDetector? = null

    suspend fun initialize(): Result<Unit> {
        try {
            // 1. Initialize EmbeddingGenerator for command classification
            val embedResult = embeddingGenerator.initialize()
            if (embedResult.isFailure) {
                return Result.failure(embedResult.exceptionOrNull() ?: Exception("EmbeddingGenerator init failed"))
            }

            // 2. Load Whisper model (ONNX) - placeholder
            // loadWhisperModel(asrSettings.modelSize)

            // 3. Load Piper TTS model - placeholder
            // loadPiperModel(ttsSettings.voiceId)

            // 4. Initialize wake word detector
            // wakeWordDetector = WakeWordDetector(wakeWordSettings.wakeWords)

            _isInitialized.value = true
            Log.i(TAG, "VoiceEngine initialized (stub mode - models not bundled)")
            return Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "VoiceEngine initialization failed", e)
            return Result.failure(e)
        }
    }

    // ========================================================================
    // ASR (Speech-to-Text) - Whisper.cpp Integration
    // ========================================================================

    /**
     * Start listening for voice input
     * In production: starts MediaRecorder + Whisper streaming inference
     */
    suspend fun startListening(): Result<Unit> {
        try {
            if (_sessionState.value != VoiceSessionState.IDLE) {
                return Result.failure(IllegalStateException("Already listening or processing"))
            }

            _sessionState.value = VoiceSessionState.LISTENING
            _currentTranscript.value = ""

            // Start audio recording
            startRecording()

            // In production: start Whisper streaming inference
            // whisperStreamingInference()

            return Result.success(Unit)
        } catch (e: Exception) {
            _sessionState.value = VoiceSessionState.ERROR
            return Result.failure(e)
        }
    }

    /**
     * Stop listening and process recorded audio
     */
    suspend fun stopListening(): Result<VoiceCommand> {
        try {
            if (_sessionState.value != VoiceSessionState.LISTENING) {
                return Result.failure(IllegalStateException("Not listening"))
            }

            _sessionState.value = VoiceSessionState.PROCESSING

            // Stop recording
            val audioFile = stopRecording()

            if (audioFile == null || !audioFile.exists()) {
                _sessionState.value = VoiceSessionState.IDLE
                return Result.failure(Exception("No audio recorded"))
            }

            // In production: run Whisper inference on recorded audio
            // val transcript = runWhisperInference(audioFile)

            // STUB: Simulate transcript for development
            val transcript = simulateTranscript()
            _currentTranscript.value = transcript

            // Process command
            val command = processVoiceInput(transcript)

            // Save command
            voiceCommandDao.insert(command)

            // Execute command and get response
            val response = executeCommand(command)

            // Update command with response
            voiceCommandDao.markExecuted(command.id, response.text)

            // Speak response
            if (ttsSettings.enabled && response.ttsText != null) {
                speak(response.ttsText!!)
            }

            _sessionState.value = VoiceSessionState.IDLE
            return Result.success(command)
        } catch (e: Exception) {
            _sessionState.value = VoiceSessionState.ERROR
            return Result.failure(e)
        }
    }

    /**
     * Process voice input text and classify intent
     */
    internal fun processVoiceInput(transcript: String): VoiceCommand {
        val lowerText = transcript.lowercase()

        // Simple keyword-based classification (production: use EmbeddingGenerator + classifier)
        val type = when {
            lowerText.contains("go to") || lowerText.contains("open") || lowerText.contains("navigate") -> VoiceCommandType.NAVIGATE
            lowerText.contains("what") || lowerText.contains("how") || lowerText.contains("when") || lowerText.contains("show") -> VoiceCommandType.QUERY
            lowerText.contains("start") || lowerText.contains("stop") || lowerText.contains("set") || lowerText.contains("turn") -> VoiceCommandType.CONTROL
            lowerText.contains("find") || lowerText.contains("search") || lowerText.contains("look for") -> VoiceCommandType.SEARCH
            lowerText.contains("note") || lowerText.contains("remember") || lowerText.contains("write") -> VoiceCommandType.DICTATE
            lowerText.contains("setting") || lowerText.contains("config") || lowerText.contains("enable") || lowerText.contains("disable") -> VoiceCommandType.SETTINGS
            lowerText.contains("help") || lowerText.contains("what can") -> VoiceCommandType.HELP
            else -> VoiceCommandType.UNKNOWN
        }

        // Extract entities (simplified)
        val entities = extractEntities(lowerText, type)

        return VoiceCommand(
            type = type,
            rawText = transcript,
            intent = classifyIntent(lowerText, type),
            entities = entities,
            confidence = 0.85f  // Would come from ASR
        )
    }

    private fun extractEntities(text: String, type: VoiceCommandType): Map<String, String> {
        val entities = mutableMapOf<String, String>()

        when (type) {
            VoiceCommandType.NAVIGATE -> {
                if (text.contains("focus")) entities["screen"] = "focus"
                else if (text.contains("health")) entities["screen"] = "health"
                else if (text.contains("finance")) entities["screen"] = "finance"
                else if (text.contains("lifelog") || text.contains("journal")) entities["screen"] = "lifelog"
                else if (text.contains("safety")) entities["screen"] = "safety"
                else if (text.contains("home")) entities["screen"] = "home"
                else if (text.contains("ai") || text.contains("assistant")) entities["screen"] = "ai"
            }
            VoiceCommandType.CONTROL -> {
                if (text.contains("timer") || text.contains("pomodoro")) entities["action"] = "focus_timer"
                else if (text.contains("recording")) entities["action"] = "voice_recording"
            }
            VoiceCommandType.DICTATE -> {
                // Extract note content after "note" or "remember"
                val noteStart = maxOf(text.indexOf("note"), text.indexOf("remember"))
                if (noteStart >= 0) {
                    val content = text.substring(noteStart + 5).trim()
                    if (content.isNotEmpty()) entities["content"] = content
                }
            }
            else -> {}
        }

        return entities
    }

    private fun classifyIntent(text: String, type: VoiceCommandType): String {
        return when (type) {
            VoiceCommandType.NAVIGATE -> "navigation"
            VoiceCommandType.QUERY -> "information_query"
            VoiceCommandType.CONTROL -> "device_control"
            VoiceCommandType.DICTATE -> "note_creation"
            VoiceCommandType.SEARCH -> "search"
            VoiceCommandType.SETTINGS -> "settings_change"
            VoiceCommandType.HELP -> "help_request"
            else -> "unknown"
        }
    }

    // ========================================================================
    // Command Execution
    // ========================================================================

    internal fun executeCommand(command: VoiceCommand): VoiceResponse {
        return when (command.type) {
            VoiceCommandType.NAVIGATE -> {
                val screen = command.entities["screen"] ?: "home"
                VoiceResponse(
                    text = "Navigating to $screen",
                    action = VoiceAction.Navigate(route = screen),
                    ttsText = "Going to $screen"
                )
            }
            VoiceCommandType.QUERY -> {
                // In production: query relevant feature engines
                VoiceResponse(
                    text = "I'll check that for you. This would query the relevant data.",
                    ttsText = "Let me check that for you."
                )
            }
            VoiceCommandType.CONTROL -> {
                val action = command.entities["action"] ?: "unknown"
                VoiceResponse(
                    text = "Executing $action",
                    action = VoiceAction.ExecuteCommand(command = action, params = command.entities),
                    ttsText = "Starting $action"
                )
            }
            VoiceCommandType.DICTATE -> {
                val content = command.entities["content"] ?: command.rawText
                VoiceResponse(
                    text = "Note saved: $content",
                    ttsText = "Note saved"
                )
            }
            VoiceCommandType.SEARCH -> {
                VoiceResponse(
                    text = "Searching your data...",
                    ttsText = "Searching"
                )
            }
            VoiceCommandType.SETTINGS -> {
                VoiceResponse(
                    text = "Settings updated",
                    ttsText = "Done"
                )
            }
            VoiceCommandType.HELP -> {
                VoiceResponse(
                    text = "I can help you navigate, start timers, take notes, search your data, and answer questions. Try saying 'Go to Focus', 'Start timer', or 'Note: buy milk'.",
                    ttsText = "I can help with navigation, timers, notes, and questions."
                )
            }
            else -> {
                VoiceResponse(
                    text = "I didn't understand that. Try saying 'Help' for available commands.",
                    ttsText = "Sorry, I didn't catch that."
                )
            }
        }
    }

    // ========================================================================
    // TTS (Text-to-Speech) - Piper Integration
    // ========================================================================

    private fun speak(text: String) {
        _sessionState.value = VoiceSessionState.SPEAKING

        // In production: run Piper TTS inference
        // val audio = runPiperInference(text, ttsSettings)
        // playAudio(audio)

        // STUB: Simulate speech
        CoroutineScope(Dispatchers.IO).launch {
            Thread.sleep((text.length * 50).toLong().coerceAtMost(3000))
            _sessionState.value = VoiceSessionState.IDLE
        }
    }

    // ========================================================================
    // Audio Recording
    // ========================================================================

    private fun startRecording() {
        recordingScope.launch {
            try {
                val file = File(application.cacheDir, "voice_${Instant.now().toEpochMilli()}.wav")
                currentAudioFile = file

                mediaRecorder = MediaRecorder().apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                    setOutputFile(file.absolutePath)
                    prepare()
                    start()
                }
                Log.d(TAG, "Recording started: ${file.absolutePath}")
            } catch (e: IOException) {
                Log.e(TAG, "Failed to start recording", e)
            }
        }
    }

    private fun stopRecording(): File? {
        return try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            currentAudioFile
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop recording", e)
            mediaRecorder = null
            currentAudioFile
        }
    }

    // ========================================================================
    // Voice Notes
    // ========================================================================

    /**
     * Record a voice note (longer recording for memos)
     */
    suspend fun recordVoiceNote(): Result<VoiceNote> {
        try {
            _sessionState.value = VoiceSessionState.LISTENING

            startRecording()

            // Record for up to max duration or until stopped
            // In production: would have a proper stop mechanism
            Thread.sleep(5000) // STUB: 5 second recording

            val audioFile = stopRecording()

            if (audioFile == null || !audioFile.exists()) {
                return Result.failure(Exception("Recording failed"))
            }

            _sessionState.value = VoiceSessionState.PROCESSING

            // In production: transcribe with Whisper
            val transcript = simulateTranscript()
            _currentTranscript.value = transcript

            val note = VoiceNote(
                audioPath = audioFile.absolutePath,
                transcript = transcript,
                durationSeconds = 5,
                confidence = 0.9f
            )

            voiceNoteDao.insert(note)

            _sessionState.value = VoiceSessionState.IDLE
            return Result.success(note)
        } catch (e: Exception) {
            _sessionState.value = VoiceSessionState.ERROR
            return Result.failure(e)
        }
    }

    // ========================================================================
    // Wake Word Detection
    // ========================================================================

    fun startWakeWordDetection(): Result<Unit> {
        if (!wakeWordSettings.enabled) {
            return Result.failure(Exception("Wake word detection disabled"))
        }

        // In production: initialize Porcupine/Picotron
        // wakeWordDetector = WakeWordDetector(wakeWordSettings.wakeWords)
        // wakeWordDetector?.start { onWakeWordDetected() }

        return Result.success(Unit)
    }

    fun stopWakeWordDetection() {
        wakeWordDetector?.stop()
        wakeWordDetector = null
    }

    private fun onWakeWordDetected() {
        // Auto-start listening when wake word detected
        CoroutineScope(Dispatchers.IO).launch {
            startListening()
        }
    }

    // ========================================================================
    // Settings
    // ========================================================================

    fun updateAsrSettings(newSettings: AsrSettings) {
        // Would reload model if modelSize changed
    }

    fun updateTtsSettings(newSettings: TtsSettings) {
        // Would reload voice if voiceId changed
    }

    fun updateWakeWordSettings(newSettings: WakeWordSettings) {
        // Restart detector with new settings
    }

    // ========================================================================
    // Cleanup
    // ========================================================================

    fun shutdown() {
        stopWakeWordDetection()
        mediaRecorder?.apply {
            try { stop() } catch (e: Exception) {}
            release()
        }
        mediaRecorder = null
        recordingScope.cancel()
        // whisper?.close()
        // piper?.close()
        isModelLoaded.set(false)
        _isInitialized.value = false
    }

    // ========================================================================
    // STUB Methods (Replace with real implementations)
    // ========================================================================

    private fun simulateTranscript(): String {
        val transcripts = listOf(
            "Go to focus screen",
            "What's my schedule today?",
            "Start a 25 minute timer",
            "Note: buy groceries",
            "Show me my health stats",
            "How many steps today?",
            "Search for meeting notes",
            "Enable dark mode",
            "Help"
        )
        return transcripts.random()
    }

    // private fun loadWhisperModel(size: AsrModelSize) { ... }
    // private fun loadPiperModel(voiceId: String) { ... }
    // private suspend fun runWhisperInference(file: File): String { ... }
    // private suspend fun runPiperInference(text: String, settings: TtsSettings): ByteArray { ... }

    /**
     * Wake word detector interface (production: Porcupine/Picotron)
     */
    private interface WakeWordDetector {
        fun start(callback: () -> Unit)
        fun stop()
    }
}