package com.lifeos.feature.context.geofence

import android.app.Application
import android.content.Context
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.domain.model.ContextEvent
import com.lifeos.domain.model.ContextType
import com.lifeos.domain.model.GeofenceRegion
import com.lifeos.domain.repository.ContextRepository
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
class GeofenceManager @Inject constructor(
    private val application: Application,
    private val contextRepository: ContextRepository,
    private val scope: CoroutineScope
) {
    private val geofencingClient = LocationServices.getGeofencingClient(application)
    
    // Active geofences
    private val _activeGeofences = MutableStateFlow<List<GeofenceRegion>>(emptyList())
    val activeGeofences: StateFlow<List<GeofenceRegion>> = _activeGeofences
    
    // Geofence transition events
    private val _geofenceEvents = MutableSharedFlow<GeofenceEvent>(extraBufferCapacity = 10)
    val geofenceEvents = _geofenceEvents
    
    private var activeGeofenceMap = mutableMapOf<String, GeofenceRegion>()
    
    // Start geofence monitoring
    suspend fun start(): Result<Unit> = withIO {
        // Geofences will be added via addGeofence()
        Result.success(Unit)
    }
    
    // Stop geofence monitoring
    suspend fun stop(): Result<Unit> = withIO {
        geofencingClient.removeGeofences(mutableListOf())
        activeGeofenceMap.clear()
        _activeGeofences.value = emptyList()
        Result.success(Unit)
    }
    
    // Add geofence
    suspend fun addGeofence(region: GeofenceRegion): Result<Unit> = withIO {
        val geofence = Geofence.Builder()
            .setRequestId(region.id)
            .setCircularRegion(region.latitude, region.longitude, region.radiusMeters)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .build()
        
        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()
        
        // Note: In production, use PendingIntent for geofence callbacks
        // geofencingClient.addGeofences(request, geofencePendingIntent)
        
        activeGeofenceMap[region.id] = region
        _activeGeofences.value = activeGeofenceMap.values.toList()
        Result.success(Unit)
    }
    
    // Remove geofence
    suspend fun removeGeofence(geofenceId: String): Result<Unit> = withIO {
        geofencingClient.removeGeofences(listOf(geofenceId))
        activeGeofenceMap.remove(geofenceId)
        _activeGeofences.value = activeGeofenceMap.values.toList()
        Result.success(Unit)
    }
    
    // Get active geofences
    fun getActiveGeofences(): List<GeofenceRegion> = _activeGeofences.value
    
    // Handle geofence transition
    fun handleTransition(event: GeofenceEvent) {
        _geofenceEvents.tryEmit(event)
        
        // Persist geofence event as context event
        val contextEvent = ContextEvent(
            contextType = ContextType.AT_HOME,
            confidence = 0.9f,
            activityType = com.lifeos.domain.model.ActivityType.STILL,
            activityConfidence = 0.9f,
            geofenceIds = listOf(event.geofenceId)
        )
        
        scope.launch { contextRepository.insertContextEvent(contextEvent) }
    }
    
    data class GeofenceEvent(
        val geofenceId: String,
        val transitionType: Int,
        val timestamp: java.time.Instant
    )
}
