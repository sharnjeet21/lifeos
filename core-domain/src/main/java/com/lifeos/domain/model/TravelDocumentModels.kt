package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.util.UUID

/**
 * A travel document (passport, visa, etc.) associated with a trip
 */
@Entity(tableName = "TravelDocument")
data class TravelDocument(

 @PrimaryKey

 val id: String = UUID.randomUUID().toString(),
    val tripId: String,
    val type: DocumentType,
    val title: String,
    val number: String? = null,
    val expiryDate: LocalDate? = null,
    val issuingCountry: String? = null,
    val photoPath: String? = null,
    val notes: String? = null
)
