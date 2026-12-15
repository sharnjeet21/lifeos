package com.lifeos.app.ui.health

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.ui.components.EmptyState
import com.lifeos.ui.components.LifeOSCard
import com.lifeos.ui.components.MetricCard
import com.lifeos.feature.health.healthconnect.HealthConnectManager
import com.lifeos.ui.theme.LifeOSTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Sync
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthScreen(healthConnectManager: HealthConnectManager = viewModel()) {
    val vitals by healthConnectManager.observeVitals().collectAsStateWithLifecycle()
    val sleepSessions by healthConnectManager.observeSleepSessions().collectAsStateWithLifecycle()
    val workoutSessions by healthConnectManager.observeWorkoutSessions().collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    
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
                        title = { Text("Health", fontWeight = FontWeight.Bold) },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                        actions = {
                            IconButton(onClick = { healthConnectManager.syncData() }) {
                                Icon(
                                    imageVector = Icons.Filled.Sync,
                                    contentDescription = "Sync"
                                )
                            }
                        }
                    )
                    
                    // Vitals Grid
                    if (vitals.isNotEmpty()) {
                        LifeOSCard {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text("Vitals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.padding(top = 12.dp))
                                
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    vitals.forEach { vital ->
                                        MetricCard(
                                            title = vital.metricType.name.replace("_", " "),
                                            value = vital.value.toInt().toString(),
                                            unit = vital.unit,
                                            icon = getVitalIcon(vital.metricType),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    // Sleep
                    if (sleepSessions.isNotEmpty()) {
                        LifeOSCard {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text("Sleep", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.padding(top = 12.dp))
                                
                                sleepSessions.take(3).forEach { session ->
                                    SleepRow(session = session)
                                }
                            }
                        }
                    }
                    
                    // Workouts
                    if (workoutSessions.isNotEmpty()) {
                        LifeOSCard {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text("Workouts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.padding(top = 12.dp))
                                
                                workoutSessions.take(3).forEach { session ->
                                    WorkoutRow(session = session)
                                }
                            }
                        }
                    }
                    
                    if (vitals.isEmpty() && sleepSessions.isEmpty() && workoutSessions.isEmpty()) {
                        LifeOSCard {
                            EmptyState(
                                icon = Icons.Filled.Favorite,
                                title = "No Health Data",
                                subtitle = "Connect Health Connect to sync your health data",
                                actionLabel = "Connect Health Connect",
                                action = { coroutineScope.launch { healthConnectManager.requestPermissions() } }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SleepRow(session: com.lifeos.domain.model.SleepSession) {
    val dateFormat = java.time.format.DateTimeFormatter.ofPattern("EEE, MMM d").withZone(java.time.ZoneId.systemDefault())
    val hours = session.totalDurationMinutes / 60
    val mins = session.totalDurationMinutes % 60
    val qualityStr = session.sleepScore?.let { "Score $it" } ?: "Normal"
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Bedtime,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
        
        Column(modifier = Modifier.weight(1f)) {
            Text(dateFormat.format(session.startTime), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text("${hours}h ${mins}m · $qualityStr quality", 
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        
        Text("${hours}h ${mins}m", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun WorkoutRow(session: com.lifeos.domain.model.WorkoutSession) {
    val dateFormat = java.time.format.DateTimeFormatter.ofPattern("EEE, MMM d").withZone(java.time.ZoneId.systemDefault())
    val durationMinutes = session.durationSeconds / 60
    val hours = durationMinutes / 60
    val mins = durationMinutes % 60
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.tertiaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.FitnessCenter,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
        
        Column(modifier = Modifier.weight(1f)) {
            Text(dateFormat.format(session.startTime), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text("${session.activityType.name} · ${hours}h ${mins}m", 
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        
        Text("${session.caloriesBurned?.toInt() ?: 0} cal", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
    }
}

private fun getVitalIcon(type: com.lifeos.domain.model.HealthMetricType): androidx.compose.ui.graphics.vector.ImageVector {
    return when (type) {
        com.lifeos.domain.model.HealthMetricType.HEART_RATE, com.lifeos.domain.model.HealthMetricType.RESTING_HEART_RATE, com.lifeos.domain.model.HealthMetricType.HEART_RATE_VARIABILITY -> Icons.Filled.Favorite
        com.lifeos.domain.model.HealthMetricType.STEPS -> Icons.Filled.DirectionsWalk
        com.lifeos.domain.model.HealthMetricType.SLEEP_DURATION -> Icons.Filled.Bedtime
        else -> Icons.Filled.Favorite
    }
}
