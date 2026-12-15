package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * A smart home device
 */
@Entity(tableName = "Device")
data class Device(
    @PrimaryKey
    val id: String,
    val name: String,
    val roomId: String? = null,
    val type: DeviceType,
    val brand: String? = null,
    val model: String? = null,
    val favorite: Boolean = false,
    val online: Boolean = false,
    val state: DeviceState = DeviceState.UNKNOWN,
    val lastSeen: Instant? = null,
    val attributes: Map<String, Any> = emptyMap(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
