package com.lifeos.domain.model

import java.time.Instant
import java.util.UUID

/**
 * Priority level of a scheduled task.
 */
enum class TaskPriority(
    val displayName: String,
    val weight: Int
) {
    URGENT("Urgent", 4),
    HIGH("High", 3),
    MEDIUM("Medium", 2),
    LOW("Low", 1);

    companion object {
        fun fromWeight(weight: Int): TaskPriority =
            entries.firstOrNull { it.weight == weight } ?: MEDIUM
    }
}

/**
 * Relative energy level of the user for a given hour.
 */
enum class EnergyLevel(
    val displayName: String,
    /** 0.0 - 1.0 normalised intensity used for charts and scheduling weight. */
    val intensity: Float
) {
    VERY_LOW("Very Low", 0.1f),
    LOW("Low", 0.35f),
    MEDIUM("Medium", 0.55f),
    HIGH("High", 0.8f),
    VERY_HIGH("Very High", 1.0f)
}

/**
 * Energy level estimated for a single hour of the day.
 */
data class HourlyEnergy(
    /** Hour of the day, 0 - 23. */
    val hour: Int,
    val level: EnergyLevel,
    /** Confidence in the prediction, 0.0 - 1.0. */
    val confidence: Float = 0.7f
) {
    init {
        require(hour in 0..23) { "hour must be in 0..23 but was $hour" }
    }

    /** Effective energy score combining level intensity and confidence. */
    val score: Float get() = level.intensity * confidence.coerceIn(0f, 1f)
}

/**
 * A task placed on the user's daily schedule.
 */
data class ScheduledTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    val startTime: Instant,
    val endTime: Instant,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isCompleted: Boolean = false,
    val focusType: FocusType = FocusType.CUSTOM_TIMER
) {
    /** Duration of the task in minutes. */
    val durationMinutes: Long
        get() = java.time.Duration.between(startTime, endTime).toMinutes()
}