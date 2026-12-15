package com.lifeos.app.ui.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.ui.components.CommonComponents.LifeOSCard
import com.lifeos.ui.components.LifeOSCircularProgress
import com.lifeos.ui.components.LifeOSLinearProgress
import com.lifeos.ui.components.EmptyState
import com.lifeos.app.ui.components.DashboardComponents.QuickActionButton
import com.lifeos.feature.focus.timer.FocusTimerEngine
import com.lifeos.ui.theme.LifeOSTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(focusTimerEngine: FocusTimerEngine = viewModel()) {
    val timerState by focusTimerEngine.timerState.collectAsStateWithLifecycle()
    val remainingSeconds by focusTimerEngine.remainingSeconds.collectAsStateWithLifecycle()
    val currentSession by focusTimerEngine.currentSession.collectAsStateWithLifecycle()
    val currentPhase by focusTimerEngine.currentPhase.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeString = "%02d:%02d".format(minutes, seconds)
    
    val totalMinutes = currentSession?.plannedDurationMinutes ?: 25
    val elapsed = totalMinutes * 60 - remainingSeconds
    val progress = (elapsed.toFloat() / (totalMinutes * 60)).coerceIn(0f, 1f)
    
    LifeOSTheme {
        MaterialTheme {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TopAppBar(
                        title = { Text("Focus", fontWeight = FontWeight.Bold) },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                    
                    // Timer
                    LifeOSCard {
                        Column(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Phase indicator
                            Text(currentPhase.name.replace("_", " "), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            
                            // Timer Display
                            LifeOSCircularProgress(
                                progress = progress,
                                modifier = Modifier.size(160.dp),
                                strokeWidth = 12.dp,
                                content = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = timeString,
                                            style = MaterialTheme.typography.displayMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            )
                            
                            LifeOSLinearProgress(progress = progress)
                            
                            // Session info
                            currentSession?.let { session ->
                                Text(session.taskName ?: "Focus Session", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                            }
                            
                            // Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                when (timerState) {
                                    is FocusTimerEngine.TimerState.RUNNING -> {
                                        Button(
                                            onClick = { focusTimerEngine.pause() },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest, contentColor = MaterialTheme.colorScheme.onSurface)
                                        ) {
                                            Text("Pause")
                                        }
                                        Button(
                                            onClick = { coroutineScope.launch { focusTimerEngine.stop() } },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                        ) {
                                            Text("Stop")
                                        }
                                    }
                                    is FocusTimerEngine.TimerState.PAUSED -> {
                                        Button(
                                            onClick = { focusTimerEngine.pause() },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                        ) {
                                            Text("Resume")
                                        }
                                        Button(
                                            onClick = { coroutineScope.launch { focusTimerEngine.stop() } },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                        ) {
                                            Text("Stop")
                                        }
                                    }
                                    is FocusTimerEngine.TimerState.COMPLETED -> {
                                        Button(
                                            onClick = { coroutineScope.launch { focusTimerEngine.startSession(com.lifeos.domain.model.FocusType.POMODORO) } },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                        ) {
                                            Text("Start New Session")
                                        }
                                    }
                                    else -> {
                                        Button(
                                            onClick = { coroutineScope.launch { focusTimerEngine.startSession(com.lifeos.domain.model.FocusType.POMODORO) } },
                                            modifier = Modifier.weight(1f).fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                        ) {
                                            Text("Start Focus Session")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    // Focus Types
                    LifeOSCard {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("Focus Types", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.padding(top = 12.dp))
                            
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickActionButton(
                                    label = "Pomodoro\n25 min",
                                    icon = Icons.Filled.Schedule,
                                    color = MaterialTheme.colorScheme.tertiary
                                ) { coroutineScope.launch { focusTimerEngine.startSession(com.lifeos.domain.model.FocusType.POMODORO) } }

                                QuickActionButton(
                                    label = "Deep Work\n90 min",
                                    icon = Icons.Filled.Psychology,
                                    color = MaterialTheme.colorScheme.primary
                                ) { coroutineScope.launch { focusTimerEngine.startSession(com.lifeos.domain.model.FocusType.DEEP_WORK) } }

                                QuickActionButton(
                                    label = "Quick Focus\n15 min",
                                    icon = Icons.Filled.Timer,
                                    color = MaterialTheme.colorScheme.secondary
                                ) { coroutineScope.launch { focusTimerEngine.startSession(com.lifeos.domain.model.FocusType.QUICK_FOCUS) } }
                            }
                        }
                    }
                }
            }
        }
    }
}
