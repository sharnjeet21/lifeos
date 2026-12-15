package com.lifeos.feature.calendar.engine

import android.content.Context
import com.lifeos.data.dao.CalendarEventDao
import com.lifeos.data.dao.CalendarAccountDao
import com.lifeos.data.dao.ConflictDao
import com.lifeos.data.dao.SchedulingSuggestionDao
import com.lifeos.data.dao.CalendarViewSettingsDao
import com.lifeos.data.dao.TimeBlockDao
import com.lifeos.domain.model.CalendarEvent
import com.lifeos.domain.model.CalendarAccount
import com.lifeos.domain.model.Conflict
import com.lifeos.domain.model.SchedulingSuggestion
import com.lifeos.domain.model.CalendarViewSettings
import com.lifeos.domain.model.TimeBlock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Instant
import com.lifeos.domain.model.ConflictType
import com.lifeos.domain.model.ConflictSeverity
import com.lifeos.domain.model.Resolution
import com.lifeos.domain.model.ResolutionType
import com.lifeos.domain.model.SuggestionReason
import com.lifeos.domain.model.FreeBusySlot
import java.time.ZonedDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Duration
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlin.math.max
import kotlin.math.min

@Singleton
class CalendarEngine @Inject constructor(
    private val context: Context,
    private val eventDao: CalendarEventDao,
    private val accountDao: CalendarAccountDao,
    private val conflictDao: ConflictDao,
    private val suggestionDao: SchedulingSuggestionDao,
    private val settingsDao: CalendarViewSettingsDao,
    private val timeBlockDao: TimeBlockDao
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // State
    private val _events = MutableStateFlow<List<CalendarEvent>>(emptyList())
    val events = _events.asStateFlow()

    private val _accounts = MutableStateFlow<List<CalendarAccount>>(emptyList())
    val accounts = _accounts.asStateFlow()

    private val _conflicts = MutableStateFlow<List<Conflict>>(emptyList())
    val conflicts = _conflicts.asStateFlow()

    private val _suggestions = MutableStateFlow<List<SchedulingSuggestion>>(emptyList())
    val suggestions = _suggestions.asStateFlow()

    private val _settings = MutableStateFlow<CalendarViewSettings>(CalendarViewSettings())
    val settings = _settings.asStateFlow()

    private val _timeBlocks = MutableStateFlow<List<TimeBlock>>(emptyList())
    val timeBlocks = _timeBlocks.asStateFlow()

    init {
        loadAccounts()
        loadSettings()
        loadTimeBlocks()
    }

    private fun loadAccounts() {
        scope.launch {
            _accounts.value = accountDao.getEnabledAccounts()
        }
    }

    private fun loadSettings() {
        scope.launch {
            settingsDao.getSettings()?.let { _settings.value = it }
        }
    }

    private fun loadTimeBlocks() {
        scope.launch {
            _timeBlocks.value = timeBlockDao.getRecurringBlocks()
        }
    }

    suspend fun loadEventsForAccount(accountId: String): List<CalendarEvent> {
        return eventDao.getEventsForDate(accountId, LocalDate.now())
    }

    suspend fun loadEventsInRange(accountId: String, start: LocalDate, end: LocalDate): List<CalendarEvent> {
        return eventDao.getEventsInRange(accountId, start, end)
    }

    suspend fun createEvent(event: CalendarEvent): CalendarEvent {
        eventDao.insert(event)
        detectConflicts(event)
        return event
    }

    suspend fun updateEvent(event: CalendarEvent): CalendarEvent {
        eventDao.update(event)
        detectConflicts(event)
        return event
    }

    suspend fun deleteEvent(eventId: String) {
        eventDao.deleteById(eventId)
        // Remove related conflicts
    }

    private suspend fun detectConflicts(newEvent: CalendarEvent) {
        val accounts = accountDao.getEnabledAccounts()
        for (account in accounts) {
            val events = eventDao.getEventsInRange(
                account.id,
                newEvent.startDateTime.toLocalDate(),
                newEvent.endDateTime.toLocalDate()
            )

            for (event in events) {
                if (event.id != newEvent.id && eventsOverlap(newEvent, event)) {
                    val overlap = calculateOverlapMinutes(newEvent, event)
                    val severity = when {
                        overlap > 60 -> ConflictSeverity.HIGH
                        overlap > 30 -> ConflictSeverity.MEDIUM
                        else -> ConflictSeverity.LOW
                    }

                    val conflict = Conflict(
                        eventId1 = newEvent.id,
                        eventId2 = event.id,
                        overlapMinutes = overlap,
                        type = ConflictType.OVERLAP,
                        severity = severity,
                        suggestedResolution = suggestResolution(newEvent, event)
                    )
                    conflictDao.insert(conflict)
                }
            }
        }
        _conflicts.value = conflictDao.getConflictsBySeverity(
            listOf(ConflictSeverity.HIGH, ConflictSeverity.MEDIUM, ConflictSeverity.LOW)
        )
    }

    private fun eventsOverlap(e1: CalendarEvent, e2: CalendarEvent): Boolean {
        return e1.startDateTime.isBefore(e2.endDateTime) && e2.startDateTime.isBefore(e1.endDateTime)
    }

    private fun calculateOverlapMinutes(e1: CalendarEvent, e2: CalendarEvent): Int {
        val start = if (e1.startDateTime.isAfter(e2.startDateTime)) e1.startDateTime else e2.startDateTime
        val end = if (e1.endDateTime.isBefore(e2.endDateTime)) e1.endDateTime else e2.endDateTime
        return Duration.between(start, end).toMinutes().toInt()
    }

    private fun suggestResolution(e1: CalendarEvent, e2: CalendarEvent): Resolution {
        // Simple suggestion: move the shorter event
        return if (e1.durationMinutes < e2.durationMinutes) {
            Resolution(ResolutionType.MOVE_FIRST, "Move ${e1.title} to avoid conflict")
        } else {
            Resolution(ResolutionType.MOVE_SECOND, "Move ${e2.title} to avoid conflict")
        }
    }

    suspend fun generateSuggestions(date: LocalDate): List<SchedulingSuggestion> {
        val suggestions = mutableListOf<SchedulingSuggestion>()
        val events = accounts.value.flatMap { eventDao.getEventsForDate(it.id, date) }
            .sortedBy { it.startDateTime }

        val settings = _settings.value
        val workStart = settings.workHoursStart
        val workEnd = settings.workHoursEnd

        // Find gaps in schedule
        var currentTime = ZonedDateTime.of(date, workStart, ZoneId.systemDefault())
        val endOfDay = ZonedDateTime.of(date, workEnd, ZoneId.systemDefault())

        for (event in events) {
            val eventStart = event.startDateTime
            if (currentTime.isBefore(eventStart)) {
                val gapMinutes = Duration.between(currentTime, eventStart).toMinutes()
                if (gapMinutes >= 30) {
                    suggestions.add(SchedulingSuggestion(
                        title = "Focus Time Available",
                        description = "${gapMinutes} minutes free before ${event.title}",
                        proposedStart = currentTime,
                        proposedEnd = eventStart,
                        confidence = 0.8f,
                        reason = SuggestionReason.FOCUS_TIME
                    ))
                }
            }
            currentTime = if (currentTime.isAfter(event.endDateTime)) currentTime else event.endDateTime
        }

        // Check after last event
        if (currentTime.isBefore(endOfDay)) {
            val gapMinutes = Duration.between(currentTime, endOfDay).toMinutes()
            if (gapMinutes >= 30) {
                suggestions.add(SchedulingSuggestion(
                    title = "End of Day Buffer",
                    description = "${gapMinutes} minutes free after last event",
                    proposedStart = currentTime,
                    proposedEnd = endOfDay,
                    confidence = 0.7f,
                    reason = SuggestionReason.BUFFER_TIME
                ))
            }
        }

        _suggestions.value = suggestions
        return suggestions
    }

    suspend fun getFreeBusySlots(accountId: String, date: LocalDate): List<FreeBusySlot> {
        val events = eventDao.getEventsForDate(accountId, date)
            .sortedBy { it.startDateTime }

        val slots = mutableListOf<FreeBusySlot>()
        var current = ZonedDateTime.of(date, _settings.value.workHoursStart, ZoneId.systemDefault())
        val end = ZonedDateTime.of(date, _settings.value.workHoursEnd, ZoneId.systemDefault())

        for (event in events) {
            if (current.isBefore(event.startDateTime)) {
                slots.add(FreeBusySlot(current, event.startDateTime, false))
            }
            slots.add(FreeBusySlot(event.startDateTime, event.endDateTime, true, event.id))
            current = if (current.isAfter(event.endDateTime)) current else event.endDateTime
        }

        if (current.isBefore(end)) {
            slots.add(FreeBusySlot(current, end, false))
        }

        return slots
    }

    suspend fun addAccount(account: CalendarAccount) {
        accountDao.insert(account)
        loadAccounts()
    }

    suspend fun updateAccount(account: CalendarAccount) {
        accountDao.update(account)
        loadAccounts()
    }

    suspend fun deleteAccount(accountId: String) {
        val account = accountDao.getById(accountId)
        account?.let { accountDao.delete(it) }
        loadAccounts()
    }

    suspend fun updateSettings(settings: CalendarViewSettings) {
        settingsDao.update(settings)
        _settings.value = settings
    }

    suspend fun addTimeBlock(block: TimeBlock) {
        timeBlockDao.insert(block)
        _timeBlocks.value = timeBlockDao.getRecurringBlocks()
    }

    companion object {
        @Volatile private var INSTANCE: CalendarEngine? = null

        fun getInstance(context: Context): CalendarEngine {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: CalendarEngine(
                    context = context.applicationContext,
                    eventDao = throw IllegalStateException("Use Hilt injection"),
                    accountDao = throw IllegalStateException("Use Hilt injection"),
                    conflictDao = throw IllegalStateException("Use Hilt injection"),
                    suggestionDao = throw IllegalStateException("Use Hilt injection"),
                    settingsDao = throw IllegalStateException("Use Hilt injection"),
                    timeBlockDao = throw IllegalStateException("Use Hilt injection")
                ).also { INSTANCE = it }
            }
        }
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface CalendarEngineEntryPoint {
    fun calendarEngine(): CalendarEngine
}