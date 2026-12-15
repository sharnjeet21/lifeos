package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

enum class HealthMetricType {
    HEART_RATE, HEART_RATE_VARIABILITY, STEPS, DISTANCE, CALORIES_BURNED,
    SLEEP_DURATION, SLEEP_QUALITY, SLEEP_STAGE, SPO2, RESPIRATORY_RATE,
    BODY_TEMPERATURE, BLOOD_PRESSURE_SYSTOLIC, BLOOD_PRESSURE_DIASTOLIC,
    STRESS_LEVEL, BODY_BATTERY, VO2_MAX, RESTING_HEART_RATE, FLOORS_CLIMBED,
    ACTIVE_MINUTES, EXERCISE_MINUTES, WATER_INTAKE, CAFFEINE_INTAKE
}

@Entity(tableName = "HealthVital")
data class HealthVital(

 @PrimaryKey

 val id: Long = 0,
    val timestamp: Instant = Instant.now(),
    val metricType: HealthMetricType,
    val value: Float,
    val unit: String,
    val source: String, // "health_connect", "wear_ble", "manual", "phone_sensor"
    val deviceId: String?,
    val metadata: Map<String, String> = emptyMap()
)

@Entity(tableName = "SleepSession")
data class SleepSession(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val startTime: Instant,
    val endTime: Instant,
    val totalDurationMinutes: Int,
    val deepSleepMinutes: Int,
    val lightSleepMinutes: Int,
    val remSleepMinutes: Int,
    val awakeMinutes: Int,
    val sleepScore: Int?, // 0-100
    val stages: List<SleepStage> = emptyList()
)

data class SleepStage(
    val startTime: Instant,
    val endTime: Instant,
    val stageType: SleepStageType
)

enum class SleepStageType {
    AWAKE, LIGHT, DEEP, REM
}

@Entity(tableName = "WorkoutSession")
data class WorkoutSession(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val startTime: Instant,
    val endTime: Instant?,
    val activityType: ActivityType,
    val durationSeconds: Int,
    val caloriesBurned: Float?,
    val distanceMeters: Float?,
    val averageHeartRate: Int?,
    val maxHeartRate: Int?,
    val heartRateZones: Map<String, Int> = emptyMap(), // zone -> seconds
    val gpsPoints: List<GpsPoint> = emptyList()
)

data class GpsPoint(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double?,
    val timestamp: Instant,
    val accuracy: Float?
)
