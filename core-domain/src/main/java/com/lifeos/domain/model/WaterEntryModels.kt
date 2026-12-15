package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

import java.time.Instant

@Entity(tableName = "WaterEntry")
data class WaterEntry(

    @PrimaryKey

    val id: Long = 0,
    val date: String,
    val amountMl: Int,
    val timestamp: Instant = Instant.now()
)
