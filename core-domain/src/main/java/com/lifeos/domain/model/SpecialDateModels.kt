package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.util.UUID

/**
 * A special date associated with a contact (birthday, anniversary, etc.)
 */
@Entity(tableName = "SpecialDate")
data class SpecialDate(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val contactId: String,
    val date: LocalDate,
    val type: SpecialDateType,
    val title: String? = null,
    val notes: String? = null,
    val recurring: Boolean = false
)
