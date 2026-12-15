package com.lifeos.feature.habits.engine

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.lifeos.common.Result
import com.lifeos.data.dao.HabitDao
import com.lifeos.domain.model.Habit
import com.lifeos.domain.model.HabitEntry
import com.lifeos.domain.model.HabitFrequency
import com.lifeos.domain.model.HabitReminder
import com.lifeos.domain.model.HabitStatus
import com.lifeos.domain.model.HabitStreak
import com.lifeos.domain.model.HabitSuggestion
import com.lifeos.domain.model.HabitCategory
import com.lifeos.domain.model.HabitDifficulty
import com.lifeos.domain.model.HabitTrend
import com.lifeos.domain.model.ImplementationIntention
import java.time.LocalDate
import com.lifeos.ml.embedding.EmbeddingGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Habit Engine: Manages habit tracking, streaks, reminders, stacking, and ML suggestions
 */
class HabitEngine @Inject constructor(
    private val application: Application,
    private val habitDao: HabitDao,
    private val embeddingGenerator: EmbeddingGenerator
) {

    private val TAG = "HabitEngine"
    private val notificationManager = application.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val workManager = WorkManager.getInstance(application)
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized = _isInitialized.asStateFlow()

    private val _todayEntries = MutableStateFlow<List<HabitEntry>>(emptyList())
    val todayEntries = _todayEntries.asStateFlow()

    init {
        createNotificationChannels()
    }

    suspend fun initialize(): Result<Unit> {
        val embedResult = embeddingGenerator.initialize()
        return if (embedResult is Result.Failure) {
            Result.failure(embedResult.exception ?: Exception("EmbeddingGenerator init failed"))
        } else {
            scheduleAllReminders()
            loadTodayEntries()
            _isInitialized.value = true
            Result.success(Unit)
        }
    }

    // ========================================================================
    // Habit CRUD
    // ========================================================================

    suspend fun createHabit(habit: Habit): Result<Habit> = try {
        habitDao.insert(habit)
        if (habit.reminder.enabled && habit.status == HabitStatus.ACTIVE) {
            scheduleReminder(habit)
        }
        Result.success(habit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateHabit(habit: Habit): Result<Unit> = try {
        val updated = habit.copy(updatedAt = Instant.now())
        habitDao.update(updated)
        // Reschedule reminder if changed
        cancelReminder(habit.id)
        if (updated.reminder.enabled && updated.status == HabitStatus.ACTIVE) {
            scheduleReminder(updated)
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteHabit(habitId: String): Result<Unit> = try {
        cancelReminder(habitId)
        habitDao.deleteById(habitId)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun reorderHabits(habitIds: List<String>): Result<Unit> = try {
        habitIds.forEachIndexed { index, id ->
            habitDao.updateSortOrder(id, index)
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // ========================================================================
    // Habit Completion
    // ========================================================================

    suspend fun completeHabit(
        habitId: String,
        date: LocalDate = LocalDate.now(),
        quality: Int = 1,
        durationMinutes: Int? = null,
        notes: String? = null
    ): Result<HabitEntry> = try {
        val habit = habitDao.getById(habitId) ?: return Result.failure(Exception("Habit not found"))

        val entry = HabitEntry(
            habitId = habitId,
            date = date,
            completed = true,
            quality = quality.coerceIn(1, 5),
            durationMinutes = durationMinutes,
            notes = notes
        )

        habitDao.insertEntry(entry)

        // Update streak
        val newStreak = calculateNewStreak(habit, date)
        habitDao.updateStreak(habitId, newStreak, Instant.now())

        // Update today's entries
        loadTodayEntries()

        Result.success(entry)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun uncompleteHabit(habitId: String, date: LocalDate = LocalDate.now()): Result<Unit> = try {
        val entry = habitDao.getEntry(habitId, date)
        if (entry != null) {
            habitDao.deleteEntry(entry)
            val habit = habitDao.getById(habitId)
            if (habit != null) {
                val newStreak = calculateNewStreak(habit, date)
                habitDao.updateStreak(habitId, newStreak, Instant.now())
            }
            loadTodayEntries()
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    private suspend fun calculateNewStreak(habit: Habit, completedDate: LocalDate): HabitStreak {
        val currentStreak = habit.streak
        var newCurrent = currentStreak.currentStreak
        var newLongest = currentStreak.longestStreak
        var newTotal = currentStreak.totalCompletions + 1

        // Check if this continues the streak
        val yesterday = completedDate.minusDays(1)
        val wasCompletedYesterday = habitDao.getEntry(habit.id, yesterday)?.completed == true

        if (wasCompletedYesterday || currentStreak.currentStreak == 0) {
            newCurrent = if (wasCompletedYesterday) currentStreak.currentStreak + 1 else 1
        } else {
            newCurrent = 1
        }

        newLongest = maxOf(newLongest, newCurrent)

        val completionRate = calculateCompletionRate(habit.id, completedDate)

        return HabitStreak(
            currentStreak = newCurrent,
            longestStreak = newLongest,
            lastCompletedDate = completedDate,
            totalCompletions = newTotal,
            completionRate = completionRate,
            lastUpdated = Instant.now()
        )
    }

    private suspend fun calculateCompletionRate(habitId: String, upToDate: LocalDate): Float {
        val habit = habitDao.getById(habitId) ?: return 0f
        val daysSinceCreated = java.time.Duration.between(
            habit.createdAt.atZone(ZoneId.systemDefault()).toLocalDate(),
            upToDate.atStartOfDay()
        ).toDays().toInt() + 1

        if (daysSinceCreated <= 0) return 0f

        val completions = habitDao.getCompletionCount(habitId, habit.createdAt.atZone(ZoneId.systemDefault()).toLocalDate(), upToDate)
        return (completions.toFloat() / daysSinceCreated).coerceIn(0f, 1f)
    }

    // ========================================================================
    // Habit Stacking (BJ Fogg's Tiny Habits)
    // ========================================================================

    suspend fun createStack(stack: com.lifeos.domain.model.HabitStack): Result<Unit> = try {
        habitDao.insertStack(stack)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getStacksForHabit(habitId: String): List<com.lifeos.domain.model.HabitStack> {
        return habitDao.getStacksForAnchor(habitId)
    }

    suspend fun triggerStack(anchorHabitId: String): List<String> {
        val stacks = habitDao.getStacksForAnchor(anchorHabitId)
        return stacks.flatMap { it.newHabitIds }
    }

    // ========================================================================
    // Implementation Intentions
    // ========================================================================

    suspend fun createIntention(intention: ImplementationIntention): Result<Unit> = try {
        habitDao.insertIntention(intention)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getIntentionsForHabit(habitId: String): List<ImplementationIntention> {
        return habitDao.getIntentionsForHabit(habitId)
    }

    // ========================================================================
    // Reminders (WorkManager)
    // ========================================================================

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "habit_reminders",
                "Habit Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for your daily habits"
                enableVibration(true)
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun scheduleReminder(habit: Habit) {
        val reminder = habit.reminder
        if (!reminder.enabled) return

        val triggerTime = calculateNextTrigger(habit)
        val today = LocalDate.now()
        val triggerDateTime = java.time.LocalDateTime.of(today, triggerTime)
        val triggerZoned = triggerDateTime.atZone(ZoneId.systemDefault())
        val delayMillis = triggerZoned.toInstant().toEpochMilli() - System.currentTimeMillis()

        if (delayMillis <= 0) return

        val workRequest = OneTimeWorkRequest.Builder(HabitReminderWorker::class.java)
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(androidx.work.Data.Builder().putString("habit_id", habit.id).build())
            .addTag("habit_reminder_${habit.id}")
            .build()

        workManager.enqueueUniqueWork(
            "habit_reminder_${habit.id}",
            androidx.work.ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    private fun scheduleAllReminders() {
        scope.launch {
            val habits = habitDao.getByStatus(HabitStatus.ACTIVE)
            habits.forEach { habit ->
                if (habit.reminder.enabled) {
                    scheduleReminder(habit)
                }
            }
        }
    }

    private fun cancelReminder(habitId: String) {
        workManager.cancelUniqueWork("habit_reminder_$habitId")
    }

    private fun calculateNextTrigger(habit: Habit): LocalTime {
        return habit.reminder.time
    }

    // ========================================================================
    // Today's Entries
    // ========================================================================

    private fun loadTodayEntries() {
        scope.launch {
            val today = LocalDate.now()
            val entries = habitDao.getEntriesForDate(today)
            _todayEntries.value = entries
        }
    }

    fun observeTodayEntries(): kotlinx.coroutines.flow.StateFlow<List<HabitEntry>> = todayEntries

    // ========================================================================
    // ML-Based Habit Suggestions
    // ========================================================================

    suspend fun generateSuggestions(context: String = ""): Result<List<HabitSuggestion>> = try {
        // In production: use EmbeddingGenerator to find similar habits
        // For now, return curated suggestions based on existing habits

        val existingHabits = habitDao.getByStatus(HabitStatus.ACTIVE)
        val existingCategories = existingHabits.map { it.category }.distinct()

        val suggestions = mutableListOf<HabitSuggestion>()

        // Suggest complementary habits
        if (!existingCategories.contains(HabitCategory.HEALTH)) {
            suggestions.add(HabitSuggestion(
                title = "Morning Water",
                description = "Drink a glass of water upon waking",
                category = HabitCategory.HEALTH,
                suggestedFrequency = HabitFrequency.DAILY,
                suggestedTime = LocalTime.of(7, 0),
                difficulty = HabitDifficulty.TRIVIAL,
                estimatedDurationMinutes = 1,
                confidence = 0.9f,
                reasoning = "Hydration first thing in the morning boosts metabolism and cognition"
            ))
        }

        if (!existingCategories.contains(HabitCategory.MINDFULNESS)) {
            suggestions.add(HabitSuggestion(
                title = "1-Minute Breathing",
                description = "Box breathing: 4-4-4-4",
                category = HabitCategory.MINDFULNESS,
                suggestedFrequency = HabitFrequency.DAILY,
                suggestedTime = LocalTime.of(20, 0),
                difficulty = HabitDifficulty.TRIVIAL,
                estimatedDurationMinutes = 1,
                confidence = 0.85f,
                reasoning = "Daily mindfulness reduces stress and improves focus"
            ))
        }

        if (!existingCategories.contains(HabitCategory.FITNESS)) {
            suggestions.add(HabitSuggestion(
                title = "Daily Stretch",
                description = "5-minute full body stretch",
                category = HabitCategory.FITNESS,
                suggestedFrequency = HabitFrequency.DAILY,
                suggestedTime = LocalTime.of(18, 0),
                difficulty = HabitDifficulty.EASY,
                estimatedDurationMinutes = 5,
                confidence = 0.8f,
                reasoning = "Regular stretching improves mobility and prevents injury"
            ))
        }

        // Add context-aware suggestions
        if (context.contains("stress") || context.contains("anxiety")) {
            suggestions.add(HabitSuggestion(
                title = "Gratitude Journal",
                description = "Write 3 things you're grateful for",
                category = HabitCategory.MINDFULNESS,
                suggestedFrequency = HabitFrequency.DAILY,
                suggestedTime = LocalTime.of(21, 0),
                difficulty = HabitDifficulty.EASY,
                estimatedDurationMinutes = 3,
                confidence = 0.9f,
                reasoning = "Gratitude practice reduces anxiety and improves wellbeing"
            ))
        }

        Result.success(suggestions)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // ========================================================================
    // Analytics
    // ========================================================================

    suspend fun getAnalytics(
        habitId: String,
        periodStart: LocalDate,
        periodEnd: LocalDate
    ): Result<com.lifeos.domain.model.HabitAnalytics> = try {
        val habit = habitDao.getById(habitId) ?: return Result.failure(Exception("Habit not found"))

        val entries = habitDao.getEntriesInRange(periodStart, periodEnd)
        val completions = entries.count { it.completed }
        val totalPossible = java.time.temporal.ChronoUnit.DAYS.between(periodStart, periodEnd.plusDays(1)).toInt()

        val completionsByDay = entries.filter { it.completed }
            .groupBy { it.date.dayOfWeek }
            .mapValues { (_, v) -> v.size }

        val trend = when {
            completions.toFloat() / totalPossible > 0.8 -> com.lifeos.domain.model.HabitTrend.IMPROVING
            completions.toFloat() / totalPossible > 0.5 -> com.lifeos.domain.model.HabitTrend.STABLE
            else -> com.lifeos.domain.model.HabitTrend.DECLINING
        }

        val analytics = com.lifeos.domain.model.HabitAnalytics(
            habitId = habitId,
            completionRate = if (totalPossible > 0) completions.toFloat() / totalPossible else 0f,
            currentStreak = habit.streak.currentStreak,
            longestStreak = habit.streak.longestStreak,
            lastCompletionDate = entries.filter { it.completed }.maxByOrNull { it.date }?.date,
            totalCompletions = completions,
            averageDurationMinutes = if (entries.isNotEmpty()) entries.mapNotNull { it.durationMinutes }.average().toFloat() else 0f,
            qualityAverage = if (entries.isNotEmpty()) entries.map { it.quality }.average().toFloat() else 0f
        )

        Result.success(analytics)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun shutdown() {
        scope.cancel()
    }
}

/**
 * WorkManager Worker for habit reminders
 */
class HabitReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val habitId = inputData.getString("habit_id") ?: return Result.failure()

        // In production: get habit from database and show notification
        // For now, just return success
        return Result.success()
    }
}