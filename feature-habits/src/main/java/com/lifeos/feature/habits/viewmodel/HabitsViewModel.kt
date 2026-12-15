package com.lifeos.feature.habits.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.data.dao.HabitDao
import com.lifeos.common.Result
import com.lifeos.domain.model.Habit
import com.lifeos.domain.model.HabitEntry
import com.lifeos.domain.model.HabitStack
import com.lifeos.domain.model.HabitStatus
import com.lifeos.domain.model.HabitSuggestion
import com.lifeos.domain.model.Streak
import com.lifeos.feature.habits.engine.HabitEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val habitEngine: HabitEngine,
    private val habitDao: HabitDao
) : ViewModel() {

    val habits: StateFlow<List<Habit>> = habitDao.observeByStatus(HabitStatus.ACTIVE)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stacks: StateFlow<List<HabitStack>> = habitDao.observeEnabledStacks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val streaks: StateFlow<List<Streak>> = habitDao.observeByStatus(HabitStatus.ACTIVE)
        .map { list -> list.map { Streak(habitId = it.id, current = it.streak.currentStreak, longest = it.streak.longestStreak) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayEntries: StateFlow<Map<String, HabitEntry>> = habitDao.observeEntriesForDate(LocalDate.now())
        .map { it.associateBy { entry -> entry.habitId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val _suggestions = MutableStateFlow<List<HabitSuggestion>>(emptyList())
    val suggestions: StateFlow<List<HabitSuggestion>> = _suggestions

    val state: StateFlow<Unit> = MutableStateFlow(Unit)

    init {
        viewModelScope.launch {
            val result = habitEngine.generateSuggestions()
            _suggestions.value = if (result is Result.Success) result.value else emptyList()
        }
    }

    sealed interface UiEvent {
        data class LogEntry(val habitId: String, val date: LocalDate, val value: Int, val notes: String) : UiEvent
        data class DeleteEntry(val habitId: String, val date: LocalDate) : UiEvent
        data class UpdateHabit(val habit: Habit) : UiEvent
        data class CreateHabit(val habit: Habit) : UiEvent
        data class CreateStack(val stack: HabitStack) : UiEvent
    }

    fun onEvent(event: UiEvent) {
        viewModelScope.launch {
            when (event) {
                is UiEvent.LogEntry -> habitEngine.completeHabit(event.habitId, event.date, event.value, null, event.notes)
                is UiEvent.DeleteEntry -> habitEngine.uncompleteHabit(event.habitId, event.date)
                is UiEvent.UpdateHabit -> habitEngine.updateHabit(event.habit)
                is UiEvent.CreateHabit -> habitEngine.createHabit(event.habit)
                is UiEvent.CreateStack -> habitEngine.createStack(event.stack)
            }
        }
    }
}
