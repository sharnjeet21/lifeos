package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

@Entity(tableName = "FocusSession")
data class FocusSession(

 @PrimaryKey

 val id: Long = 0,
    val startTime: Instant = Instant.now(),
    val endTime: Instant? = null,
    val plannedDurationMinutes: Int,
    val actualDurationMinutes: Int = 0,
    val type: FocusType,
    val taskName: String?,
    val isCompleted: Boolean = false,
    val wasInterrupted: Boolean = false,
    val interruptionReason: String?,
    val breaksTaken: Int = 0,
    val totalBreakMinutes: Int = 0
)

enum class FocusType {
    POMODORO, CUSTOM_TIMER, DEEP_WORK, QUICK_FOCUS
}

@Entity(tableName = "FocusSettings")
data class FocusSettings(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val pomodoroWorkMinutes: Int = 25,
    val pomodoroShortBreakMinutes: Int = 5,
    val pomodoroLongBreakMinutes: Int = 15,
    val pomodoroSessionsBeforeLongBreak: Int = 4,
    val autoStartBreaks: Boolean = true,
    val autoStartWork: Boolean = false,
    val playSound: Boolean = true,
    val vibrate: Boolean = true,
    val blockDistractingApps: Boolean = true,
    val blockedPackages: List<String> = emptyList(),
    val allowNotificationsFrom: List<String> = emptyList(), // priority contacts
    val dailyGoalMinutes: Int = 120
)

data class AppUsageStats(
    val packageName: String,
    val appName: String,
    val totalTimeMs: Long,
    val lastTimeUsed: Instant,
    val launchCount: Int,
    val category: String
)

data class DailyFocusSummary(
    val date: Instant,
    val totalFocusMinutes: Int,
    val sessionsCompleted: Int,
    val sessionsInterrupted: Int,
    val averageSessionLength: Double,
    val longestSessionMinutes: Int,
    val goalAchieved: Boolean,
    val topDistractions: List<AppUsageStats>
)

@Entity(tableName = "FocusBlock")
data class FocusBlock(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val date: Long,
    val startTime: Long,
    val endTime: Long,
    val taskId: String?,
    val taskName: String?,
    val type: FocusType = FocusType.CUSTOM_TIMER,
    val isCompleted: Boolean = false
)

enum class BreakReminderType {
    STAND_UP, EYE_REST, WATER, STRETCH, WALK, BREATHE, CUSTOM
}

@Entity(tableName = "FocusState")
data class FocusState(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val isActive: Boolean = false,
    val sessionId: Long? = null,
    val startTime: Instant? = null,
    val plannedEndTime: Instant? = null,
    val type: FocusType? = null,
    val currentPhase: FocusPhase = FocusPhase.WORK,
    val phaseEndTime: Instant? = null,
    val completedSessions: Int = 0,
    val totalWorkMinutes: Int = 0
)

enum class FocusPhase {
    WORK, SHORT_BREAK, LONG_BREAK, COMPLETED
}

@Entity(tableName = "BreakReminder")
data class BreakReminder(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val type: BreakReminderType = BreakReminderType.STAND_UP,
    val intervalMinutes: Int = 60,
    val startTime: Long,
    val endTime: Long,
    val isActive: Boolean = true,
    val customMessage: String? = null,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true
)
