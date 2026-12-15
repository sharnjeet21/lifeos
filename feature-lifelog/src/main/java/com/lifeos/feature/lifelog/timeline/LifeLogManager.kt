package com.lifeos.feature.lifelog.timeline

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.domain.model.LifeLogEntry
import com.lifeos.domain.model.LifeLogType
import com.lifeos.domain.repository.LifeLogRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import java.time.Instant

@Singleton
class LifeLogManager @Inject constructor(
    private val application: Application,
    private val lifeLogRepository: LifeLogRepository,
    private val scope: CoroutineScope
) {
    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    
    // State
    private val _recentEntries = MutableStateFlow<List<LifeLogEntry>>(emptyList())
    val recentEntries: StateFlow<List<LifeLogEntry>> = _recentEntries
    
    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording
    
    suspend fun initialize(): Result<Unit> = withIO {
        loadRecentEntries()
        Result.success(Unit)
    }
    
    private fun loadRecentEntries() {
        scope.launch(Dispatchers.IO) {
            val now = Instant.now()
            val startOfDay = now.atZone(java.time.ZoneId.systemDefault()).toLocalDate().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()
            val endOfDay = startOfDay.plusSeconds(24 * 60 * 60)
            val result = lifeLogRepository.getEntries(startOfDay, endOfDay)
            result.onSuccess { entries ->
                _recentEntries.value = entries
            }
        }
    }
    
    suspend fun insertEntry(entry: LifeLogEntry): Result<Long> = withIO {
        val result = lifeLogRepository.insertEntry(entry)
        _recentEntries.value = listOf(entry) + _recentEntries.value.filter { it.id != entry.id }
        result
    }
    
    suspend fun getEntriesByType(type: LifeLogType, start: Instant, end: Instant): Result<List<LifeLogEntry>> = withIO {
        lifeLogRepository.getEntriesByType(type, start, end)
    }
    
    fun observeRecentEntries(): StateFlow<List<LifeLogEntry>> = _recentEntries
}
