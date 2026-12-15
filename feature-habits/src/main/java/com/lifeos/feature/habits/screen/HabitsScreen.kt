package com.lifeos.feature.habits.screen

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.domain.model.Habit
import com.lifeos.domain.model.HabitCategory
import com.lifeos.domain.model.HabitFrequency
import com.lifeos.domain.model.HabitReminder
import com.lifeos.domain.model.HabitStack
import com.lifeos.domain.model.HabitSuggestion
import com.lifeos.domain.model.Streak
import com.lifeos.feature.habits.viewmodel.HabitsViewModel
import com.lifeos.feature.habits.viewmodel.HabitsViewModel.UiEvent
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

// @AndroidEntryPoint removed - not valid on @Composable functions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(viewModel: HabitsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val stacks by viewModel.stacks.collectAsStateWithLifecycle()
    val streaks by viewModel.streaks.collectAsStateWithLifecycle()
    val todayEntries by viewModel.todayEntries.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()

    var showCreateHabit by remember { mutableStateOf(false) }
    var showCreateStack by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Habits", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showCreateStack = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Create stack")
                    }
                    IconButton(onClick = { showCreateHabit = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add habit")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StreakSummary(streaks = streaks)

                Text("Today", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))

                val dueHabits = habits.filter { habit ->
                    val entry = todayEntries[habit.id]
                    entry == null || !entry.completed
                }

                if (dueHabits.isEmpty() && habits.isNotEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "All habits completed",
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "All habits completed for today!",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (habits.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Filled.AddCircle,
                                contentDescription = "Add habit",
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "No habits yet. Tap + to add your first habit.",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(dueHabits, key = { habit -> habit.id }) { habit ->
                            HabitCard(
                                habit = habit,
                                isCompleted = todayEntries[habit.id]?.completed == true,
                                onToggle = { completed ->
                                    if (completed) {
                                        viewModel.onEvent(UiEvent.LogEntry(habit.id, LocalDate.now(), 1, "Completed via UI"))
                                    } else {
                                        viewModel.onEvent(UiEvent.DeleteEntry(habit.id, LocalDate.now()))
                                    }
                                },
                                onEdit = { viewModel.onEvent(UiEvent.UpdateHabit(habit)) }
                            )
                        }
                    }
                }

                if (dueHabits.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "All caught up", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(48.dp))
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                            Text("All caught up!", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("No habits due right now", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                if (stacks.isNotEmpty()) {
                    Text("Stacks", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).height(200.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(stacks) { stack ->
                            StackCard(stack = stack)
                        }
                    }
                }

                if (suggestions.isNotEmpty()) {
                    Text("Suggestions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).height(150.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(suggestions) { suggestion ->
                            SuggestionCard(suggestion = suggestion)
                        }
                    }
                }
            }
        }

        if (showCreateHabit) {
            CreateHabitDialog(onDismiss = { showCreateHabit = false }) { title, frequency, targetCount, reminder ->
                val habit = com.lifeos.domain.model.Habit(
                    title = title,
                    category = HabitCategory.CUSTOM,
                    frequency = frequency,
                    targetCount = targetCount,
                    reminder = reminder
                )
                viewModel.onEvent(UiEvent.CreateHabit(habit))
                showCreateHabit = false
            }
        }

        if (showCreateStack) {
            CreateStackDialog(onDismiss = { showCreateStack = false }, habits = habits) { stackName, anchorHabitId, newHabitIds ->
                val stack = com.lifeos.domain.model.HabitStack(
                    name = stackName,
                    anchorHabitId = anchorHabitId,
                    newHabitIds = newHabitIds
                )
                viewModel.onEvent(UiEvent.CreateStack(stack))
                showCreateStack = false
            }
        }
    }
}

@Composable
fun StreakSummary(streaks: List<Streak>) {
    val activeStreaks = streaks.filter { it.current > 0 }
    val longestStreak = streaks.maxByOrNull { it.longest }?.longest ?: 0
    val totalCurrent = activeStreaks.sumOf { it.current }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StreakStat("Active", activeStreaks.size.toString(), Icons.Default.LocalFireDepartment, MaterialTheme.colorScheme.error)
        StreakStat("Total Days", totalCurrent.toString(), Icons.Default.TrendingUp, MaterialTheme.colorScheme.primary)
        StreakStat("Longest", longestStreak.toString(), Icons.Default.LocalFireDepartment, MaterialTheme.colorScheme.tertiary)
    }
}

@Composable
fun StreakStat(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun HabitCard(
    habit: Habit,
    isCompleted: Boolean,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.Checkbox(
                checked = isCompleted,
                onCheckedChange = { onToggle(it) }
            )

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(habit.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                    Text(habit.category.displayName, style = MaterialTheme.typography.bodyMedium)
                }

                val targetCount = habit.targetCount
                if (targetCount != null && targetCount > 1) {
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = 0.5f,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text("0 / $targetCount", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                habit.reminder.time?.let { time ->
                    Text("Reminder: $time", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun StackCard(stack: HabitStack) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stack.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(stack.anchorHabitId, style = MaterialTheme.typography.bodyMedium)
            }

            Text("Anchor: ${stack.anchorHabitId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(stack.newHabitIds) { habitId ->
                    Row {
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(28.dp))
                        Text("• $habitId", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun SuggestionCard(suggestion: HabitSuggestion) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("💡", style = MaterialTheme.typography.displaySmall)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(suggestion.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                Text(suggestion.reasoning, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = { /* Accept suggestion */ }) {
                Text("Add")
            }
        }
    }
}

@Composable
fun CreateHabitDialog(onDismiss: () -> Unit, onConfirm: (String, HabitFrequency, Int?, com.lifeos.domain.model.HabitReminder) -> Unit) {
    var name by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf(HabitFrequency.DAILY) }
    var target by remember { mutableStateOf(1) }
    var reminderEnabled by remember { mutableStateOf(true) }
    var reminderTime by remember { mutableStateOf(LocalTime.of(9, 0)) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Habit") },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp)) {
                androidx.compose.material3.TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Habit Name *") },
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                Text("Frequency: ${frequency.name}", style = MaterialTheme.typography.bodyMedium)
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.TextField(
                    value = target.toString(),
                    onValueChange = { target = it.toIntOrNull() ?: 1 },
                    label = { Text("Target Count") },
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it }
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.Button(onClick = { onConfirm(name, frequency, if (target > 0) target else null, com.lifeos.domain.model.HabitReminder(enabled = reminderEnabled, time = reminderTime)) }) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CreateStackDialog(onDismiss: () -> Unit, habits: List<Habit>, onConfirm: (String, String, List<String>) -> Unit) {
    var name by remember { mutableStateOf("") }
    var selectedHabits by remember { mutableStateOf(mutableSetOf<String>()) }
    var anchorHabit by remember { mutableStateOf<Habit?>(null) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Habit Stack") },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp)) {
                androidx.compose.material3.TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Stack Name *") },
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                Text("Anchor habit:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                habits.forEach { habit ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(habit.title)
                        androidx.compose.material3.Checkbox(
                            checked = anchorHabit?.id == habit.id,
                            onCheckedChange = { if (it) anchorHabit = habit else anchorHabit = null }
                        )
                    }
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                Text("Stacked habits:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                habits.forEach { habit ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(habit.title)
                        androidx.compose.material3.Checkbox(
                            checked = habit.id in selectedHabits,
                            onCheckedChange = {
                                if (it) selectedHabits.add(habit.id) else selectedHabits.remove(habit.id)
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.Button(onClick = { onConfirm(name, anchorHabit?.id ?: "", selectedHabits.toList()); onDismiss() }) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
