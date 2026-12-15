package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

import java.time.Instant

@Entity(tableName = "LocationShare")
data class LocationShare(

    @PrimaryKey

    val id: Long = 0,
    val shareId: String = java.util.UUID.randomUUID().toString(),
    val contactId: String,
    val contactName: String,
    val timestamp: Instant = Instant.now(),
    val expiresAt: Instant? = null,
    val isActive: Boolean = true,
    val locationSnapshot: String? = null
)
