package com.lifeos.feature.context.engine

import android.app.Application
import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.common.launchIO
import com.lifeos.ml.classifier.ContextClassifier
import com.lifeos.domain.model.ActivityType
import com.lifeos.domain.model.ContextEvent
import com.lifeos.domain.model.ContextType
import com.lifeos.domain.model.GeofenceRegion
import com.lifeos.domain.repository.ContextRepository
import com.lifeos.feature.context.geofence.GeofenceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContextEngine @Inject constructor(
    private val application: Application,
    private val contextRepository: ContextRepository,
    private val geofenceManager: GeofenceManager,
    private val contextClassifier: ContextClassifier,
    private val scope: CoroutineScope
) {
    // Current inferred context - exposed as StateFlow for UI observation
    private val _currentContext = MutableStateFlow<ContextEvent>(ContextEvent.unknown())
    val currentContext: StateFlow<ContextEvent> = _currentContext
    
    // Raw sensor data channel for ML processing
    private val sensorDataChannel = Channel<Array<FloatArray>>(100)
    
    // Event stream for other components
    private val _contextEvents = MutableSharedFlow<ContextEvent>(replay = 1)
    val contextEvents = _contextEvents
    
    private var isRunning = false
    private var sensorJob: kotlinx.coroutines.Job? = null
    private var classifierJob: kotlinx.coroutines.Job? = null
    
    // Initialize and start context monitoring
    suspend fun start(): Result<Unit> = withIO {
        // Start geofence monitoring
        geofenceManager.start()
        
        // Start sensor data collection
        startSensorCollection()
        
        // Start ML classification loop
        startClassifier()
        
        isRunning = true
        Result.success(Unit)
    }
    
    // Stop all monitoring
    suspend fun stop(): Result<Unit> = withIO {
        sensorJob?.cancel()
        classifierJob?.cancel()
        
        sensorJob = null
        classifierJob = null
        
        isRunning = false
        Result.success(Unit)
    }
    
    // Add geofence
    suspend fun addGeofence(region: GeofenceRegion): Result<Unit> = withIO {
        geofenceManager.addGeofence(region)
        Result.success(Unit)
    }
    
    // Remove geofence
    suspend fun removeGeofence(geofenceId: String): Result<Unit> = withIO {
        geofenceManager.removeGeofence(geofenceId)
        Result.success(Unit)
    }
    
    // Get current context
    fun getCurrentContext(): ContextEvent = _currentContext.value
    
    // Start sensor data collection (accelerometer, gyroscope, etc.)
    private fun startSensorCollection() {
        sensorJob = scope.launch(Dispatchers.Default) {
            while (isRunning) {
                // Collect sensor data and send to channel
                kotlinx.coroutines.delay(100) // 10Hz sampling
            }
        }
    }
    
    // Start ML classification loop
    private fun startClassifier() {
        classifierJob = scope.launch(Dispatchers.Default) {
            while (isRunning) {
                // Classify context from sensor data
                kotlinx.coroutines.delay(1000) // Classify every second
            }
        }
    }
    
    fun cleanup() {
        scope.launch { stop() }
    }
}
