package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

/**
 * Habit frequency type
 */
enum class HabitFrequency {
    DAILY,
    WEEKLY,
    MONTHLY,
    CUSTOM,           // Specific days of week
    INTERVAL          // Every N days
}

/**
 * Habit difficulty for scheduling
 */
enum class HabitDifficulty(
    val weight: Int
) {
    TRIVIAL(1),       // 1 min - drink water
    EASY(2),          // 5 min - stretch
    MEDIUM(3),        // 15 min - exercise
    HARD(4),          // 30 min - deep work
    VERY_HARD(5);     // 60+ min - workout
}

/**
 * Habit status
 */
enum class HabitStatus {
    ACTIVE,
    PAUSED,
    ARCHIVED,
    COMPLETED         // For finite habits (e.g., "30 day challenge")
}

/**
 * Habit reminder time
 */
data class HabitReminder(
    val enabled: Boolean = true,
    val time: LocalTime = LocalTime.of(9, 0),
    val daysOfWeek: Set<DayOfWeek> = DayOfWeek.values().toSet(),
    val customMessage: String? = null
)

/**
 * Habit streak info
 */
data class HabitStreak(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastCompletedDate: LocalDate? = null,
    val totalCompletions: Int = 0,
    val completionRate: Float = 0.0f,  // 0.0 - 1.0
    val lastUpdated: Instant = Instant.now()
)

/**
 * Habit entry (single completion)
 */
@Entity(tableName = "HabitEntry")
data class HabitEntry(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val date: LocalDate,
    val timestamp: Instant = Instant.now(),
    val completed: Boolean = true,
    val notes: String? = null,
    val quality: Int = 1,              // 1-5 quality rating
    val durationMinutes: Int? = null   // Actual time spent
)

/**
 * Habit stack (habit stacking - BJ Fogg)
 */
@Entity(tableName = "HabitStack")
data class HabitStack(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val anchorHabitId: String,         // The existing habit to stack onto
    val newHabitIds: List<String>,     // Habits to perform after anchor
    val order: Int = 0,
    val enabled: Boolean = true,
    val createdAt: Instant = Instant.now()
)

/**
 * Implementation intention (if-then planning)
 */
@Entity(tableName = "ImplementationIntention")
data class ImplementationIntention(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val trigger: String,               // "When I..."
    val action: String,                // "Then I will..."
    val context: String? = null,       // Location, time, preceding event
    val enabled: Boolean = true,
    val createdAt: Instant = Instant.now()
)

enum class HabitCategory(
    val displayName: String,
    val icon: String
) {
    HEALTH("Health", "🏥"),
    FITNESS("Fitness", "💪"),
    NUTRITION("Nutrition", "🥗"),
    SLEEP("Sleep", "😴"),
    MINDFULNESS("Mindfulness", "🧘"),
    PRODUCTIVITY("Productivity", "⚡"),
    LEARNING("Learning", "📚"),
    SOCIAL("Social", "👥"),
    FINANCE("Finance", "💰"),
    CREATIVE("Creative", "🎨"),
    ENVIRONMENT("Environment", "🌱"),
    CUSTOM("Custom", "✨");
}

/**
 * Main Habit entity
 */
@Entity(tableName = "Habit")
data class Habit(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val category: HabitCategory = HabitCategory.CUSTOM,
    val frequency: HabitFrequency = HabitFrequency.DAILY,
    val customDays: Set<DayOfWeek> = emptySet(),  // For CUSTOM frequency
    val intervalDays: Int = 1,                     // For INTERVAL frequency
    val difficulty: HabitDifficulty = HabitDifficulty.EASY,
    val estimatedDurationMinutes: Int = 5,
    val reminder: HabitReminder = HabitReminder(),
    val status: HabitStatus = HabitStatus.ACTIVE,
    val streak: HabitStreak = HabitStreak(),
    val targetCount: Int? = null,                  // For finite habits (e.g., 30 days)
    val color: Int = 0xFF6366F1.toInt(),                   // Material Indigo 500
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

/**
 * Habit analytics data
 */
data class HabitAnalytics(
    val habitId: String,
    val completionRate: Float = 0.0f,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastCompletionDate: LocalDate? = null,
    val totalCompletions: Int = 0,
    val averageDurationMinutes: Float = 0.0f,
    val qualityAverage: Float = 0.0f
)

/**
 * Habit template for quick creation
 */
data class HabitTemplate(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val category: HabitCategory = HabitCategory.CUSTOM,
    val frequency: HabitFrequency = HabitFrequency.DAILY,
    val estimatedDurationMinutes: Int = 5,
    val color: Int = 0xFF6366F1.toInt()
)

/**
 * AI-generated habit suggestion
 */
data class HabitSuggestion(
    val title: String,
    val description: String = "",
    val category: HabitCategory = HabitCategory.CUSTOM,
    val suggestedFrequency: HabitFrequency = HabitFrequency.DAILY,
    val suggestedTime: LocalTime? = null,
    val difficulty: HabitDifficulty = HabitDifficulty.EASY,
    val estimatedDurationMinutes: Int = 5,
    val confidence: Float = 0.5f,
    val reasoning: String = ""
)

/**
 * Streak summary for a habit
 */
data class Streak(
    val habitId: String,
    val current: Int = 0,
    val longest: Int = 0
)

/**
 * Habit trend direction
 */
enum class HabitTrend {
    IMPROVING,
    STABLE,
    DECLINING
}
