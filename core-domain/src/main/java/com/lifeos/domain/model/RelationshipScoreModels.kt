package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * Computed relationship score for a contact
 */
@Entity(tableName = "RelationshipScore")
data class RelationshipScore(
    @PrimaryKey val contactId: String,
    val score: Int,
    val tier: RelationshipTier,
    val factors: ScoreFactors?,
    val trend: ScoreTrend = ScoreTrend.STABLE,
    val updatedAt: Instant = Instant.now()
)
