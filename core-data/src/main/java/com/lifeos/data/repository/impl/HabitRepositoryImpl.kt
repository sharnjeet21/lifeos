package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.HabitDao
import com.lifeos.domain.model.Habit
import com.lifeos.domain.model.HabitEntry
import com.lifeos.domain.model.HabitStreak
import com.lifeos.domain.model.HabitTrend
import com.lifeos.domain.repository.HabitRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : HabitRepository {

    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val habitDao: HabitDao = database.habitDao()

    override suspend fun getActiveHabits(): Result<List<Habit>> = withIO {
        Result.success(habitDao.getByStatus(com.lifeos.domain.model.HabitStatus.ACTIVE))
    }

    override suspend fun getHabitEntries(date: LocalDate): Result<List<HabitEntry>> = withIO {
        Result.success(habitDao.getEntriesForDate(date))
    }

    override suspend fun getHabitEntriesInRange(start: LocalDate, end: LocalDate): Result<List<HabitEntry>> = withIO {
        Result.success(habitDao.getEntriesInRange(start, end))
    }

    override suspend fun getHabitStreak(habitId: String): Result<HabitStreak?> = withIO {
        Result.success(habitDao.getById(habitId)?.streak)
    }

    override suspend fun getTodaysCompletionStatus(): Result<Map<String, Boolean>> = withIO {
        val today = LocalDate.now()
        val entries = habitDao.getEntriesForDate(today)
        val status = entries.associate { it.habitId to it.completed }
        Result.success(status)
    }

    override suspend fun getHabitTrends(habitId: String, days: Int): Result<HabitTrend?> = withIO {
        val end = LocalDate.now()
        val start = end.minusDays(days.toLong())
        val entries = habitDao.getEntriesInRange(start, end)
            .filter { it.habitId == habitId }
        if (entries.isEmpty()) {
            Result.success(null)
        } else {
            val total = entries.size
            val completed = entries.count { it.completed }
            val rate = completed.toFloat() / total
            val trend = when {
                rate > 0.8 -> HabitTrend.IMPROVING
                rate > 0.5 -> HabitTrend.STABLE
                else -> HabitTrend.DECLINING
            }
            Result.success(trend)
        }
    }
}