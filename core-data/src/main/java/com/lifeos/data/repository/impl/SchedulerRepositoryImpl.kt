package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.FocusBlockDao
import com.lifeos.data.dao.CalendarEventDao
import com.lifeos.domain.model.BlockCategory
import com.lifeos.domain.model.CalendarEvent
import com.lifeos.domain.model.DailySchedule
import com.lifeos.domain.model.FocusBlock
import com.lifeos.domain.model.HourlyEnergy
import com.lifeos.domain.model.ScheduledTask
import com.lifeos.domain.model.TimeBlock
import com.lifeos.domain.repository.SchedulerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SchedulerRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : SchedulerRepository {

    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val focusBlockDao: FocusBlockDao = database.focusBlockDao()
    private val calendarEventDao: CalendarEventDao = database.calendarEventDao()

    override suspend fun getTodaysSchedule(): Result<DailySchedule?> = withIO {
        getScheduleForDate(LocalDate.now()).let { result ->
            when (result) {
                is Result.Success -> Result.success(result.value)
                is Result.Failure -> Result.failure(result.exception)
            }
        }
    }

    override suspend fun getScheduleForDate(date: LocalDate): Result<DailySchedule?> = withIO {
        val dateInstant = date.atStartOfDay(ZoneId.systemDefault()).toInstant()
        val startOfDay = dateInstant.toEpochMilli()
        val endOfDay = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1

        val events = calendarEventDao.getEventsInRange(startOfDay, endOfDay)
        val blocks = focusBlockDao.getBlocksInRange(startOfDay, endOfDay)

        if (events.isEmpty() && blocks.isEmpty()) {
            Result.success(null)
        } else {
            val schedule = DailySchedule(
                date = dateInstant,
                events = events,
                focusBlocks = blocks,
                tasks = blocks.mapNotNull { block ->
                    block.taskId?.let { taskId ->
                        ScheduledTask(
                            id = taskId,
                            title = block.taskName ?: "",
                            startTime = Instant.ofEpochMilli(block.startTime),
                            endTime = Instant.ofEpochMilli(block.endTime),
                            isCompleted = block.isCompleted
                        )
                    }
                },
                energyProfile = emptyList()
            )
            Result.success(schedule)
        }
    }

    override suspend fun getTodaysTimeBlocks(): Result<List<TimeBlock>> = withIO {
        val today = LocalDate.now()
        val startOfDay = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endOfDay = today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1
        val blocks = focusBlockDao.getBlocksInRange(startOfDay, endOfDay)
        // Map FocusBlock to TimeBlock
        val timeBlocks = blocks.map { block ->
            TimeBlock(
                id = block.id,
                title = block.taskName ?: "Focus Session",
                description = "",
                startTime = Instant.ofEpochMilli(block.startTime).atZone(ZoneId.systemDefault()).toLocalTime(),
                endTime = Instant.ofEpochMilli(block.endTime).atZone(ZoneId.systemDefault()).toLocalTime(),
                category = BlockCategory.FOCUS,
                color = 0xFF4285F4.toInt()
            )
        }
        Result.success(timeBlocks)
    }

    override suspend fun getScheduledTasks(date: LocalDate): Result<List<ScheduledTask>> = withIO {
        val startOfDay = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endOfDay = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1
        val blocks = focusBlockDao.getBlocksInRange(startOfDay, endOfDay)
        val tasks = blocks.mapNotNull { block ->
            block.taskId?.let { taskId ->
                ScheduledTask(
                    id = taskId,
                    title = block.taskName ?: "Focus Session",
                    startTime = Instant.ofEpochMilli(block.startTime),
                    endTime = Instant.ofEpochMilli(block.endTime),
                    isCompleted = block.isCompleted
                )
            }
        }
        Result.success(tasks)
    }

    override suspend fun getHourlyEnergyProfile(): Result<List<HourlyEnergy>> = withIO {
        // Return a default hourly energy profile if none stored
        val defaultProfile = (0..23).map { hour ->
            HourlyEnergy(
                hour = hour,
                level = when (hour) {
                    in 6..8 -> com.lifeos.domain.model.EnergyLevel.MEDIUM
                    in 9..11 -> com.lifeos.domain.model.EnergyLevel.HIGH
                    in 12..13 -> com.lifeos.domain.model.EnergyLevel.LOW
                    in 14..16 -> com.lifeos.domain.model.EnergyLevel.HIGH
                    in 17..19 -> com.lifeos.domain.model.EnergyLevel.MEDIUM
                    else -> com.lifeos.domain.model.EnergyLevel.LOW
                },
                confidence = 0.5f
            )
        }
        Result.success(defaultProfile)
    }
}