package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

import java.time.Instant

@Entity(tableName = "MeditationProgram")
data class MeditationProgram(

    @PrimaryKey

    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val category: ProgramCategory,
    val durationMinutes: Int,
    val totalDays: Int = 0,
    val level: String = "Beginner",
    val audioUrl: String? = null,
    val imageUrl: String? = null,
    val createdAt: Instant = Instant.now()
)
