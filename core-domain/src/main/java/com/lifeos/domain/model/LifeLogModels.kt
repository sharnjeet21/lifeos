package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

@Entity(tableName = "LifeLogEntry")
data class LifeLogEntry(

 @PrimaryKey

 val id: Long = 0,
    val timestamp: Instant = Instant.now(),
    val endTime: Instant? = null,
    val type: LifeLogType,
    val title: String,
    val description: String?,
    val contextType: ContextType,
    val locationLatitude: Double? = null,
    val locationLongitude: Double? = null,
    val locationName: String? = null,
    val photos: List<String> = emptyList(),
    val audioPath: String? = null,
    val associatedContacts: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val source: String = "auto",
    val metadata: Map<String, String> = emptyMap()
)

enum class LifeLogType {
    PLACE_VISIT, ACTIVITY, MEETING, CALL, MESSAGE, PHOTO_TAKEN, NOTE,
    WORKOUT, SLEEP, MEAL, MEDICATION, MOOD, ACHIEVEMENT, TRAVEL
}

@Entity(tableName = "TimelineEntry")
data class TimelineEntry(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val timestamp: Instant = Instant.now(),
    val endTime: Instant? = null,
    val type: LifeLogType,
    val title: String,
    val description: String?,
    val contextType: ContextType,
    val locationLatitude: Double? = null,
    val locationLongitude: Double? = null,
    val locationName: String? = null,
    val photos: List<String> = emptyList(),
    val audioPath: String? = null,
    val associatedContacts: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val source: String = "auto",
    val metadata: Map<String, String> = emptyMap()
)

@Entity(tableName = "Memory")
data class Memory(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val timestamp: Instant = Instant.now(),
    val title: String,
    val content: String,
    val photos: List<String> = emptyList(),
    val locationName: String? = null,
    val tags: List<String> = emptyList(),
    val mood: MoodType? = null,
    val isFavorite: Boolean = false
)

enum class MoodType {
    VERY_HAPPY, HAPPY, NEUTRAL, SAD, VERY_SAD, ANXIOUS, EXCITED, CALM, GRATEFUL, PROUD
}

@Entity(tableName = "Reflection")
data class Reflection(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val timestamp: Instant = Instant.now(),
    val type: ReflectionType,
    val content: String,
    val moodBefore: MoodType?,
    val moodAfter: MoodType?,
    val tags: List<String> = emptyList()
)

enum class ReflectionType {
    DAILY_REVIEW, WEEKLY_REVIEW, MONTHLY_REVIEW, GRATITUDE, GOAL_PROGRESS, DECISION_LOG, LEARNING
}
