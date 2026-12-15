package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

import java.time.Instant
import java.util.UUID

/**
 * Voice command types supported by the voice assistant
 */
enum class VoiceCommandType {
    NAVIGATE,           // "Go to Focus screen"
    QUERY,              // "What's my schedule?"
    CONTROL,            // "Start timer"
    DICTATE,            // "Note: buy milk"
    SEARCH,             // "Find my notes about project"
    SETTINGS,           // "Enable dark mode"
    HELP,               // "What can you do?"
    UNKNOWN
}

/**
 * Voice session state
 */
enum class VoiceSessionState {
    IDLE,
    LISTENING,
    PROCESSING,
    SPEAKING,
    ERROR
}

/**
 * Voice command recognized from speech
 */
@Entity(tableName = "VoiceCommand")
data class VoiceCommand(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val timestamp: Instant = Instant.now(),
    val type: VoiceCommandType,
    val rawText: String,
    val intent: String,           // Extracted intent
    val entities: Map<String, String> = emptyMap(),  // Extracted entities
    val confidence: Float = 0.0f, // ASR confidence
    val executed: Boolean = false,
    val responseText: String? = null
) {
    companion object {
        fun create(text: String, type: VoiceCommandType = VoiceCommandType.UNKNOWN): VoiceCommand {
            return VoiceCommand(rawText = text, type = type, intent = "")
        }
    }
}

/**
 * Voice note transcribed from speech
 */
@Entity(tableName = "VoiceNote")
data class VoiceNote(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val timestamp: Instant = Instant.now(),
    val audioPath: String,        // Path to recorded audio file
    val transcript: String,       // Transcribed text
    val durationSeconds: Int,
    val language: String = "en-US",
    val confidence: Float = 0.0f,
    val tags: List<String> = emptyList(),
    val sourceType: VectorSourceType = VectorSourceType.LIFELOG
)

/**
 * TTS (Text-to-Speech) configuration
 */
data class TtsSettings(
    val enabled: Boolean = true,
    val voiceId: String = "default",      // Piper voice ID
    val speed: Float = 1.0f,              // 0.5 - 2.0
    val pitch: Float = 1.0f,              // 0.5 - 2.0
    val volume: Float = 1.0f,             // 0.0 - 1.0
    val language: String = "en-US"
)

/**
 * ASR (Automatic Speech Recognition) configuration
 */
data class AsrSettings(
    val enabled: Boolean = true,
    val modelSize: AsrModelSize = AsrModelSize.BASE,  // TINY, BASE, SMALL, MEDIUM, LARGE
    val language: String = "en-US",
    val vadThreshold: Float = 0.5f,       // Voice activity detection threshold
    val silenceTimeoutMs: Long = 2000,    // Stop listening after silence
    val maxRecordingSeconds: Int = 60
)

enum class AsrModelSize(val approxSizeMb: Int) {
    TINY(39),      // ~39 MB, fastest, lowest accuracy
    BASE(74),      // ~74 MB, good balance
    SMALL(244),    // ~244 MB, better accuracy
    MEDIUM(769),   // ~769 MB, high accuracy
    LARGE(1550);   // ~1.5 GB, highest accuracy
}

/**
 * Voice assistant response
 */
data class VoiceResponse(
    val text: String,
    val action: VoiceAction? = null,
    val ttsText: String? = null  // If different from text (e.g., shortened for speech)
)

sealed interface VoiceAction {
    data class Navigate(val route: String) : VoiceAction
    data class ExecuteCommand(val command: String, val params: Map<String, String>) : VoiceAction
    data class ShowScreen(val screen: String) : VoiceAction
    data object NoOp : VoiceAction
}

/**
 * Wake word detection configuration
 */
data class WakeWordSettings(
    val enabled: Boolean = true,
    val wakeWords: List<String> = listOf("hey lifeos", "okay lifeos", "lifeos"),
    val sensitivity: Float = 0.5f,
    val requireExactMatch: Boolean = false
)

/**
 * Voice training data for personalization
 */
data class VoiceProfile(
    val userId: String,
    val wakeWordEmbeddings: List<FloatArray> = emptyList(),
    val commandHistory: List<VoiceCommand> = emptyList(),
    val preferredLanguage: String = "en-US",
    val accentAdaptation: Float = 0.0f,
    val lastUpdated: Instant = Instant.now()
)