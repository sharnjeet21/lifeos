package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * A travel companion associated with a trip
 */
@Entity(tableName = "TravelCompanion")
data class TravelCompanion(

 @PrimaryKey

 val id: String = UUID.randomUUID().toString(),
    val tripId: String,
    val name: String,
    val role: CompanionRole = CompanionRole.COMPANION,
    val contactId: String? = null,
    val isPrimary: Boolean = false
)
