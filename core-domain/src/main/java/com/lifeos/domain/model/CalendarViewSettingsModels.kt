package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalTime

/**
 * Calendar view settings (singleton row, id = 1)
 */
@Entity(tableName = "CalendarViewSettings")
data class CalendarViewSettings(
    @PrimaryKey
    val id: Int = 1,
    val defaultView: String = "week",
    val weekStartsOn: Int = 1, // 1 = Monday ... 7 = Sunday
    val showWeekends: Boolean = true,
    val showDeclinedEvents: Boolean = false,
    val timeFormat: String = "24h", // "12h" or "24h"
    val workHoursStart: LocalTime = LocalTime.of(9, 0),
    val workHoursEnd: LocalTime = LocalTime.of(17, 0),
    val defaultCalendarIds: List<String> = emptyList(),
    val updatedAt: Instant = Instant.now()
)
