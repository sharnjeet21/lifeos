package com.lifeos.feature.scheduler

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.domain.model.CalendarEvent
import com.lifeos.domain.model.FocusBlock
import com.lifeos.domain.model.FocusType
import com.lifeos.domain.model.ScheduledTask
import com.lifeos.domain.model.TaskPriority
import com.lifeos.domain.model.DailySchedule
import com.lifeos.domain.model.HourlyEnergy
import com.lifeos.domain.model.EnergyLevel
import com.lifeos.domain.repository.CalendarRepository
import com.lifeos.domain.repository.FocusRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

@HiltViewModel
class SmartScheduler @Inject constructor(
    private val application: Application,
    private val calendarRepository: CalendarRepository,
    private val focusRepository: FocusRepository
) : ViewModel() {
    private val _currentSchedule = MutableStateFlow<DailySchedule?>(null)
    val currentSchedule: StateFlow<DailySchedule?> = _currentSchedule
    
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating
    
    suspend fun initialize(): Result<Unit> = withIO {
        Result.success(Unit)
    }
    
    suspend fun generateSchedule(date: Instant): Result<DailySchedule> = withIO {
        _isGenerating.value = true
        try {
            val startOfDay = date.atZone(ZoneId.systemDefault()).toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant()
            val endOfDay = startOfDay.plusSeconds(24 * 60 * 60)
            
            // Get calendar events
            val eventsResult = calendarRepository.getEvents(startOfDay, endOfDay)
            val events = when (eventsResult) {
                is Result.Success -> eventsResult.value
                is Result.Failure -> emptyList()
            }
            
            // Get focus blocks
            val blocksResult = focusRepository.getBlocksInRange(startOfDay.toEpochMilli(), endOfDay.toEpochMilli())
            val focusBlocks = when (blocksResult) {
                is Result.Success -> blocksResult.value
                is Result.Failure -> emptyList()
            }
            
            // Generate energy profile
            val energyProfile = generateEnergyProfile()
            
            // Create scheduled tasks from focus blocks
            val tasks = focusBlocks.map { block ->
                ScheduledTask(
                    id = block.taskId ?: UUID.randomUUID().toString(),
                    title = block.taskName ?: "Focus Session",
                    description = null,
                    startTime = Instant.ofEpochMilli(block.startTime),
                    endTime = Instant.ofEpochMilli(block.endTime),
                    priority = TaskPriority.MEDIUM,
                    isCompleted = block.isCompleted,
                    focusType = block.type
                )
            }
            
            val schedule = DailySchedule(
                date = startOfDay,
                events = events,
                focusBlocks = focusBlocks,
                tasks = tasks,
                energyProfile = energyProfile
            )
            
            _currentSchedule.value = schedule
            Result.success(schedule)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            _isGenerating.value = false
        }
    }
    
    private fun generateEnergyProfile(): List<HourlyEnergy> {
        return (0..23).map { hour ->
            val level = when (hour) {
                in 6..9 -> EnergyLevel.HIGH
                in 10..11 -> EnergyLevel.VERY_HIGH
                in 12..13 -> EnergyLevel.MEDIUM
                in 14..16 -> EnergyLevel.HIGH
                in 17..19 -> EnergyLevel.MEDIUM
                in 20..22 -> EnergyLevel.LOW
                else -> EnergyLevel.VERY_LOW
            }
            HourlyEnergy(hour = hour, level = level, confidence = 0.7f)
        }
    }
    
    suspend fun autoScheduleTasks(taskTitles: List<String>, preferredHours: Int = 8): Result<DailySchedule> = withIO {
        val today = Instant.now().atZone(ZoneId.systemDefault()).toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant()
        val scheduleResult = generateSchedule(today)
        when (scheduleResult) {
            is Result.Failure -> Result.failure(scheduleResult.exception)
            is Result.Success -> {
                val schedule = scheduleResult.value
                // Simple auto-scheduling: add tasks to available slots
                val updatedSchedule = schedule.copy(
                    tasks = schedule.tasks + taskTitles.mapIndexed { index, title ->
                        ScheduledTask(
                            id = UUID.randomUUID().toString(),
                            title = title,
                            description = null,
                            startTime = today.plusSeconds((9 + index * 2) * 3600L),
                            endTime = today.plusSeconds((10 + index * 2) * 3600L),
                            priority = TaskPriority.MEDIUM,
                            isCompleted = false,
                            focusType = FocusType.POMODORO
                        )
                    }
                )
                
                _currentSchedule.value = updatedSchedule
                Result.success(updatedSchedule)
            }
        }
    }
}
