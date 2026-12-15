package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

enum class MeditationType(
    val displayName: String,
    val icon: String
) {
    GUIDED("Guided", "🎧"),
    BREATHING("Breathing", "🫁"),
    MANTRAS("Mantras", "🕉️"),
    BODY_SCAN("Body Scan", "🧘"),
    LOVING_KINDNESS("Loving Kindness", "💚"),
    WALKING("Walking", "🚶"),
    UNGUIDED("Unguided", "⏱️"),
    SLEEP("Sleep", "😴"),
    FOCUS("Focus", "🎯"),
    GRATITUDE("Gratitude", "🙏");
}

/**
 * Breathing pattern
 */
data class BreathingPattern(
    val name: String,
    val inhaleSeconds: Int,
    val holdSeconds: Int,
    val exhaleSeconds: Int,
    val holdAfterExhaleSeconds: Int = 0,
    val cycles: Int = 4,
    val description: String = ""
) {
    val totalCycleSeconds: Int = inhaleSeconds + holdSeconds + exhaleSeconds + holdAfterExhaleSeconds
    val totalDurationSeconds: Int = totalCycleSeconds * cycles

    companion object {
        val BOX_BREATHING = BreathingPattern(
            name = "Box Breathing",
            inhaleSeconds = 4,
            holdSeconds = 4,
            exhaleSeconds = 4,
            holdAfterExhaleSeconds = 4,
            cycles = 4,
            description = "Equal inhale, hold, exhale, hold - used by Navy SEALs"
        )

        val FOUR_SEVEN_EIGHT = BreathingPattern(
            name = "4-7-8 Breathing",
            inhaleSeconds = 4,
            holdSeconds = 7,
            exhaleSeconds = 8,
            cycles = 4,
            description = "Calming technique for anxiety and sleep"
        )

        val ALTERNATE_NOSTRIL = BreathingPattern(
            name = "Alternate Nostril",
            inhaleSeconds = 4,
            holdSeconds = 4,
            exhaleSeconds = 6,
            cycles = 6,
            description = "Nadi Shodhana - balances left/right brain"
        )

        val COHERENT_BREATHING = BreathingPattern(
            name = "Coherent Breathing",
            inhaleSeconds = 5,
            holdSeconds = 0,
            exhaleSeconds = 5,
            cycles = 10,
            description = "5 breaths per minute - optimal HRV"
        )

        val TACTICAL_BREATHING = BreathingPattern(
            name = "Tactical Breathing",
            inhaleSeconds = 4,
            holdSeconds = 4,
            exhaleSeconds = 4,
            holdAfterExhaleSeconds = 4,
            cycles = 4,
            description = "Stress reduction under pressure"
        )
    }
}

/**
 * Meditation session
 */
@Entity(tableName = "MeditationSession")
data class MeditationSession(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val type: MeditationType,
    val durationMinutes: Int,
    val audioPath: String? = null,           // Local audio file
    val audioUrl: String? = null,            // Remote URL
    val backgroundTrack: BackgroundTrack? = null,
    val breathingPattern: BreathingPattern? = null,
    val difficulty: Difficulty = Difficulty.BEGINNER,
    val instructor: String? = null,
    val isFavorite: Boolean = false
)

enum class Difficulty(
    val displayName: String,
    val icon: String
) {
    BEGINNER("Beginner", "🌱"),
    INTERMEDIATE("Intermediate", "🌿"),
    ADVANCED("Advanced", "🌳");
}

/**
 * Background audio track
 */
data class BackgroundTrack(

    @PrimaryKey

    val id: String,
    val name: String,
    val audioPath: String,
    val volume: Float = 0.3f,               // 0.0 - 1.0
    val loop: Boolean = true
) {
    companion object {
        val NATURE_RAIN = BackgroundTrack("nature_rain", "Rain", "rain.mp3")
        val NATURE_OCEAN = BackgroundTrack("nature_ocean", "Ocean Waves", "ocean.mp3")
        val NATURE_FOREST = BackgroundTrack("nature_forest", "Forest", "forest.mp3")
        val WHITE_NOISE = BackgroundTrack("white_noise", "White Noise", "white_noise.mp3")
        val PINK_NOISE = BackgroundTrack("pink_noise", "Pink Noise", "pink_noise.mp3")
        val BINAURAL_ALPHA = BackgroundTrack("binaural_alpha", "Alpha Waves (10Hz)", "binaural_alpha.mp3")
        val BINAURAL_THETA = BackgroundTrack("binaural_theta", "Theta Waves (6Hz)", "binaural_theta.mp3")
        val NONE = BackgroundTrack("none", "None", "")
    }
}

/**
 * Meditation program (multi-day course)
 */
enum class ProgramCategory(
    val displayName: String,
    val icon: String
) {
    BASICS("Basics", "🌱"),
    STRESS_RELIEF("Stress Relief", "😌"),
    SLEEP("Better Sleep", "😴"),
    FOCUS("Focus & Clarity", "🎯"),
    EMOTIONAL("Emotional Wellbeing", "💚"),
    SPIRITUAL("Spiritual Growth", "🕉️"),
    PERFORMANCE("Peak Performance", "⚡");
}

/**
 * Meditation entry (completed session)
 */
@Entity(tableName = "MeditationEntry")
data class MeditationEntry(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val sessionId: String,
    val date: LocalDate,
    val startTime: Instant,
    val endTime: Instant,
    val durationMinutes: Int,
    val completed: Boolean = true
)

enum class Mood(
    val value: Int,
    val label: String,
    val icon: String
) {
    VERY_STRESSED(1, "Very Stressed", "😰"),
    STRESSED(2, "Stressed", "😟"),
    NEUTRAL(3, "Neutral", "😐"),
    CALM(4, "Calm", "😌"),
    VERY_CALM(5, "Very Calm", "😇");
}

/**
 * Meditation streak
 */
@Entity(tableName = "MeditationStreak")
data class MeditationStreak(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalSessions: Int = 0,
    val totalMinutes: Int = 0,
    val lastSessionDate: LocalDate? = null,
    val lastUpdated: Instant = Instant.now()
)

/**
 * Daily meditation summary
 */
data class DailyMeditationSummary(
    val date: LocalDate,
    val sessions: List<MeditationEntry> = emptyList(),
    val totalMinutes: Int = 0,
    val sessionCount: Int = 0,
    val types: Set<MeditationType> = emptySet()
)

/**
 * HRV (Heart Rate Variability) data point
 */
@Entity(tableName = "HrvDataPoint")
data class HrvDataPoint(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val timestamp: Instant,
    val hrvMs: Int,                         // RMSSD in milliseconds
    val heartRate: Int,                     // BPM
    val source: HrvSource = HrvSource.MANUAL
)

enum class HrvSource {
    MANUAL,
    HEALTH_CONNECT,
    WEAR_OS,
    BLUETOOTH_DEVICE,
    CAMERA_PPG
}

/**
 * Meditation insight
 */
data class MeditationInsight(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val date: LocalDate,
    val type: MeditationInsightType,
    val title: String,
    val description: String,
    val metric: String? = null
)

enum class MeditationInsightType {
    STREAK_MILESTONE,
    CONSISTENCY_IMPROVING,
    CONSISTENCY_DECLINING,
    DURATION_INCREASED,
    MOOD_IMPROVEMENT,
    HRV_IMPROVEMENT,
    NEW_PERSONAL_BEST,
    PROGRAM_COMPLETION
}

/**
 * Meditation reminder
 */
@Entity(tableName = "MeditationReminder")
data class MeditationReminder(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val enabled: Boolean = true,
    val time: LocalTime = LocalTime.of(7, 0),
    val daysOfWeek: Set<java.time.DayOfWeek> = java.time.DayOfWeek.values().toSet(),
    val sessionId: String? = null,          // Specific session or random
    val type: ReminderType = ReminderType.DAILY
)

enum class ReminderType {
    DAILY,
    PROGRAM,
    CUSTOM
}

/**
 * Sound category
 */
enum class SoundCategory(
    val displayName: String,
    val icon: String
) {
    NATURE("Nature", "🌿"),
    AMBIENT("Ambient", "🌌"),
    BINAURAL("Binaural Beats", "🎵"),
    INSTRUMENTAL("Instrumental", "🎹"),
    WHITE_NOISE("White Noise", "📻"),
    CHANTS("Chants", "🕉️");
}

/**
 * Ambient sound for meditation background
 */
data class AmbientSound(
    val id: String,
    val name: String,
    val category: SoundCategory,
    val audioPath: String,
    val durationSeconds: Int = 0,
    val loop: Boolean = true
)