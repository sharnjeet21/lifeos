@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.lifeos.feature.meditation.ui

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.lifeos.domain.model.BreathingPattern
import com.lifeos.domain.model.DailyMeditationSummary
import com.lifeos.domain.model.Difficulty
import com.lifeos.domain.model.MeditationSession
import com.lifeos.domain.model.MeditationStreak
import com.lifeos.domain.model.MeditationType
import com.lifeos.feature.meditation.engine.MeditationEngine
import com.lifeos.feature.meditation.ui.MeditationViewModel
import com.lifeos.feature.meditation.ui.MeditationViewModel.MeditationEvent
import com.lifeos.ui.theme.LifeOSTheme

@Composable
fun MeditationScreen(
    viewModel: MeditationViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val events: MeditationViewModel.MeditationEvent? by viewModel.events.collectAsStateWithLifecycle(initialValue = null)
    LaunchedEffect(events) {
        events?.let { event ->
            when (event) {
                is MeditationViewModel.MeditationEvent.Navigate -> onNavigate(event.route)
                is MeditationViewModel.MeditationEvent.ShowToast -> showToast(context, event.message)
                is MeditationViewModel.MeditationEvent.ShowError -> showToast(context, event.message, true)
                is MeditationViewModel.MeditationEvent.SessionCompleted -> onNavigate("meditation/complete/${event.entry.id}")
            }
        }
    }

    LaunchedEffect(Unit) {
        scope.launch { viewModel.initialize() }
        scope.launch { viewModel.onEvent(MeditationViewModel.MeditationUiEvent.LoadSessions) }
        scope.launch { viewModel.onEvent(MeditationViewModel.MeditationUiEvent.LoadPrograms) }
    }

    LifeOSTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top
            ) {
                TopAppBar(
                    title = { Text("Meditate", fontWeight = FontWeight.Medium) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    actions = {
                        IconButton(onClick = { viewModel.onEvent(MeditationViewModel.MeditationUiEvent.OpenStats) }) {
                            Icon(Icons.Default.TrendingUp, contentDescription = "Stats")
                        }
                        IconButton(onClick = { viewModel.onEvent(MeditationViewModel.MeditationUiEvent.OpenSettings) }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    }
                )

                if (uiState.isLoading && uiState.sessions.isEmpty()) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    MeditationContent(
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
fun MeditationContent(
    uiState: MeditationViewModel.MeditationUiState,
    onEvent: (MeditationViewModel.MeditationUiEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Streak Header
        uiState.streak?.let { streak ->
            StreakHeader(streak = streak)
        }

        // Daily Summary
        uiState.dailySummary?.let { summary ->
            DailySummaryCard(summary = summary)
        }

        // Quick Actions
        QuickActionsRow(
            onBreathing = { onEvent(MeditationViewModel.MeditationUiEvent.OpenBreathingExercises) },
            onFavorites = { onEvent(MeditationViewModel.MeditationUiEvent.ToggleFavorites(!uiState.showFavoritesOnly)) }
        )

        // Active Session Player
        if (uiState.isPlaying || uiState.isPaused) {
            uiState.currentSession?.let { session ->
                SessionPlayerCard(
                    session = session,
                    isPlaying = uiState.isPlaying,
                    isPaused = uiState.isPaused,
                    progress = uiState.sessionProgress,
                    onPlayPause = {
                        if (uiState.isPaused) {
                            onEvent(MeditationViewModel.MeditationUiEvent.ResumeSession)
                        } else if (uiState.isPlaying) {
                            onEvent(MeditationViewModel.MeditationUiEvent.PauseSession)
                        } else {
                            onEvent(MeditationViewModel.MeditationUiEvent.StartSession(session))
                        }
                    },
                    onStop = { onEvent(MeditationViewModel.MeditationUiEvent.StopSession) }
                )
            }
        }

        // Breathing Exercise Player
        if (uiState.breathingPhase != MeditationEngine.BreathingPhase.IDLE) {
            BreathingPlayerCard(
                phase = uiState.breathingPhase,
                onStop = { onEvent(MeditationViewModel.MeditationUiEvent.StopBreathing) }
            )
        }

        // Filter Chips
        FilterChips(
            selectedType = uiState.selectedType,
            selectedDifficulty = uiState.selectedDifficulty,
            showFavoritesOnly = uiState.showFavoritesOnly,
            onTypeChange = { onEvent(MeditationViewModel.MeditationUiEvent.FilterByType(it)) },
            onDifficultyChange = { onEvent(MeditationViewModel.MeditationUiEvent.FilterByDifficulty(it)) },
            onFavoritesChange = { onEvent(MeditationViewModel.MeditationUiEvent.ToggleFavorites(it)) }
        )

        // Sessions List
        SessionsList(
            sessions = uiState.sessions,
            onSessionClick = { onEvent(MeditationViewModel.MeditationUiEvent.StartSession(it)) },
            onFavoriteClick = { onEvent(MeditationViewModel.MeditationUiEvent.ToggleFavorite(it)) },
            onDetailClick = { onEvent(MeditationViewModel.MeditationUiEvent.OpenSessionDetail(it)) }
        )
    }
}

@Composable
fun StreakHeader(streak: MeditationStreak) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Streak Circle
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.size(64.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "🔥",
                            fontSize = 24.sp
                        )
                        Text(
                            text = "${streak.currentStreak}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "day streak",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Current Streak", fontSize = 14.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        if (streak.currentStreak > 0) {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Longest: ${streak.longestStreak} days",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        StatItem(label = "Total Sessions", value = "${streak.totalSessions}")
                        StatItem(label = "Total Minutes", value = "${streak.totalMinutes}")
                    }
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
        Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
    }
}

@Composable
fun DailySummaryCard(summary: DailyMeditationSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        androidx.compose.foundation.layout.Box(modifier = Modifier.padding(16.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Today", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Text("${summary.sessionCount} sessions · ${summary.totalMinutes} min", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                if (summary.types.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        summary.types.forEach { type ->
                            AssistChip(
                                onClick = { /* filter by type */ },
                                label = { Text("${type.icon} ${type.displayName}", fontSize = 11.sp) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionsRow(
    onBreathing: () -> Unit,
    onFavorites: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickActionButton(
            icon = Icons.Default.Air,
            label = "Breathing",
            onClick = onBreathing,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            icon = Icons.Default.SelfImprovement,
            label = "Unguided Timer",
            onClick = { /* open timer */ },
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            icon = Icons.Default.FavoriteBorder,
            label = "Favorites",
            onClick = onFavorites,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = modifier.height(72.dp),
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = color.copy(alpha = 0.15f),
            contentColor = color
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp))
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun SessionPlayerCard(
    session: MeditationSession,
    isPlaying: Boolean,
    isPaused: Boolean,
    progress: Float,
    onPlayPause: () -> Unit,
    onStop: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Session Icon
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.size(56.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = session.type.icon, fontSize = 24.sp, modifier = Modifier.fillMaxSize())
                }

                // Session Info
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = session.title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(text = "${session.durationMinutes} min ${session.instructor?.let { "· $it" } ?: ""}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                }

                // Controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    androidx.compose.material3.IconButton(onClick = onStop) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    androidx.compose.material3.Button(
                        onClick = onPlayPause,
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Progress Bar
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(3.dp))
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = progress.coerceIn(0f, 1f))
                        .height(6.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(3.dp))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatTime((progress * session.durationMinutes * 60000).toLong()), fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                Text(formatTime(session.durationMinutes.toLong() * 60000), fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun BreathingPlayerCard(
    phase: MeditationEngine.BreathingPhase,
    onStop: () -> Unit
) {
    val (phaseName, progress, color) = when (phase) {
        is MeditationEngine.BreathingPhase.INHALE ->
            Triple("Inhale", phase.progress, MaterialTheme.colorScheme.primary)
        is MeditationEngine.BreathingPhase.HOLD ->
            Triple("Hold", phase.progress, MaterialTheme.colorScheme.tertiary)
        is MeditationEngine.BreathingPhase.EXHALE ->
            Triple("Exhale", phase.progress, MaterialTheme.colorScheme.error)
        is MeditationEngine.BreathingPhase.HOLD_AFTER_EXHALE ->
            Triple("Hold", phase.progress, MaterialTheme.colorScheme.secondary)
        is MeditationEngine.BreathingPhase.COMPLETE ->
            Triple("Cycle ${phase.cycle}/${phase.totalCycles}", 1f, MaterialTheme.colorScheme.primary)
        MeditationEngine.BreathingPhase.IDLE ->
            Triple("Ready", 0f, MaterialTheme.colorScheme.primary)
        else -> Triple("Ready", 0f, MaterialTheme.colorScheme.primary)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = phaseName, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = color)

            // Animated Breathing Circle
            androidx.compose.foundation.Canvas(modifier = Modifier.size(120.dp)) {
                val radius = (progress * 50f + 10f)
                drawCircle(
                    color = color.copy(alpha = 0.3f),
                    center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f),
                    radius = radius,
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
            }

            if (phase is MeditationEngine.BreathingPhase.COMPLETE) {
                Text(text = "Cycle ${phase.cycle} of ${phase.totalCycles} complete", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            androidx.compose.material3.Button(
                onClick = onStop,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = color.copy(alpha = 0.2f),
                    contentColor = color
                )
            ) {
                Text("Stop Breathing", fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun FilterChips(
    selectedType: MeditationType?,
    selectedDifficulty: Difficulty?,
    showFavoritesOnly: Boolean,
    onTypeChange: (MeditationType?) -> Unit,
    onDifficultyChange: (Difficulty?) -> Unit,
    onFavoritesChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Type Filter
        androidx.compose.material3.FilterChip(
            selected = selectedType != null,
            onClick = { onTypeChange(if (selectedType != null) null else MeditationType.GUIDED) },
            label = { Text(selectedType?.displayName ?: "All Types", fontSize = 12.sp) },
            leadingIcon = { if (selectedType != null) Icon(Icons.Default.Check, contentDescription = "", tint = MaterialTheme.colorScheme.primary) },
            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
            )
        )

        // Difficulty Filter
        androidx.compose.material3.FilterChip(
            selected = selectedDifficulty != null,
            onClick = { onDifficultyChange(if (selectedDifficulty != null) null else Difficulty.BEGINNER) },
            label = { Text(selectedDifficulty?.displayName ?: "All Levels", fontSize = 12.sp) },
            leadingIcon = { if (selectedDifficulty != null) Icon(Icons.Default.Check, contentDescription = "", tint = MaterialTheme.colorScheme.primary) },
            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
            )
        )

        // Favorites Filter
        androidx.compose.material3.FilterChip(
            selected = showFavoritesOnly,
            onClick = { onFavoritesChange(!showFavoritesOnly) },
            label = { Text("Favorites", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = "", tint = if (showFavoritesOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) },
            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        )
    }
}

@Composable
fun SessionsList(
    sessions: List<MeditationSession>,
    onSessionClick: (MeditationSession) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onDetailClick: (MeditationSession) -> Unit
) {
    if (sessions.isEmpty()) {
        EmptySessionsState()
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sessions) { session ->
                SessionCard(
                    session = session,
                    onClick = { onSessionClick(session) },
                    onFavorite = { onFavoriteClick(session.id) },
                    onDetail = { onDetailClick(session) }
                )
            }
        }
    }
}

@Composable
fun EmptySessionsState() {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(Icons.Default.SelfImprovement, contentDescription = "No sessions", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(64.dp))
            Text("No sessions found", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Try adjusting your filters or add sessions", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
        }
    }
}

@Composable
fun SessionCard(
    session: MeditationSession,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    onDetail: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        onClick = onClick
    ) {
        androidx.compose.foundation.layout.Box(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Type Icon
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.size(48.dp)
                        .background(session.type.icon.toColor(), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = session.type.icon, fontSize = 20.sp, modifier = Modifier.fillMaxSize())
                }

                // Session Info
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = session.title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        if (session.isFavorite) {
                            Icon(Icons.Default.Favorite, contentDescription = "Favorite", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Duration
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AccessTime, contentDescription = "Duration", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                            Text(text = "${session.durationMinutes} min", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        // Difficulty
                        DifficultyBadge(difficulty = session.difficulty)

                        // Instructor
                        val instructor = session.instructor
                        if (instructor != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Person, contentDescription = "Instructor", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                                Text(
                                    text = instructor,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Play Button
                androidx.compose.material3.IconButton(onClick = onClick) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}

@Composable
fun DifficultyBadge(difficulty: Difficulty) {
    val color = when (difficulty) {
        Difficulty.BEGINNER -> MaterialTheme.colorScheme.primary
        Difficulty.INTERMEDIATE -> MaterialTheme.colorScheme.secondary
        Difficulty.ADVANCED -> MaterialTheme.colorScheme.error
    }

    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .background(color.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
    ) {
        Text(
            text = difficulty.displayName,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

private fun String.toColor(): Color {
    // Simple hash-based color generation
    val hash = this.hashCode()
    val argb = (0x4D shl 24) or ((hash and 0xFF) shl 16) or (((hash shr 8) and 0xFF) shl 8) or ((hash shr 16) and 0xFF)
    return Color(argb.toLong() and 0xFFFFFFFFL)
}

private fun formatTime(millis: Long): String {
    val minutes = millis / 60000
    val seconds = (millis % 60000) / 1000
    return "%02d:%02d".format(minutes, seconds)
}

private fun showToast(context: android.content.Context, message: String, isError: Boolean = false) {
    android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
}
