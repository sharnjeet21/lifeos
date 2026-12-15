package com.lifeos.feature.home.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.common.launchIO
import com.lifeos.common.withIO
import com.lifeos.domain.model.ContextEvent
import com.lifeos.domain.model.DailySchedule
import com.lifeos.domain.model.FocusSession
import com.lifeos.domain.model.HealthMetricType
import com.lifeos.domain.model.HealthVital
import com.lifeos.domain.model.LifeLogEntry
import com.lifeos.domain.repository.CalendarRepository
import com.lifeos.domain.repository.ContextRepository
import com.lifeos.domain.repository.FocusRepository
import com.lifeos.domain.repository.HealthRepository
import com.lifeos.domain.repository.LifeLogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@HiltViewModel
class HomeDashboardViewModel @Inject constructor(
    private val contextRepository: ContextRepository,
    private val healthRepository: HealthRepository,
    private val calendarRepository: CalendarRepository,
    private val focusRepository: FocusRepository,
    private val lifeLogRepository: LifeLogRepository
) : ViewModel() {
    
    // Current context
    private val _currentContext = MutableStateFlow<ContextEvent>(ContextEvent.unknown())
    val currentContext: StateFlow<ContextEvent> = _currentContext
    
    // Today's schedule
    private val _dailySchedule = MutableStateFlow<DailySchedule?>(null)
    val dailySchedule: StateFlow<DailySchedule?> = _dailySchedule
    
    // Health metrics
    private val _heartRate = MutableStateFlow<HealthVital?>(null)
    val heartRate: StateFlow<HealthVital?> = _heartRate
    
    private val _steps = MutableStateFlow<HealthVital?>(null)
    val steps: StateFlow<HealthVital?> = _steps
    
    private val _sleep = MutableStateFlow<HealthVital?>(null)
    val sleep: StateFlow<HealthVital?> = _sleep
    
    // Focus session
    private val _activeFocusSession = MutableStateFlow<FocusSession?>(null)
    val activeFocusSession: StateFlow<FocusSession?> = _activeFocusSession
    val activeFocus: StateFlow<FocusSession?> = _activeFocusSession
    
    // Life log entries for today
    private val _todayEntries = MutableStateFlow<List<LifeLogEntry>>(emptyList())
    val todayEntries: StateFlow<List<LifeLogEntry>> = _todayEntries
    val recentLifeLog: StateFlow<List<LifeLogEntry>> = _todayEntries

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadDashboardData()
        observeContext()
    }
    
    private fun loadDashboardData() {
        viewModelScope.launchIO {
            _isLoading.value = true
            val now = Instant.now()
            val todayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
            val todayEnd = todayStart.plusSeconds(24 * 60 * 60)
            
            // Load today's schedule
            calendarRepository.getEvents(todayStart, todayEnd).onSuccess { events ->
                val schedule = DailySchedule(
                    date = todayStart,
                    events = events,
                    focusBlocks = emptyList(),
                    tasks = emptyList()
                )
                _dailySchedule.value = schedule
            }
            
            // Load today's life log entries
            lifeLogRepository.getEntries(todayStart, todayEnd).onSuccess { entries ->
                _todayEntries.value = entries
            }
            
            // Load latest health metrics
            healthRepository.getLatestVital(HealthMetricType.HEART_RATE).onSuccess { vital ->
                _heartRate.value = vital
            }
            healthRepository.getLatestVital(HealthMetricType.STEPS).onSuccess { vital ->
                _steps.value = vital
            }
            healthRepository.getLatestVital(HealthMetricType.SLEEP_DURATION).onSuccess { vital ->
                _sleep.value = vital
            }
            
            // Load active focus session
            focusRepository.getActiveSession().onSuccess { session ->
                _activeFocusSession.value = session
            }
            _isLoading.value = false
        }
    }
    
    private fun observeContext() {
        viewModelScope.launch {
            contextRepository.observeCurrentContext().collect { context ->
                _currentContext.value = context
            }
        }
        
        viewModelScope.launch {
            focusRepository.observeSessions().collect { sessions ->
                val active = sessions.firstOrNull { it.endTime == null }
                _activeFocusSession.value = active
            }
        }
    }
    
    // Action methods
    fun startFocusSession(type: com.lifeos.domain.model.FocusType, taskName: String? = null) {
        viewModelScope.launchIO {
            focusRepository.startSession(type, taskName, null).onSuccess { _ ->
                loadDashboardData()
            }
        }
    }
    
    fun pauseFocusSession() {
        viewModelScope.launchIO {
            focusRepository.pauseSession().onSuccess { _ ->
                loadDashboardData()
            }
        }
    }
    
    fun stopFocusSession() {
        viewModelScope.launchIO {
            focusRepository.stopSession(false, null).onSuccess { _ ->
                loadDashboardData()
            }
        }
    }
    
    fun addLifeLogEntry(entry: LifeLogEntry) {
        viewModelScope.launchIO {
            lifeLogRepository.insertEntry(entry).onSuccess { _ ->
                loadDashboardData()
            }
        }
    }
}
