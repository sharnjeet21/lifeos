package com.lifeos.feature.habits.ui

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lifeos.ui.theme.LifeOSTheme
import com.lifeos.ui.components.LifeOSCard
import com.lifeos.domain.model.Habit
import com.lifeos.domain.model.HabitCategory
import com.lifeos.domain.model.HabitEntry
import com.lifeos.domain.model.HabitStatus
import java.time.LocalDate
import com.lifeos.feature.habits.R
import androidx.compose.foundation.layout.Spacer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitScreen(
    viewModel: HabitViewModel = viewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = remember { CoroutineScope(Dispatchers.Main) }

    val events: HabitViewModel.HabitEvent? by viewModel.events.collectAsStateWithLifecycle(initialValue = null)
    events?.let { event ->
        when (event) {
            is HabitViewModel.HabitEvent.Navigate -> onNavigate(event.route)
            is HabitViewModel.HabitEvent.ShowToast -> showToast(context, event.message)
            is HabitViewModel.HabitEvent.ShowError -> showToast(context, event.message, true)
            is HabitViewModel.HabitEvent.OpenHabitDetail -> onNavigate("habit/detail/${event.habit.id}")
            is HabitViewModel.HabitEvent.OpenSuggestions -> onNavigate("habit/suggestions")
        }
    }

    var initialized by remember { mutableStateOf(false) }
    if (!initialized) {
        initialized = true
        scope.launch { viewModel.initialize() }
        scope.launch { viewModel.onEvent(HabitViewModel.HabitUiEvent.LoadHabits) }
    }

    LifeOSTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top
            ) {
                TopAppBar(
                    title = { Text("Habits", fontWeight = FontWeight.Medium) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    actions = {
                        IconButton(onClick = { viewModel.onEvent(HabitViewModel.HabitUiEvent.OpenSuggestions) }) {
                            Icon(Icons.Default.Lightbulb, contentDescription = "Suggestions")
                        }
                        IconButton(onClick = { viewModel.onEvent(HabitViewModel.HabitUiEvent.OpenAddHabit) }) {
                            Icon(Icons.Default.Add, contentDescription = "Add Habit")
                        }
                    }
                )

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    HabitListContent(
                        uiState = uiState,
                        onEvent = viewModel::onEvent,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun HabitListContent(
    uiState: HabitViewModel.HabitUiState,
    onEvent: (HabitViewModel.HabitUiEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val allHabits = uiState.activeHabits + uiState.pausedHabits

    if (allHabits.isEmpty()) {
        EmptyHabitsState(onAddHabit = { onEvent(HabitViewModel.HabitUiEvent.OpenAddHabit) })
    } else {
        Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DateSelector(
                selectedDate = uiState.selectedDate,
                onDateChange = { onEvent(HabitViewModel.HabitUiEvent.ChangeDate(it)) }
            )

            if (uiState.activeHabits.isNotEmpty()) {
                HabitSection(
                    title = "Today's Habits",
                    habits = uiState.activeHabits,
                    entries = uiState.todayEntries,
                    onEvent = onEvent,
                    showCompleted = uiState.showCompleted
                )
            }

            if (uiState.pausedHabits.isNotEmpty()) {
                HabitSection(
                    title = "Paused",
                    habits = uiState.pausedHabits,
                    entries = emptyList(),
                    onEvent = onEvent,
                    showCompleted = false
                )
            }
        }
    }
}

@Composable
fun EmptyHabitsState(onAddHabit: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                Icons.Default.RadioButtonUnchecked,
                contentDescription = "No habits",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = "No habits yet",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Create your first habit to start building streaks",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onAddHabit,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Habit")
            }
        }
    }
}

@Composable
fun DateSelector(
    selectedDate: LocalDate,
    onDateChange: (LocalDate) -> Unit
) {
    val weekDays = (-3..3).map { selectedDate.plusDays(it.toLong()) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        weekDays.forEach { day ->
            val isSelected = day == selectedDate
            val isToday = day == LocalDate.now()

            Button(
                onClick = { onDateChange(day) },
                modifier = Modifier.fillMaxWidth().height(72.dp),
                shape = RoundedCornerShape(16.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = day.dayOfWeek.name.substring(0, 3).uppercase(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = day.dayOfMonth.toString(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (isToday && !isSelected) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(3.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HabitSection(
    title: String,
    habits: List<Habit>,
    entries: List<HabitEntry>,
    onEvent: (HabitViewModel.HabitUiEvent) -> Unit,
    showCompleted: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            if (title == "Today's Habits") {
                Text(
                    text = "${entries.count { it.completed }} / ${habits.size}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(habits) { habit ->
                val entry = entries.find { it.habitId == habit.id }
                val isCompleted = entry?.completed == true

                if (showCompleted || !isCompleted) {
                    HabitCard(
                        habit = habit,
                        isCompleted = isCompleted,
                        entry = entry,
                        onToggle = { completed ->
                            onEvent(HabitViewModel.HabitUiEvent.ToggleHabit(habit.id, completed))
                        },
                        onClick = { onEvent(HabitViewModel.HabitUiEvent.OpenHabitDetail(habit)) }
                    )
                }
            }
        }
    }
}

@Composable
fun HabitCard(
    habit: Habit,
    isCompleted: Boolean,
    entry: HabitEntry?,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val categoryColor = Color(habit.color)
    val streak = habit.streak.currentStreak

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceContainer
        ),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(
                    color = categoryColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isCompleted,
                        onCheckedChange = onToggle,
                        colors = androidx.compose.material3.CheckboxDefaults.colors(
                            checkedColor = categoryColor,
                            uncheckedColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = habit.category.icon,
                                fontSize = 20.sp
                            )
                            Text(
                                text = habit.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                            )

                            if (streak > 0) {
                                Box(
                                    modifier = Modifier
                                        .padding(start = 4.dp)
                                        .background(categoryColor, RoundedCornerShape(8.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Streak", tint = Color.White, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "🔥 $streak",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        if (habit.description.isNotBlank()) {
                            Text(
                                text = habit.description,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = habit.frequency.name.capitalize(),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                            if (habit.reminder.enabled) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.AccessTime, contentDescription = "Reminder", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(12.dp))
                                    Text(
                                        text = habit.reminder.time.toString().substring(0, 5),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        (1..5).forEach { level ->
                            val filled = level <= habit.difficulty.weight
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(
                                        if (filled) categoryColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                        RoundedCornerShape(2.dp)
                                    )
                            )
                        }
                    }

                    Text(
                        text = "${habit.estimatedDurationMinutes} min",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
fun HabitDetailScreen(
    habit: Habit,
    viewModel: HabitViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
}

private fun showToast(context: android.content.Context, message: String, isError: Boolean = false) {
    android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
}
