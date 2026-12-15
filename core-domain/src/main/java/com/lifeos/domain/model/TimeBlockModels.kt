package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalTime
import java.util.UUID

/**
 * A time block on the user's schedule
 */
@Entity(tableName = "TimeBlock")
data class TimeBlock(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val startTime: LocalTime,
    val endTime: LocalTime,
    val category: BlockCategory,
    val color: Int = 0xFF4285F4.toInt(),
    val recurring: Int = 0, // 0 = false, 1 = true
    val daysOfWeek: List<Int> = emptyList(), // 1 = Monday ... 7 = Sunday
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
