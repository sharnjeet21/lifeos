package com.lifeos.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lifeos.domain.model.DailySchedule
import com.lifeos.domain.model.FocusSession
import com.lifeos.domain.model.HealthVital
import com.lifeos.domain.model.LifeLogEntry
import com.lifeos.ui.components.CommonComponents
import com.lifeos.ui.components.CommonComponents.LifeOSCard
import com.lifeos.ui.components.CommonComponents.MetricCard
import com.lifeos.ui.components.CommonComponents.StatusChip
import com.lifeos.ui.theme.LifeOSTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.SmartToy
import java.time.Instant

object DashboardComponents {
    
    @Composable
    fun HealthMetricsRow(
        heartRate: HealthVital?,
        steps: HealthVital?,
        sleep: HealthVital?
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            heartRate?.let {
                MetricCard(
                    title = "Heart Rate",
                    value = it.value.toInt().toString(),
                    unit = "bpm",
                    icon = Icons.Filled.Favorite,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )
            }
            
            steps?.let {
                MetricCard(
                    title = "Steps",
                    value = (it.value / 1000).toInt().toString(),
                    unit = "k",
                    icon = Icons.Filled.DirectionsWalk,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )
            }
            
            sleep?.let {
                val hours = (it.value / 60).toInt()
                val mins = (it.value % 60).toInt()
                MetricCard(
                    title = "Sleep",
                    value = "$hours",
                    unit = "h $mins m",
                    icon = Icons.Filled.Bedtime,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )
            }
        }
    }
    
    @Composable
    fun ActiveFocusCard(session: FocusSession) {
        val elapsed = Instant.now().toEpochMilli() - session.startTime.toEpochMilli()
        val elapsedMinutes = (elapsed / 60000).toInt()
        val progress = (elapsedMinutes.toFloat() / session.plannedDurationMinutes).coerceIn(0f, 1f)
        
        LifeOSCard {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Active Focus Session", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${session.type.name}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                
                Spacer(modifier = Modifier.padding(top = 12.dp))
                
                Text(
                    text = session.taskName ?: "Focus Time",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.padding(top = 8.dp))
                
                Box(
                    modifier = Modifier.size(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(80.dp),
                        strokeWidth = 8.dp
                    )
                    Text(
                        text = "${(session.plannedDurationMinutes - elapsedMinutes).coerceAtLeast(0)} min left",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.padding(top = 12.dp))
                
                CommonComponents.LifeOSLinearProgress(progress = progress)
            }
        }
    }
    
    @Composable
    fun ScheduleCard(schedule: DailySchedule) {
        LifeOSCard {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Today's Schedule", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Icon(
                        imageVector = Icons.Filled.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                
                Spacer(modifier = Modifier.padding(top = 12.dp))
                
                if (schedule.events.isEmpty() && schedule.focusBlocks.isEmpty()) {
                    Text("No events scheduled", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val allItems = (schedule.events.map { ScheduleItem(it.startDateTime.toInstant(), it.endDateTime.toInstant(), it.title, MaterialTheme.colorScheme.tertiary, true) } +
                                   schedule.focusBlocks.map { ScheduleItem(Instant.ofEpochMilli(it.startTime), Instant.ofEpochMilli(it.endTime), it.taskName ?: "Focus Block", MaterialTheme.colorScheme.primary, false) })
                        .sortedBy { it.startTime.toEpochMilli() }
                        .take(5)
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allItems.forEach { item ->
                            ScheduleItemRow(item = item)
                        }
                    }
                }
            }
        }
    }
    
    data class ScheduleItem(
        val startTime: Instant,
        val endTime: Instant,
        val title: String,
        val color: Color,
        val isEvent: Boolean
    )

    @Composable
    fun ScheduleItemRow(item: ScheduleItem) {
        val timeFormat = java.time.format.DateTimeFormatter.ofPattern("h:mm a").withZone(java.time.ZoneId.systemDefault())
        val startStr = timeFormat.format(item.startTime)
        val endStr = timeFormat.format(item.endTime)
        val itemColor = item.color
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "$startStr - $endStr",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(80.dp)
            )
            
            Box(
                modifier = Modifier.size(8.dp).clip(CircleShape)
                    .background(itemColor)
            )
            
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
    
    @Composable
    fun RecentLifeLogCard(entries: List<LifeLogEntry>) {
        LifeOSCard {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text("Recent Activity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.padding(top = 12.dp))
                
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    entries.take(3).forEach { entry ->
                        LifeLogEntryRow(entry = entry)
                    }
                }
            }
        }
    }
    
    @Composable
    fun LifeLogEntryRow(entry: LifeLogEntry) {
        val timeFormat = java.time.format.DateTimeFormatter.ofPattern("h:mm a").withZone(java.time.ZoneId.systemDefault())
        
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
                    imageVector = getTypeIcon(entry.type),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(entry.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                entry.description?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
            
            Text(
                text = timeFormat.format(entry.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    
    private fun getTypeIcon(type: com.lifeos.domain.model.LifeLogType): ImageVector {
        return when (type) {
            com.lifeos.domain.model.LifeLogType.NOTE -> Icons.Filled.Note
            com.lifeos.domain.model.LifeLogType.PHOTO_TAKEN -> Icons.Filled.Photo
            com.lifeos.domain.model.LifeLogType.CALL, com.lifeos.domain.model.LifeLogType.MESSAGE -> Icons.Filled.Mic
            com.lifeos.domain.model.LifeLogType.PLACE_VISIT -> Icons.Filled.Place
            com.lifeos.domain.model.LifeLogType.MEETING -> Icons.Filled.People
            com.lifeos.domain.model.LifeLogType.ACTIVITY -> Icons.Filled.DirectionsWalk
            com.lifeos.domain.model.LifeLogType.WORKOUT -> Icons.Filled.FitnessCenter
            com.lifeos.domain.model.LifeLogType.MEAL -> Icons.Filled.Restaurant
            com.lifeos.domain.model.LifeLogType.MOOD -> Icons.Filled.SentimentSatisfied
            com.lifeos.domain.model.LifeLogType.TRAVEL -> Icons.Filled.Flight
            com.lifeos.domain.model.LifeLogType.MEDICATION -> Icons.Filled.LocalHospital
            else -> Icons.Filled.Event
        }
    }
    
    @Composable
    fun QuickActionsGrid(
        onNavigateToFocus: () -> Unit = {},
        onNavigateToLifeLog: () -> Unit = {},
        onNavigateToHealth: () -> Unit = {},
        onNavigateToFinance: () -> Unit = {},
        onNavigateToSafety: () -> Unit = {},
        onNavigateToAi: () -> Unit = {}
    ) {
        val actions = listOf(
            QuickAction("Focus", Icons.Filled.Psychology, MaterialTheme.colorScheme.tertiary, onNavigateToFocus),
            QuickAction("Log", Icons.Filled.Add, MaterialTheme.colorScheme.primary, onNavigateToLifeLog),
            QuickAction("Health", Icons.Filled.Favorite, MaterialTheme.colorScheme.error, onNavigateToHealth),
            QuickAction("Finance", Icons.Filled.AccountBalanceWallet, MaterialTheme.colorScheme.secondary, onNavigateToFinance),
            QuickAction("SOS", Icons.Filled.Emergency, MaterialTheme.colorScheme.error, onNavigateToSafety),
            QuickAction("AI", Icons.Filled.SmartToy, MaterialTheme.colorScheme.tertiary, onNavigateToAi)
        )
        
        LifeOSCard {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Quick Actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.padding(top = 12.dp))
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 0.dp)
                ) {
                    items(actions) { action ->
                        QuickActionButton(action = action)
                    }
                }
            }
        }
    }
    
    data class QuickAction(
        val label: String,
        val icon: ImageVector,
        val color: Color,
        val onClick: () -> Unit
    )
    
    @Composable
    fun QuickActionButton(action: QuickAction) {
        val actionColor = action.color

        Card(
            onClick = action.onClick,
            modifier = Modifier.size(80.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(8.dp).fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape)
                        .background(actionColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.padding(top = 4.dp))
                Text(action.label, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
            }
        }
    }

    @Composable
    fun QuickActionButton(
        label: String,
        icon: ImageVector,
        color: Color,
        onClick: () -> Unit
    ) {
        QuickActionButton(action = QuickAction(label, icon, color, onClick))
    }
}
