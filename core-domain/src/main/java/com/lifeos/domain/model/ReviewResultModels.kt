package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

/**
 * A single spaced-repetition review result for a flashcard
 */
@Entity(tableName = "ReviewResult")
data class ReviewResult(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val cardId: String,
    val reviewTime: Instant,
    val rating: Int, // 1 = Again, 2 = Hard, 3 = Good, 4 = Easy
    val durationMs: Long = 0,
    val stability: Float = 0f,
    val difficulty: Float = 0f
)
