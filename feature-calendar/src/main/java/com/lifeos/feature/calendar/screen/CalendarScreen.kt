package com.lifeos.feature.calendar.screen

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarViewWeek
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.domain.model.CalendarEvent
import com.lifeos.domain.model.CalendarViewType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import com.lifeos.feature.calendar.viewmodel.CalendarViewModel
import com.lifeos.feature.calendar.viewmodel.CalendarViewModel.UiEvent
import kotlinx.coroutines.launch
import java.time.DayOfWeek

// @AndroidEntryPoint removed - not valid on @Composable functions
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(viewModel: CalendarViewModel = hiltViewModel()) {
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val viewType by viewModel.viewType.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val conflicts by viewModel.conflicts.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    var showViewTypeMenu by remember { mutableStateOf(false) }
    var showAccountMenu by remember { mutableStateOf(false) }
    var showCreateEvent by remember { mutableStateOf(false) }
    var draftTitle by remember { mutableStateOf("") }
    var draftDesc by remember { mutableStateOf("") }
    var draftTime by remember { mutableStateOf("14:00") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = formatDate(selectedDate),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { /* Open drawer */ }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                actions = {
                    IconButton(onClick = { showViewTypeMenu = true }) {
                        Icon(
                            imageVector = when (viewType) {
                                CalendarViewType.DAY -> Icons.Default.CalendarMonth
                                CalendarViewType.WEEK -> Icons.Default.CalendarViewWeek
                                CalendarViewType.MONTH -> Icons.Default.CalendarMonth
                                else -> Icons.Default.CalendarMonth
                            },
                            contentDescription = "View type"
                        )
                    }
                    IconButton(onClick = { showAccountMenu = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Accounts")
                    }
                    IconButton(onClick = {
                        viewModel.onEvent(UiEvent.SelectDate(LocalDate.now()))
                        viewModel.onEvent(UiEvent.GenerateSuggestions)
                    }) {
                        Icon(Icons.Default.Today, contentDescription = "Today")
                    }
                    IconButton(onClick = { showCreateEvent = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add event")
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
                // View type selector
                Box(modifier = Modifier.weight(1f)) {
                    when (viewType) {
                        CalendarViewType.DAY -> DayView(date = selectedDate, events = events, settings = settings)
                        CalendarViewType.WEEK -> WeekView(date = selectedDate, events = events, settings = settings)
                        CalendarViewType.MONTH -> MonthView(date = selectedDate, events = events)
                        CalendarViewType.AGENDA -> AgendaView(date = selectedDate, events = events)
                        CalendarViewType.THREE_DAY -> ThreeDayView(date = selectedDate, events = events, settings = settings)
                        CalendarViewType.YEAR -> YearView(date = selectedDate, events = events)
                    }
                }

                // Conflicts warning
                if (conflicts.isNotEmpty()) {
                    ConflictsCard(conflicts = conflicts)
                }

                // Suggestions
                if (suggestions.isNotEmpty()) {
                    SuggestionsCard(suggestions = suggestions)
                }
            }
        }

        // View type dropdown
        DropdownMenu(
            expanded = showViewTypeMenu,
            onDismissRequest = { showViewTypeMenu = false }
        ) {
            CalendarViewType.values().forEach { type ->
                DropdownMenuItem(
                    text = { Text(type.displayName) },
                    onClick = {
                        viewModel.onEvent(UiEvent.SelectViewType(type))
                        showViewTypeMenu = false
                    }
                )
            }
        }

        // Account dropdown
        DropdownMenu(
            expanded = showAccountMenu,
            onDismissRequest = { showAccountMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text("Manage Accounts") },
                onClick = { /* Navigate to accounts */ showAccountMenu = false }
            )
            accounts.forEach { account ->
                DropdownMenuItem(
                    text = {
                        Row {
                            Text(account.name)
                            if (account.isSyncEnabled) {
                                Text(" (Synced)", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    },
                    onClick = { showAccountMenu = false }
                )
            }
        }

        if (showCreateEvent) {
            CreateEventDialog(
                initialDate = selectedDate,
                accounts = accounts,
                onDismiss = { showCreateEvent = false },
                onSave = { title, description, start, end, accountId ->
                    viewModel.onEvent(
                        UiEvent.CreateEvent(
                            CalendarEvent(
                                title = title,
                                description = description,
                                startDateTime = start,
                                endDateTime = end,
                                location = null,
                                calendarAccountId = accountId,
                                color = 0xFF4285F4.toInt(),
                                recurrenceRule = null
                            )
                        )
                    )
                    showCreateEvent = false
                }
            )
        }
    }
}

@Composable
fun DayView(
    date: LocalDate,
    events: List<com.lifeos.domain.model.CalendarEvent>,
    settings: com.lifeos.domain.model.CalendarViewSettings
) {
    val dayEvents = events.filter {
        it.startDateTime.toLocalDate() == date
    }.sortedBy { it.startDateTime }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Day View", fontWeight = FontWeight.Bold, fontSize = 20.sp)

        LazyColumn {
            items(dayEvents) { event ->
                EventCard(event = event)
            }
        }

        if (dayEvents.isEmpty()) {
            Text("No events for this day", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun WeekView(
    date: LocalDate,
    events: List<com.lifeos.domain.model.CalendarEvent>,
    settings: com.lifeos.domain.model.CalendarViewSettings
) {
    val startOfWeek = date.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.of(settings.weekStartsOn)))
    val weekDates = (0L..6L).map { startOfWeek.plusDays(it) }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        // Week header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            weekDates.forEach { d ->
                Column(
                    modifier = Modifier.weight(1f).padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(d.dayOfWeek.name.substring(0, 3), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(d.dayOfMonth.toString(), fontWeight = if (d == date) FontWeight.Bold else FontWeight.Normal, fontSize = 18.sp)
                }
            }
        }

        // Events for each day
        weekDates.forEach { d ->
            val dayEvents = events.filter { it.startDateTime.toLocalDate() == d }.sortedBy { it.startDateTime }
            if (dayEvents.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        dayEvents.forEach { event ->
                            EventCard(event = event, compact = true)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MonthView(
    date: LocalDate,
    events: List<com.lifeos.domain.model.CalendarEvent>
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Month header with navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                date.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Day headers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { day ->
                Text(
                    day,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Month grid - using LazyColumn for scrolling
        val monthGrid = buildMonthGrid(date)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            items(monthGrid) { week ->
                MonthWeekRow(
                    week = week,
                    selectedDate = date,
                    events = events
                )
            }
        }
    }
}

private fun buildMonthGrid(date: LocalDate): List<List<LocalDate?>> {
    val firstDayOfMonth = date.withDayOfMonth(1)
    val lastDayOfMonth = date.withDayOfMonth(date.lengthOfMonth())
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek // Monday = 1, Sunday = 7
    val lastDayOfWeek = lastDayOfMonth.dayOfWeek

    // Adjust to start from Sunday (1)
    val startOffset = (firstDayOfWeek.value % 7) // Sunday=0, Monday=1, etc.
    val endOffset = (7 - (lastDayOfWeek.value % 7)) % 7

    val totalDays = startOffset + date.lengthOfMonth() + endOffset
    val numWeeks = totalDays / 7

    val grid = mutableListOf<List<LocalDate?>>()
    var currentDate = firstDayOfMonth.minusDays(startOffset.toLong())

    repeat(numWeeks) {
        val week = mutableListOf<LocalDate?>()
        repeat(7) {
            if (currentDate.month == date.month) {
                week.add(currentDate)
            } else {
                week.add(null)
            }
            currentDate = currentDate.plusDays(1)
        }
        grid.add(week)
    }

    return grid
}

@Composable
fun MonthWeekRow(
    week: List<LocalDate?>,
    selectedDate: LocalDate,
    events: List<com.lifeos.domain.model.CalendarEvent>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        week.forEach { day ->
            val dayEvents = day?.let { d ->
                events.filter { it.startDateTime.toLocalDate() == d }
            } ?: emptyList()

            val isToday = day?.let { it == LocalDate.now() } ?: false
            val isSelected = day?.let { it == selectedDate } ?: false
            val isCurrentMonth = day?.month == selectedDate.month

            Box(
                modifier = Modifier
                    .width(0.dp)
                    .weight(1f)
                    .height(80.dp)
                    .padding(2.dp)
                    .background(
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            isToday -> MaterialTheme.colorScheme.secondaryContainer
                            else -> Color.Transparent
                        },
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clip(RoundedCornerShape(8.dp))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    verticalArrangement = Arrangement.Top
                ) {
                    // Day number
                    day?.let { d ->
                        Text(
                            text = d.dayOfMonth.toString(),
                            fontSize = 14.sp,
                            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isCurrentMonth) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Events
                    Column(
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        dayEvents.take(3).forEach { event ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(16.dp)
                                    .background(Color(event.color), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 2.dp)
                            ) {
                                Text(
                                    text = event.title,
                                    fontSize = 9.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        if (dayEvents.size > 3) {
                            Text(
                                "+${dayEvents.size - 3} more",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgendaView(
    date: LocalDate,
    events: List<com.lifeos.domain.model.CalendarEvent>
) {
    val upcomingEvents = events.filter {
        it.startDateTime.isAfter(ZonedDateTime.now(ZoneId.systemDefault()))
    }.sortedBy { it.startDateTime }.take(20)

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Agenda", fontWeight = FontWeight.Bold, fontSize = 20.sp)

        if (upcomingEvents.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.EventAvailable,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "No upcoming events",
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn {
                items(upcomingEvents, key = { event -> event.id }) { event ->
                    EventCard(event = event)
                }
            }
        }
    }
}

@Composable
fun ThreeDayView(
    date: LocalDate,
    events: List<com.lifeos.domain.model.CalendarEvent>,
    settings: com.lifeos.domain.model.CalendarViewSettings
) {
    val threeDays = (0L..2L).map { date.plusDays(it) }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("3-Day View", fontWeight = FontWeight.Bold, fontSize = 20.sp)

        if (events.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.CalendarViewWeek,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "No events in next 3 days",
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                threeDays.forEach { day ->
                    val dayEvents = events.filter { it.startDateTime.toLocalDate() == day }.sortedBy { it.startDateTime }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(day.dayOfWeek.name + " " + day.dayOfMonth, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                        if (dayEvents.isEmpty()) {
                            Text("No events", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                        } else {
                            dayEvents.forEach { event ->
                                EventCard(event = event, compact = true)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun YearView(
    date: LocalDate,
    events: List<com.lifeos.domain.model.CalendarEvent>
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Year header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                date.year.toString(),
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Year grid - 3x4 months
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            items(4) { row ->
                YearMonthRow(
                    year = date.year,
                    startMonth = row * 3 + 1,
                    selectedDate = date,
                    events = events
                )
            }
        }
    }
}

@Composable
fun YearMonthRow(
    year: Int,
    startMonth: Int,
    selectedDate: LocalDate,
    events: List<com.lifeos.domain.model.CalendarEvent>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        (0..2).forEach { i ->
            val month = startMonth + i
            if (month <= 12) {
                YearMonthCell(
                    year = year,
                    month = month,
                    selectedDate = selectedDate,
                    events = events
                )
            }
        }
    }
}

@Composable
fun RowScope.YearMonthCell(
    year: Int,
    month: Int,
    selectedDate: LocalDate,
    events: List<com.lifeos.domain.model.CalendarEvent>
) {
    val firstDayOfMonth = LocalDate.of(year, month, 1)
    val lastDayOfMonth = firstDayOfMonth.plusMonths(1).minusDays(1)
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek
    val startOffset = (firstDayOfWeek.value % 7)

    val monthEvents = events.filter {
        it.startDateTime.toLocalDate().year == year && it.startDateTime.toLocalDate().monthValue == month
    }

    val isSelectedMonth = selectedDate.year == year && selectedDate.monthValue == month

    Box(
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f)
            .padding(4.dp)
            .background(
                color = if (isSelectedMonth) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(12.dp)
            )
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isSelectedMonth) 2.dp else 1.dp,
                color = if (isSelectedMonth) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Month name
            Text(
                text = firstDayOfMonth.format(java.time.format.DateTimeFormatter.ofPattern("MMM")),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Mini calendar grid
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Day headers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("S", "M", "T", "W", "T", "F", "S").forEach { day ->
                        Text(
                            day,
                            fontSize = 8.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                    }
                }

                // Days
                val totalDays = startOffset + lastDayOfMonth.dayOfMonth
                val numWeeks = (totalDays + 6) / 7
                var currentDay = 1 - startOffset

                repeat(numWeeks) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        repeat(7) {
                            val day = currentDay
                            val isCurrentMonth = day >= 1 && day <= lastDayOfMonth.dayOfMonth
                            val isToday = isCurrentMonth && LocalDate.of(year, month, day) == LocalDate.now()
                            val isSelected = isCurrentMonth && LocalDate.of(year, month, day) == selectedDate
                            val hasEvent = isCurrentMonth && monthEvents.any { it.startDateTime.toLocalDate().dayOfMonth == day }

                            Box(
                                modifier = Modifier
                                    .width(0.dp)
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .background(
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            isToday -> MaterialTheme.colorScheme.secondary
                                            hasEvent -> MaterialTheme.colorScheme.primaryContainer
                                            else -> Color.Transparent
                                        },
                                        shape = RoundedCornerShape(4.dp)
                                    )
                            ) {
                                if (isCurrentMonth) {
                                    Text(
                                        text = day.toString(),
                                        fontSize = 9.sp,
                                        fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected || isToday) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .wrapContentSize(Alignment.Center)
                                    )
                                }
                            }
                            currentDay++
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventCard(
    event: com.lifeos.domain.model.CalendarEvent,
    compact: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(event.color).copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Color indicator
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(40.dp)
                    .background(Color(event.color), RoundedCornerShape(2.dp))
            )

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(event.title, fontWeight = FontWeight.Medium)
                if (!event.description.isBlank()) {
                    Text(event.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                Text(
                    "${event.startDateTime.toLocalTime()} - ${event.endDateTime.toLocalTime()}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ConflictsCard(conflicts: List<com.lifeos.domain.model.Conflict>) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row {
                Text("⚠️ Scheduling Conflicts", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
            }
            conflicts.forEach { conflict ->
                Text(
                    "Conflict: ${conflict.overlapMinutes} min overlap (${conflict.severity.name})",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
fun SuggestionsCard(suggestions: List<com.lifeos.domain.model.SchedulingSuggestion>) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("💡 Smart Suggestions", fontWeight = FontWeight.Bold)
            suggestions.forEach { suggestion ->
                Text(
                    "${suggestion.title}: ${suggestion.description}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEventDialog(
    initialDate: LocalDate,
    accounts: List<com.lifeos.domain.model.CalendarAccount>,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, start: ZonedDateTime, end: ZonedDateTime, accountId: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("14:00") }
    var endTime by remember { mutableStateOf("15:00") }
    val accountId = remember { accounts.firstOrNull()?.id ?: "" }

    fun parseTime(text: String, fallback: LocalTime): LocalTime {
        val parts = text.split(":")
        val hour = parts.getOrNull(0)?.trim()?.toIntOrNull() ?: fallback.hour
        val minute = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: fallback.minute
        return LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
    }

    val start = remember(startTime) {
        LocalDateTime.of(initialDate, parseTime(startTime, LocalTime.of(14, 0))).atZone(ZoneId.systemDefault())
    }
    val end = remember(endTime, startTime) {
        LocalDateTime.of(initialDate, parseTime(endTime, LocalTime.of(15, 0))).atZone(ZoneId.systemDefault())
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "New Event",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                TextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = initialDate.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    TextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("End") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(
                        onClick = { onSave(title, description, start, end, accountId) },
                        enabled = title.isNotBlank()
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Save", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save")
                    }
                }
            }
        }
    }
}

private fun formatDate(date: LocalDate): String {
    return date.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"))
}