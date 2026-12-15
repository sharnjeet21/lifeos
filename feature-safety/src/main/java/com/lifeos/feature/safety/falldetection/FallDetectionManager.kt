package com.lifeos.feature.safety.falldetection

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.domain.model.FallDetectionConfig
import com.lifeos.domain.model.FallSensitivity
import com.lifeos.domain.model.SafetyEvent
import com.lifeos.domain.model.SafetyEventType
import com.lifeos.domain.repository.SafetyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import java.time.Instant

@Singleton
class FallDetectionManager @Inject constructor(
    private val application: Application,
    private val safetyRepository: SafetyRepository,
    private val scope: CoroutineScope
) {
    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    
    private val _isDetecting = MutableStateFlow(false)
    val isDetecting: StateFlow<Boolean> = _isDetecting
    
    private val _fallDetected = MutableStateFlow<FallEvent?>(null)
    val fallDetected: StateFlow<FallEvent?> = _fallDetected
    
    private var config: FallDetectionConfig = FallDetectionConfig()
    private var isRegistered = false
    
    // Detection state
    private var preImpactBuffer = mutableListOf<SensorEvent>()
    private var postImpactStillnessStart: Long = 0
    private var impactDetected = false
    private var confirmationTimerJob: kotlinx.coroutines.Job? = null
    
    data class FallEvent(
        val timestamp: Instant = Instant.now(),
        val impactMagnitude: Float,
        val stillnessDuration: Long,
        val locationLatitude: Double? = null,
        val locationLongitude: Double? = null
    )
    
    suspend fun initialize(): Result<Unit> = withIO {
        val configResult = safetyRepository.getFallDetectionConfig()
        config = when (configResult) {
            is Result.Success -> configResult.value
            is Result.Failure -> FallDetectionConfig()
        }
        Result.success(Unit)
    }
    
    suspend fun startDetection(): Result<Unit> = withIO {
        if (isRegistered) return@withIO Result.success(Unit)
        if (accelerometer == null) {
            return@withIO Result.failure(IllegalStateException("No accelerometer available"))
        }
        
        sensorManager.registerListener(sensorListener, accelerometer, SensorManager.SENSOR_DELAY_FASTEST)
        isRegistered = true
        _isDetecting.value = true
        Result.success(Unit)
    }
    
    suspend fun stopDetection(): Result<Unit> = withIO {
        if (isRegistered) {
            sensorManager.unregisterListener(sensorListener)
            isRegistered = false
        }
        _isDetecting.value = false
        Result.success(Unit)
    }
    
    private val sensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            event?.let { processSensorEvent(it) }
        }
        
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }
    
    private fun processSensorEvent(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val magnitude = Math.sqrt((x * x + y * y + z * z).toDouble())
        
        // Maintain pre-impact buffer (last 2 seconds at 50Hz = 100 samples)
        preImpactBuffer.add(event)
        if (preImpactBuffer.size > 100) preImpactBuffer.removeAt(0)
        
        val threshold = when (config.sensitivity) {
            FallSensitivity.HIGH -> 15.0
            FallSensitivity.MEDIUM -> 20.0
            FallSensitivity.LOW -> 25.0
        }
        
        if (!impactDetected && magnitude > threshold) {
            // Potential impact detected
            impactDetected = true
            postImpactStillnessStart = System.currentTimeMillis()
        } else if (impactDetected) {
            // Check for post-impact stillness
            if (magnitude < 2.0) {
                val stillnessDuration = System.currentTimeMillis() - postImpactStillnessStart
                if (stillnessDuration >= config.minPostImpactStillnessMs.toLong()) {
                    // Fall confirmed
                    confirmFall(magnitude.toFloat(), stillnessDuration)
                }
            } else {
                // Movement detected, reset
                impactDetected = false
            }
        }
    }
    
    private fun confirmFall(impactMagnitude: Float, stillnessDuration: Long) {
        impactDetected = false
        val fallEvent = FallEvent(
            impactMagnitude = impactMagnitude,
            stillnessDuration = stillnessDuration
        )
        _fallDetected.value = fallEvent
        
        // Start confirmation timer
        confirmationTimerJob?.cancel()
        confirmationTimerJob = scope.launch {
            delay((config.confirmationTimeoutSeconds * 1000L).toLong())
            if (_fallDetected.value == fallEvent) {
                // User didn't cancel, trigger SOS
                triggerSos(fallEvent)
            }
        }
    }
    
    private fun triggerSos(fallEvent: FallEvent) {
        scope.launch(Dispatchers.IO) {
            // Create a safety event for the fall
            val safetyEvent = com.lifeos.domain.model.SafetyEvent(
                type = com.lifeos.domain.model.SafetyEventType.FALL_DETECTED,
                timestamp = java.time.Instant.now(),
                locationLatitude = fallEvent.locationLatitude,
                locationLongitude = fallEvent.locationLongitude,
                message = "Fall detected automatically (impact: ${fallEvent.impactMagnitude}, stillness: ${fallEvent.stillnessDuration}ms)",
                contactsNotified = emptyList(),
                emergencyServicesCalled = false
            )
            val result = safetyRepository.insertSafetyEvent(safetyEvent)
            result.onFailure { e ->
                // Log error
            }
        }
    }
    
    fun cancelFallConfirmation() {
        confirmationTimerJob?.cancel()
        confirmationTimerJob = null
        _fallDetected.value = null
    }
    
    suspend fun updateConfig(newConfig: FallDetectionConfig): Result<Unit> = withIO {
        config = newConfig
        safetyRepository.insertFallDetectionConfig(newConfig)
    }
    
    fun getCurrentConfig(): FallDetectionConfig = config
    
    fun isDetecting(): Boolean = isRegistered
}
