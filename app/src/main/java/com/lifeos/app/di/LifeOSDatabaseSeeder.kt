package com.lifeos.app.di

import com.lifeos.data.LifeOSDatabase
import com.lifeos.domain.model.ActivityType
import com.lifeos.domain.model.CalendarEvent
import com.lifeos.domain.model.ContextEvent
import com.lifeos.domain.model.ContextType
import com.lifeos.domain.model.FinanceTransaction
import com.lifeos.domain.model.HealthMetricType
import com.lifeos.domain.model.HealthVital
import com.lifeos.domain.model.LifeLogEntry
import com.lifeos.domain.model.LifeLogType
import com.lifeos.domain.model.SleepSession
import com.lifeos.domain.model.TransactionCategory
import com.lifeos.domain.model.TransactionType
import com.lifeos.domain.model.WorkoutSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object LifeOSDatabaseSeeder {

    fun seedIfEmpty(database: LifeOSDatabase) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val now = Instant.now()
                val startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
                val endOfDay = startOfDay.plusSeconds(24 * 60 * 60)

                // 1. Context Event
                if (database.contextEventDao().getRecentEvents(1).isEmpty()) {
                    database.contextEventDao().insert(
                        ContextEvent(
                            id = 1,
                            timestamp = now,
                            contextType = ContextType.AT_HOME,
                            confidence = 0.92f,
                            activityType = ActivityType.STILL,
                            activityConfidence = 0.95f
                        )
                    )
                }

                // 2. Health Vitals
                if (database.healthVitalDao().getLatestVital(HealthMetricType.HEART_RATE.name) == null) {
                    database.healthVitalDao().insert(
                        HealthVital(
                            id = 1,
                            timestamp = now,
                            metricType = HealthMetricType.HEART_RATE,
                            value = 74f,
                            unit = "bpm",
                            source = "sqlite_db",
                            deviceId = "mobile_sensor"
                        )
                    )
                    database.healthVitalDao().insert(
                        HealthVital(
                            id = 2,
                            timestamp = now,
                            metricType = HealthMetricType.STEPS,
                            value = 8520f,
                            unit = "steps",
                            source = "sqlite_db",
                            deviceId = "mobile_sensor"
                        )
                    )
                    database.healthVitalDao().insert(
                        HealthVital(
                            id = 3,
                            timestamp = now,
                            metricType = HealthMetricType.SLEEP_DURATION,
                            value = 465f,
                            unit = "mins",
                            source = "sqlite_db",
                            deviceId = "mobile_sensor"
                        )
                    )
                }

                // 3. Sleep & Workout Sessions
                if (database.sleepSessionDao().getSessionsInRange(startOfDay.minusSeconds(86400).toEpochMilli(), endOfDay.toEpochMilli()).isEmpty()) {
                    database.sleepSessionDao().insert(
                        SleepSession(
                            id = "1",
                            startTime = startOfDay.minusSeconds(8 * 3600),
                            endTime = startOfDay,
                            totalDurationMinutes = 480,
                            deepSleepMinutes = 125,
                            lightSleepMinutes = 295,
                            remSleepMinutes = 60,
                            awakeMinutes = 0,
                            sleepScore = 90
                        )
                    )
                }

                if (database.workoutSessionDao().getSessionsInRange(startOfDay.toEpochMilli(), endOfDay.toEpochMilli()).isEmpty()) {
                    database.workoutSessionDao().insert(
                        WorkoutSession(
                            id = "1",
                            startTime = now.minusSeconds(3600),
                            endTime = now,
                            activityType = ActivityType.RUNNING,
                            durationSeconds = 3600,
                            caloriesBurned = 435f,
                            distanceMeters = 5200f,
                            averageHeartRate = 146,
                            maxHeartRate = 168
                        )
                    )
                }

                // 4. Calendar Events
                if (database.calendarEventDao().getEventsInRange(startOfDay.toEpochMilli(), endOfDay.toEpochMilli()).isEmpty()) {
                    database.calendarEventDao().insert(
                        CalendarEvent(
                            id = "evt-1",
                            title = "LifeOS Architecture & SQLite Sync",
                            description = "Review Room SQLite DAOs, Hilt dependency injection, and live UI flows",
                            startDateTime = now.plusSeconds(1800).atZone(ZoneId.systemDefault()),
                            endDateTime = now.plusSeconds(5400).atZone(ZoneId.systemDefault()),
                            location = "LifeOS Studio",
                            calendarAccountId = "main",
                            color = -16776961,
                            recurrenceRule = null
                        )
                    )
                }

                // 5. Finance Transactions
                if (database.financeTransactionDao().getTransactionsInRange(startOfDay.minusSeconds(30 * 86400).toEpochMilli(), endOfDay.toEpochMilli()).isEmpty()) {
                    database.financeTransactionDao().insert(
                        FinanceTransaction(
                            id = 1,
                            timestamp = now.minusSeconds(86400 * 2),
                            amount = 3200.0,
                            type = TransactionType.INCOME,
                            category = TransactionCategory.INCOME,
                            merchant = "Tech Corp Inc.",
                            description = "Monthly Direct Deposit",
                            accountId = "main_acc",
                            isRecurring = true
                        )
                    )
                    database.financeTransactionDao().insert(
                        FinanceTransaction(
                            id = 2,
                            timestamp = now.minusSeconds(3600 * 5),
                            amount = 84.50,
                            type = TransactionType.EXPENSE,
                            category = TransactionCategory.FOOD_DINING,
                            merchant = "Organic Market",
                            description = "Fresh Produce & Groceries",
                            accountId = "main_acc",
                            isRecurring = false
                        )
                    )
                }

                // 6. LifeLog Entries
                if (database.lifeLogEntryDao().getEntriesInRange(startOfDay.minusSeconds(30 * 86400).toEpochMilli(), endOfDay.toEpochMilli()).isEmpty()) {
                    database.lifeLogEntryDao().insert(
                        LifeLogEntry(
                            id = 1,
                            timestamp = now.minusSeconds(1800),
                            type = LifeLogType.NOTE,
                            title = "SQLite Room Database Initialized",
                            description = "Connected lifeos.db SQLite database with Room DAOs and live data flows.",
                            contextType = ContextType.AT_HOME
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
