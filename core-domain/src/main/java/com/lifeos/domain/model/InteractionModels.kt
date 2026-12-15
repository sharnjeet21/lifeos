package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

/**
 * A logged interaction with a contact
 */
@Entity(tableName = "Interaction")
data class Interaction(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val contactId: String,
    val type: InteractionType,
    val date: Instant = Instant.now(),
    val durationMinutes: Int = 0,
    val quality: Int = 3, // 1 = very negative ... 5 = very positive
    val mood: InteractionMood = InteractionMood.NEUTRAL,
    val initiatedByMe: Boolean = true,
    val notes: String? = null,
    val location: String? = null
)
