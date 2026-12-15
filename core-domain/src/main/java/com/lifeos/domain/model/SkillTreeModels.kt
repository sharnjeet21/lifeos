package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

/**
 * A skill tree (top-level container of skill nodes)
 */
@Entity(tableName = "SkillTree")
data class SkillTree(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val category: SkillCategory,
    val icon: String = "📦",
    val color: Int = 0xFF4285F4.toInt(),
    val totalXp: Int = 0,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
