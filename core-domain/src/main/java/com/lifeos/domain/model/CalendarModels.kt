package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.UUID

/**
 * Calendar event
 */
@Entity(tableName = "CalendarEvent")
data class CalendarEvent(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val startDateTime: ZonedDateTime,
    val endDateTime: ZonedDateTime,
    val allDay: Boolean = false,
    val location: String? = null,
    val calendarAccountId: String,
    val color: Int = 0xFF4285F4.toInt(),           // Default blue
    val reminderMinutes: List<Int> = emptyList(),
    val recurrenceRule: String? = null,    // RRULE string
    val attendees: List<Attendee> = emptyList(),
    val status: EventStatus = EventStatus.CONFIRMED,
    val visibility: Visibility = Visibility.DEFAULT,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    @Ignore
    val duration: Duration = Duration.between(startDateTime, endDateTime)
    @Ignore
    val durationMinutes: Long = duration.toMinutes()
}

enum class EventStatus {
    CONFIRMED,
    TENTATIVE,
    CANCELLED
}

enum class Visibility {
    DEFAULT,
    PUBLIC,
    PRIVATE,
    CONFIDENTIAL
}

data class Attendee(
    val email: String,
    val name: String? = null,
    val status: AttendeeStatus = AttendeeStatus.NEEDS_ACTION,
    val optional: Boolean = false
)

enum class AttendeeStatus {
    NEEDS_ACTION,
    ACCEPTED,
    DECLINED,
    TENTATIVE,
    DELEGATED
}

/**
 * Calendar account
 */
@Entity(tableName = "CalendarAccount")
data class CalendarAccount(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val provider: CalendarProvider = CalendarProvider.LOCAL,
    val email: String? = null,
    val color: Int = 0xFF4285F4.toInt(),
    val isDefault: Boolean = false,
    val isSyncEnabled: Boolean = true,
    val lastSyncAt: Instant? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val caldavUrl: String? = null,
    val username: String? = null,
    val password: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

enum class CalendarProvider(
    val displayName: String,
    val icon: String
) {
    GOOGLE("Google Calendar", "📅"),
    OUTLOOK("Outlook", "📧"),
    CALDAV("CalDAV", "🌐"),
    LOCAL("Local", "📱"),
    ICLOUD("iCloud", "☁️");
}

/**
 * Scheduling conflict
 */
@Entity(tableName = "Conflict")
data class Conflict(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val eventId1: String,
    val eventId2: String,
    val overlapMinutes: Int,
    val type: ConflictType,
    val severity: ConflictSeverity,
    val suggestedResolution: Resolution? = null
)

enum class ConflictType {
    OVERLAP,
    BACK_TO_BACK,
    TRAVEL_TIME,
    BUFFER_VIOLATION
}

enum class ConflictSeverity {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

data class Resolution(
    val type: ResolutionType,
    val description: String,
    val newStartTime: ZonedDateTime? = null,
    val newEndTime: ZonedDateTime? = null
)

enum class ResolutionType {
    MOVE_FIRST,
    MOVE_SECOND,
    SHORTEN_FIRST,
    SHORTEN_SECOND,
    MERGE,
    CANCEL_FIRST,
    CANCEL_SECOND
}

/**
 * Smart scheduling suggestion
 */
@Entity(tableName = "SchedulingSuggestion")
data class SchedulingSuggestion(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val proposedStart: ZonedDateTime,
    val proposedEnd: ZonedDateTime,
    val confidence: Float,                    // 0.0 - 1.0
    val reason: SuggestionReason,
    val conflictingEventIds: List<String> = emptyList()
)

enum class SuggestionReason {
    OPTIMAL_TIME_SLOT,
    AVOID_CONFLICT,
    ENERGY_MATCH,
    HABIT_STACKING,
    FOCUS_TIME,
    BUFFER_TIME,
    TRAVEL_TIME,
    WORK_HOURS,
    PERSONAL_PREFERENCE
}

/**
 * Calendar view settings
 */
enum class CalendarViewType(
    val displayName: String,
    val icon: String
) {
    DAY("Day", "📅"),
    THREE_DAY("3 Days", "📅"),
    WEEK("Week", "📅"),
    MONTH("Month", "📅"),
    AGENDA("Agenda", "📋"),
    YEAR("Year", "📅");
}

enum class BlockCategory(
    val displayName: String,
    val icon: String
) {
    WORK("Work", "💼"),
    PERSONAL("Personal", "🏠"),
    FOCUS("Focus Time", "🎯"),
    BREAK("Break", "☕"),
    EXERCISE("Exercise", "💪"),
    MEAL("Meal", "🍽️"),
    SLEEP("Sleep", "😴"),
    COMMUTE("Commute", "🚌"),
    CUSTOM("Custom", "📌");
}

/**
 * Free/busy slot
 */
data class FreeBusySlot(
    val start: ZonedDateTime,
    val end: ZonedDateTime,
    val busy: Boolean,
    val eventId: String? = null
)

/**
 * Travel time estimation
 */
data class TravelTime(
    val fromLocation: String,
    val toLocation: String,
    val durationMinutes: Int,
    val mode: TravelMode,
    val trafficLevel: TrafficLevel
)

enum class TravelMode {
    DRIVING,
    TRANSIT,
    WALKING,
    CYCLING
}

enum class TrafficLevel {
    LIGHT,
    MODERATE,
    HEAVY,
    SEVERE
}