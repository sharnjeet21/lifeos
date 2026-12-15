package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

@Entity(tableName = "NotificationRecord")
data class NotificationRecord(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestamp: Instant = Instant.now(),
    val isRead: Boolean = false
)
