package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

/**
 * Inferred user context from sensor fusion
 */
enum class ContextType {
    UNKNOWN, SLEEPING, COMMUTING, WORKING, EXERCISING, COOKING, SHOPPING, SOCIALIZING, DRIVING, WALKING, RUNNING, CYCLING, IN_MEETING, AT_HOME, AT_OFFICE, AT_GYM, IN_VEHICLE
}

/**
 * Raw activity from Activity Recognition API
 */
enum class ActivityType {
    STILL, WALKING, RUNNING, CYCLING, IN_VEHICLE, ON_BICYCLE, ON_FOOT, TILTING, UNKNOWN
}

@Entity(tableName = "ContextEvent")
data class ContextEvent(

 @PrimaryKey

 val id: Long = 0,
    val timestamp: Instant = Instant.now(),
    val contextType: ContextType,
    val confidence: Float, // 0.0 - 1.0
    val activityType: ActivityType,
    val activityConfidence: Float,
    val locationLatitude: Double? = null,
    val locationLongitude: Double? = null,
    val locationAccuracy: Float? = null,
    val geofenceIds: List<String> = emptyList(),
    val sensorData: Map<String, Float> = emptyMap(), // accelerometer, gyroscope, etc.
    val isManualOverride: Boolean = false
) {
    companion object {
        fun unknown() = ContextEvent(
            contextType = ContextType.UNKNOWN,
            confidence = 0f,
            activityType = ActivityType.UNKNOWN,
            activityConfidence = 0f
        )
    }
}

@Entity(tableName = "GeofenceRegion")
data class GeofenceRegion(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val name: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Float,
    val transitionTypes: Int, // ENTER, EXIT, DWELL
    val associatedContext: ContextType,
    val isActive: Boolean = true
)
