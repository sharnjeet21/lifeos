package com.lifeos.feature.focus.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Stop
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.ui.components.CommonComponents.LifeOSCard
import com.lifeos.ui.components.CommonComponents.StatusChip
import com.lifeos.feature.focus.timer.FocusTimerEngine
import com.lifeos.feature.focus.viewmodel.FocusViewModel
import com.lifeos.domain.model.FocusType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(viewModel: FocusViewModel = hiltViewModel()) {
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val remainingSeconds by viewModel.remainingSeconds.collectAsStateWithLifecycle()
    val currentSession by viewModel.currentSession.collectAsStateWithLifecycle()
    val currentPhase by viewModel.currentPhase.collectAsStateWithLifecycle()

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeText = String.format("%02d:%02d", minutes, seconds)

    val phaseLabel = when (currentPhase) {
        FocusTimerEngine.TimerPhase.WORK -> "Work"
        FocusTimerEngine.TimerPhase.SHORT_BREAK -> "Short Break"
        FocusTimerEngine.TimerPhase.LONG_BREAK -> "Long Break"
    }

    val stateLabel = when (timerState) {
        is FocusTimerEngine.TimerState.IDLE -> "Ready"
        is FocusTimerEngine.TimerState.RUNNING -> "Running"
        is FocusTimerEngine.TimerState.PAUSED -> "Paused"
        is FocusTimerEngine.TimerState.COMPLETED -> "Completed"
    }

    val currentType = FocusType.POMODORO
    var taskNameValue by remember { mutableStateOf("") }

    val isIdle = timerState is FocusTimerEngine.TimerState.IDLE
    val isRunning = timerState is FocusTimerEngine.TimerState.RUNNING
    val isPaused = timerState is FocusTimerEngine.TimerState.PAUSED
    val isCompleted = timerState is FocusTimerEngine.TimerState.COMPLETED

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Focus", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(timeText, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold)
                Text(phaseLabel, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Medium)
                StatusChip(text = stateLabel)

                LifeOSCard {
                    Text("Current Session", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                    Text(currentSession?.taskName ?: "No active session", style = MaterialTheme.typography.bodyLarge)
                }

                // Circular countdown visual
                Box(
                    modifier = Modifier.size(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { if (remainingSeconds > 0) 1f - (remainingSeconds / 3600f) else 0f },
                        modifier = Modifier.size(200.dp),
                        strokeWidth = 12.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(timeText, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                }

                // Task name input (only show when idle)
                if (isIdle) {
                    OutlinedTextField(
                        value = taskNameValue,
                        onValueChange = { taskNameValue = it },
                        label = { Text("Task name (optional)") },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                    )
                }

                // Action buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    if (isIdle) {
                        Button(
                            onClick = { viewModel.startSession(type = currentType, taskName = taskNameValue.takeIf { it.isNotBlank() }) },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Start")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Start Focus", style = MaterialTheme.typography.labelLarge)
                        }
                    } else if (isRunning) {
                        Button(
                            onClick = { viewModel.pause() },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.Pause, contentDescription = "Pause")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pause", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { viewModel.skipPhase() },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Skip phase")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Skip", style = MaterialTheme.typography.labelLarge)
                        }
                    } else if (isPaused) {
                        Button(
                            onClick = { viewModel.pause() },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Resume")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Resume", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { viewModel.stop(wasInterrupted = true) },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = "Stop")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Stop", style = MaterialTheme.typography.labelLarge)
                        }
                    } else if (isCompleted) {
                        Button(
                            onClick = { viewModel.startSession(type = currentType, taskName = taskNameValue.takeIf { it.isNotBlank() }, durationMinutes = 25) },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = "Restart")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("New Session", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    } // Scaffold content ends

    // Focus type selector + task name at bottom (inside Scaffold)
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 48.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Focus Type: ${currentType.name}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = taskNameValue,
                onValueChange = { taskNameValue = it },
                label = { Text("Task name (optional)") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }
    }
} // FocusScreen ends