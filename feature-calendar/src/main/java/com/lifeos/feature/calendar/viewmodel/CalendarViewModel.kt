package com.lifeos.feature.calendar.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.feature.calendar.engine.CalendarEngine
import com.lifeos.domain.model.CalendarEvent
import com.lifeos.domain.model.CalendarAccount
import com.lifeos.domain.model.CalendarViewType
import com.lifeos.domain.model.Conflict
import com.lifeos.domain.model.SchedulingSuggestion
import com.lifeos.domain.model.CalendarViewSettings
import com.lifeos.domain.model.TimeBlock
import java.time.LocalDate
import java.time.Instant
import java.time.ZonedDateTime
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    application: Application,
    private val engine: CalendarEngine
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate = _selectedDate.asStateFlow()

    private val _viewType = MutableStateFlow<CalendarViewType>(CalendarViewType.WEEK)
    val viewType = _viewType.asStateFlow()

    val events = engine.events
    val accounts = engine.accounts
    val conflicts = engine.conflicts
    val suggestions = engine.suggestions
    val settings = engine.settings
    val timeBlocks = engine.timeBlocks

    sealed interface UiEvent {
        data class SelectDate(val date: LocalDate) : UiEvent
        data class SelectViewType(val type: CalendarViewType) : UiEvent
        data class CreateEvent(val event: CalendarEvent) : UiEvent
        data class UpdateEvent(val event: CalendarEvent) : UiEvent
        data class DeleteEvent(val eventId: String) : UiEvent
        data class AddAccount(val account: CalendarAccount) : UiEvent
        data class UpdateAccount(val account: CalendarAccount) : UiEvent
        data class DeleteAccount(val accountId: String) : UiEvent
        data class UpdateSettings(val settings: CalendarViewSettings) : UiEvent
        data class AddTimeBlock(val block: TimeBlock) : UiEvent
        object GenerateSuggestions : UiEvent
        object Refresh : UiEvent
    }

    fun onEvent(event: UiEvent) {
        when (event) {
            is UiEvent.SelectDate -> {
                _selectedDate.value = event.date
            }
            is UiEvent.SelectViewType -> {
                _viewType.value = event.type
            }
            is UiEvent.CreateEvent -> {
                viewModelScope.launch {
                    engine.createEvent(event.event)
                }
            }
            is UiEvent.UpdateEvent -> {
                viewModelScope.launch {
                    engine.updateEvent(event.event)
                }
            }
            is UiEvent.DeleteEvent -> {
                viewModelScope.launch {
                    engine.deleteEvent(event.eventId)
                }
            }
            is UiEvent.AddAccount -> {
                viewModelScope.launch {
                    engine.addAccount(event.account)
                }
            }
            is UiEvent.UpdateAccount -> {
                viewModelScope.launch {
                    engine.updateAccount(event.account)
                }
            }
            is UiEvent.DeleteAccount -> {
                viewModelScope.launch {
                    engine.deleteAccount(event.accountId)
                }
            }
            is UiEvent.UpdateSettings -> {
                viewModelScope.launch {
                    engine.updateSettings(event.settings)
                }
            }
            is UiEvent.AddTimeBlock -> {
                viewModelScope.launch {
                    engine.addTimeBlock(event.block)
                }
            }
            is UiEvent.GenerateSuggestions -> {
                viewModelScope.launch {
                    engine.generateSuggestions(_selectedDate.value)
                }
            }
            is UiEvent.Refresh -> {
                viewModelScope.launch {
                    // Trigger reload
                }
            }
        }
    }

    fun getEventsForSelectedDate(): List<CalendarEvent> {
        // Would filter events by selected date
        return engine.events.value
    }
}