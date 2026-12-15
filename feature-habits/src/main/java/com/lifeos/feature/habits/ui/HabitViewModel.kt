package com.lifeos.feature.habits.ui

import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.common.Result
import com.lifeos.domain.model.Habit
import com.lifeos.domain.model.HabitEntry
import com.lifeos.domain.model.HabitSuggestion
import com.lifeos.domain.model.HabitStatus
import java.time.LocalDate
import com.lifeos.feature.habits.engine.HabitEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HabitViewModel @Inject constructor(
    private val habitEngine: HabitEngine
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState = _uiState.asStateFlow()

    // Event channel
    private val _events = Channel<HabitEvent>(Channel.UNLIMITED)
    val events = _events.receiveAsFlow()

    init {
        observeEngine()
    }

    private fun observeEngine() {
        viewModelScope.launch {
            habitEngine.isInitialized.collect { initialized ->
                _uiState.update { it.copy(isInitialized = initialized) }
                if (initialized) {
                    loadHabits()
                }
            }
        }

        viewModelScope.launch {
            habitEngine.todayEntries.collect { entries ->
                _uiState.update { it.copy(todayEntries = entries) }
            }
        }
    }

    // Events
    sealed interface HabitEvent {
        data class Navigate(val route: String) : HabitEvent
        data class ShowToast(val message: String) : HabitEvent
        data class ShowError(val message: String) : HabitEvent
        data class OpenHabitDetail(val habit: Habit) : HabitEvent
        object OpenSuggestions : HabitEvent
    }

    // UI State
    data class HabitUiState(
        val isInitialized: Boolean = false,
        val isLoading: Boolean = false,
        val activeHabits: List<Habit> = emptyList(),
        val pausedHabits: List<Habit> = emptyList(),
        val todayEntries: List<HabitEntry> = emptyList(),
        val suggestions: List<HabitSuggestion> = emptyList(),
        val selectedDate: LocalDate = LocalDate.now(),
        val showCompleted: Boolean = true
    )

    // UI Events
    sealed interface HabitUiEvent {
        data class ToggleHabit(val habitId: String, val completed: Boolean) : HabitUiEvent
        data class AddHabit(val habit: Habit) : HabitUiEvent
        data class UpdateHabit(val habit: Habit) : HabitUiEvent
        data class DeleteHabit(val habitId: String) : HabitUiEvent
        data class ReorderHabits(val habitIds: List<String>) : HabitUiEvent
        object LoadHabits : HabitUiEvent
        object LoadSuggestions : HabitUiEvent
        object RefreshToday : HabitUiEvent
        data class ChangeDate(val date: LocalDate) : HabitUiEvent
        data class ToggleShowCompleted(val show: Boolean) : HabitUiEvent
        data class OpenHabitDetail(val habit: Habit) : HabitUiEvent
        object OpenAddHabit : HabitUiEvent
        object OpenSuggestions : HabitUiEvent
    }

    fun onEvent(event: HabitUiEvent) {
        when (event) {
            is HabitUiEvent.ToggleHabit -> toggleHabit(event.habitId, event.completed)
            is HabitUiEvent.AddHabit -> addHabit(event.habit)
            is HabitUiEvent.UpdateHabit -> updateHabit(event.habit)
            is HabitUiEvent.DeleteHabit -> deleteHabit(event.habitId)
            is HabitUiEvent.ReorderHabits -> reorderHabits(event.habitIds)
            is HabitUiEvent.LoadHabits -> loadHabits()
            is HabitUiEvent.LoadSuggestions -> loadSuggestions()
            is HabitUiEvent.RefreshToday -> refreshToday()
            is HabitUiEvent.ChangeDate -> _uiState.update { it.copy(selectedDate = event.date) }
            is HabitUiEvent.ToggleShowCompleted -> _uiState.update { it.copy(showCompleted = event.show) }
            is HabitUiEvent.OpenHabitDetail -> _events.trySend(HabitEvent.OpenHabitDetail(event.habit))
            is HabitUiEvent.OpenAddHabit -> _events.trySend(HabitEvent.Navigate("habit/add"))
            is HabitUiEvent.OpenSuggestions -> _events.trySend(HabitEvent.OpenSuggestions)
        }
    }

    private fun loadHabits() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch(Dispatchers.IO) {
            // In production: observe DAO flows
            // For now, placeholder
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun refreshToday() {
        viewModelScope.launch(Dispatchers.IO) {
            // Trigger reload of today's entries
        }
    }

    private fun toggleHabit(habitId: String, completed: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = if (completed) {
                habitEngine.completeHabit(habitId)
            } else {
                habitEngine.uncompleteHabit(habitId)
            }
            if (result.isFailure) {
                _events.trySend(HabitEvent.ShowError("Failed to update habit: ${result.exceptionOrNull()?.message}"))
            }
        }
    }

    private fun addHabit(habit: Habit) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch(Dispatchers.IO) {
            val result = habitEngine.createHabit(habit)
            _uiState.update { it.copy(isLoading = false) }
            if (result.isSuccess) {
                _events.trySend(HabitEvent.ShowToast("Habit created"))
            } else {
                _events.trySend(HabitEvent.ShowError("Failed to create habit: ${result.exceptionOrNull()?.message}"))
            }
        }
    }

    private fun updateHabit(habit: Habit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = habitEngine.updateHabit(habit)
            if (result.isFailure) {
                _events.trySend(HabitEvent.ShowError("Failed to update habit: ${result.exceptionOrNull()?.message}"))
            }
        }
    }

    private fun deleteHabit(habitId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = habitEngine.deleteHabit(habitId)
            if (result.isFailure) {
                _events.trySend(HabitEvent.ShowError("Failed to delete habit: ${result.exceptionOrNull()?.message}"))
            } else {
                _events.trySend(HabitEvent.ShowToast("Habit deleted"))
            }
        }
    }

    private fun reorderHabits(habitIds: List<String>) {
        viewModelScope.launch(Dispatchers.IO) {
            habitEngine.reorderHabits(habitIds)
        }
    }

    private fun loadSuggestions() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch(Dispatchers.IO) {
            val result = habitEngine.generateSuggestions()
            _uiState.update { it.copy(isLoading = false) }
            if (result.isSuccess) {
                _uiState.update { it.copy(suggestions = result.getOrNull() ?: emptyList()) }
            }
        }
    }

    fun initialize() {
        viewModelScope.launch {
            habitEngine.initialize()
        }
    }

    override fun onCleared() {
        habitEngine.shutdown()
        super.onCleared()
    }
}