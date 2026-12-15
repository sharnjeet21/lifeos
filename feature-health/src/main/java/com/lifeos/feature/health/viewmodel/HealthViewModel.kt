package com.lifeos.feature.health.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.common.Result
import com.lifeos.domain.model.ActivityType
import com.lifeos.domain.model.HealthMetricType
import com.lifeos.domain.model.HealthVital
import com.lifeos.domain.model.SleepSession
import com.lifeos.domain.model.WorkoutSession
import com.lifeos.domain.repository.HealthRepository
import com.lifeos.feature.health.healthconnect.HealthConnectManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.time.Instant

@HiltViewModel
class HealthViewModel @Inject constructor(
    private val manager: HealthConnectManager,
    private val repository: HealthRepository
) : ViewModel() {

    private val _vitals = MutableStateFlow<List<HealthVital>>(emptyList())
    val vitals: StateFlow<List<HealthVital>> = _vitals

    private val _sleepSessions = MutableStateFlow<List<SleepSession>>(emptyList())
    val sleepSessions: StateFlow<List<SleepSession>> = _sleepSessions

    private val _workouts = MutableStateFlow<List<WorkoutSession>>(emptyList())
    val workoutSessions: StateFlow<List<WorkoutSession>> = _workouts

    private val _isAvailable = MutableStateFlow(true)
    val isAvailable: StateFlow<Boolean> = _isAvailable

    val isDetecting: StateFlow<Boolean> = manager.isAvailable

    private var seeded = false

    init {
        viewModelScope.launch {
            seedSampleData()
            readVitals()
            readSleep()
            readWorkouts()
        }
    }

    /** Load persisted data, seeding demo data on first run. */
    private suspend fun seedSampleData() {
        if (seeded) return
        seeded = true

        val existing = repository.getVitalsByType(HealthMetricType.HEART_RATE, Instant.EPOCH, Instant.now())
        if (existing is Result.Success && existing.value.isNotEmpty()) {
            // Data already present from a previous session
            return
        }

        // Seed demo health data once so the module has content after restart
        val now = Instant.now()
        val samples = listOf(
            HealthVital(timestamp = now, metricType = HealthMetricType.HEART_RATE, value = 72f, unit = "bpm", source = "health_connect", deviceId = null),
            HealthVital(timestamp = now, metricType = HealthMetricType.STEPS, value = 8420f, unit = "steps", source = "health_connect", deviceId = null),
            HealthVital(timestamp = now, metricType = HealthMetricType.SLEEP_DURATION, value = 450f, unit = "mins", source = "health_connect", deviceId = null),
            HealthVital(timestamp = now, metricType = HealthMetricType.BLOOD_PRESSURE_SYSTOLIC, value = 118f, unit = "mmHg", source = "manual", deviceId = null)
        )
        samples.forEach { v ->
            when (val r = repository.insertHealthVital(v)) {
                is Result.Success -> Unit
                is Result.Failure -> Unit
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            readVitals()
            readSleep()
            readWorkouts()
            manager.syncData()
        }
    }

    private suspend fun readVitals() {
        // Query every metric type and merge so the "Recent Vitals" list is complete,
        // not just heart-rate samples.
        val end = Instant.now().plus(1, java.time.temporal.ChronoUnit.DAYS)
        val merged = HealthMetricType.entries.flatMap { type ->
            when (val result = repository.getVitalsByType(type, Instant.EPOCH, end)) {
                is Result.Success -> result.value
                is Result.Failure -> emptyList()
            }
        }
        _vitals.value = merged.sortedByDescending { it.timestamp }
    }

    private suspend fun readSleep() {
        val result = repository.getSleepSessions(Instant.EPOCH, Instant.now().plus(1, java.time.temporal.ChronoUnit.DAYS))
        if (result is Result.Success) {
            _sleepSessions.value = result.value.sortedByDescending { it.startTime }
        }
    }

    private suspend fun readWorkouts() {
        val result = repository.getWorkoutSessions(Instant.EPOCH, Instant.now().plus(1, java.time.temporal.ChronoUnit.DAYS))
        if (result is Result.Success) {
            _workouts.value = result.value.sortedByDescending { it.startTime }
        }
    }

    sealed interface UiEvent {
        object Refresh : UiEvent
    }

    fun onEvent(event: UiEvent) {
        viewModelScope.launch {
            when (event) {
                UiEvent.Refresh -> refresh()
            }
        }
    }
}