package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * Cloud sync status for a backup configuration
 */
@Entity(tableName = "CloudSyncStatus")
data class CloudSyncStatus(
    @PrimaryKey val configId: String,
    val lastSync: Instant? = null,
    val syncState: String = "IDLE",
    val progressPercent: Int = 0,
    val errorMessage: String? = null,
    val updatedAt: Instant = Instant.now()
)
