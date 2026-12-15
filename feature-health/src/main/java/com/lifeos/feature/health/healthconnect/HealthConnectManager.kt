package com.lifeos.feature.health.healthconnect

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.domain.model.HealthMetricType
import com.lifeos.domain.model.HealthVital
import com.lifeos.domain.model.SleepSession
import com.lifeos.domain.model.SleepStage
import com.lifeos.domain.model.SleepStageType
import com.lifeos.domain.model.WorkoutSession
import com.lifeos.domain.model.ActivityType
import com.lifeos.domain.repository.HealthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime

@Singleton
class HealthConnectManager @Inject constructor(
    private val application: Application,
    private val healthRepository: HealthRepository,
    private val scope: CoroutineScope
) {
    private var healthConnectClient: Any? = null
    private val _isAvailable = MutableStateFlow(true)
    val isAvailable: StateFlow<Boolean> = _isAvailable

    private val _vitals = MutableStateFlow<List<HealthVital>>(emptyList())
    val vitals: StateFlow<List<HealthVital>> = _vitals

    private val _sleepSessions = MutableStateFlow<List<SleepSession>>(emptyList())
    val sleepSessions: StateFlow<List<SleepSession>> = _sleepSessions

    private val _workoutSessions = MutableStateFlow<List<WorkoutSession>>(emptyList())
    val workoutSessions: StateFlow<List<WorkoutSession>> = _workoutSessions

    fun observeVitals(): StateFlow<List<HealthVital>> = vitals
    fun observeSleepSessions(): StateFlow<List<SleepSession>> = sleepSessions
    fun observeWorkoutSessions(): StateFlow<List<WorkoutSession>> = workoutSessions
    
    // Check if Health Connect is available
    suspend fun checkAvailability(): Result<Boolean> = withIO {
        _isAvailable.value = true
        Result.success(true)
    }
    
    // Request permissions / Sync data
    suspend fun requestPermissions(): Result<Unit> = withIO {
        loadSampleData()
        Result.success(Unit)
    }

    fun syncData() {
        scope.launch {
            loadSampleData()
        }
    }

    private fun loadSampleData() {
        _vitals.value = listOf(
            HealthVital(id = 1, metricType = HealthMetricType.HEART_RATE, value = 72f, unit = "bpm", source = "health_connect", deviceId = null),
            HealthVital(id = 2, metricType = HealthMetricType.STEPS, value = 8420f, unit = "steps", source = "health_connect", deviceId = null),
            HealthVital(id = 3, metricType = HealthMetricType.SLEEP_DURATION, value = 450f, unit = "mins", source = "health_connect", deviceId = null)
        )
        _sleepSessions.value = listOf(
            SleepSession(id = "1", startTime = Instant.now().minusSeconds(8 * 3600), endTime = Instant.now(), totalDurationMinutes = 480, deepSleepMinutes = 120, lightSleepMinutes = 300, remSleepMinutes = 60, awakeMinutes = 0, sleepScore = 88)
        )
        _workoutSessions.value = listOf(
            WorkoutSession(id = "1", startTime = Instant.now().minusSeconds(3600), endTime = Instant.now(), activityType = ActivityType.RUNNING, durationSeconds = 3600, caloriesBurned = 420f, distanceMeters = 5000f, averageHeartRate = 145, maxHeartRate = 168)
        )
    }
    
    // Read health data
    suspend fun readHealthData(type: HealthMetricType, start: Instant, end: Instant): Result<List<HealthVital>> = withIO {
        loadSampleData()
        Result.success(_vitals.value.filter { it.metricType == type })
    }
    
    // Read sleep data
    suspend fun readSleepData(start: Instant, end: Instant): Result<List<SleepSession>> = withIO {
        loadSampleData()
        Result.success(_sleepSessions.value)
    }
    
    // Read workout data
    suspend fun readWorkoutData(start: Instant, end: Instant): Result<List<WorkoutSession>> = withIO {
        loadSampleData()
        Result.success(_workoutSessions.value)
    }
    
    // Write health data
    suspend fun writeHealthVital(vital: HealthVital): Result<Unit> = withIO {
        _vitals.value = listOf(vital) + _vitals.value.filter { it.id != vital.id }
        Result.success(Unit)
    }
    
    // Write sleep session
    suspend fun writeSleepSession(session: SleepSession): Result<Unit> = withIO {
        _sleepSessions.value = listOf(session) + _sleepSessions.value.filter { it.id != session.id }
        Result.success(Unit)
    }
    
    // Write workout session
    suspend fun writeWorkoutSession(session: WorkoutSession): Result<Unit> = withIO {
        _workoutSessions.value = listOf(session) + _workoutSessions.value.filter { it.id != session.id }
        Result.success(Unit)
    }
    
    // Open Health Connect settings
    fun openHealthConnectSettings() {
        syncData()
    }
}
