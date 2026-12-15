package com.lifeos.app.ui.context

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.domain.model.ContextEvent
import com.lifeos.ui.components.EmptyState
import com.lifeos.ui.components.LifeOSCard
import com.lifeos.ui.components.StatusChip
import com.lifeos.feature.context.engine.ContextEngine
import com.lifeos.ui.theme.LifeOSTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Work
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContextScreen(contextEngine: ContextEngine = viewModel()) {
    val currentContext by contextEngine.currentContext.collectAsStateWithLifecycle()
    val contextHistory = emptyList<ContextEvent>()
    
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
                        title = { Text("Context Engine", fontWeight = FontWeight.Bold) },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                    
                    // Current Context Card
                    LifeOSCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Current Context", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.padding(top = 12.dp))
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(60.dp)
                                        .clip(CircleShape)
                                        .background(getContextColor(currentContext.contextType)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = getContextIcon(currentContext.contextType),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                
                                Column {
                                    Text(
                                        text = currentContext.contextType.name.replace("_", " "),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Activity: ${currentContext.activityType?.name?.replace("_", " ") ?: "Unknown"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.padding(top = 4.dp))
                                    StatusChip(
                                        text = "${(currentContext.confidence * 100).toInt()}% confidence",
                                        icon = Icons.Filled.Info
                                    )
                                }
                            }
                        }
                    }
                    
                    // Context History
                    if (contextHistory.isNotEmpty()) {
                        LifeOSCard {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text("Recent Context Changes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.padding(top = 12.dp))
                                
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    contextHistory.forEach { event ->
                                        ContextHistoryRow(event = event)
                                    }
                                }
                            }
                        }
                    } else {
                        LifeOSCard {
                            EmptyState(
                                icon = Icons.Filled.History,
                                title = "No Context History",
                                subtitle = "Context changes will appear here as they're detected"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContextHistoryRow(event: ContextEvent) {
    val timeFormat = java.time.format.DateTimeFormatter.ofPattern("h:mm a").withZone(java.time.ZoneId.systemDefault())
    val timeStr = timeFormat.format(event.timestamp)
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape)
                .background(getContextColor(event.contextType).copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = getContextIcon(event.contextType),
                contentDescription = null,
                tint = getContextColor(event.contextType),
                modifier = Modifier.size(20.dp)
            )
        }
        
        Column(modifier = Modifier.weight(1f)) {
            Text(event.contextType.name.replace("_", " "), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text("${(event.confidence * 100).toInt()}% · ${event.activityType?.name?.replace("_", " ") ?: "Unknown"}", 
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        
        Text(timeStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun getContextIcon(contextType: com.lifeos.domain.model.ContextType): ImageVector {
    return when (contextType) {
        com.lifeos.domain.model.ContextType.AT_HOME -> Icons.Filled.Home
        com.lifeos.domain.model.ContextType.WORKING, com.lifeos.domain.model.ContextType.AT_OFFICE -> Icons.Filled.Work
        com.lifeos.domain.model.ContextType.COMMUTING, com.lifeos.domain.model.ContextType.DRIVING, com.lifeos.domain.model.ContextType.IN_VEHICLE -> Icons.Filled.DirectionsCar
        com.lifeos.domain.model.ContextType.WALKING -> Icons.Filled.DirectionsWalk
        com.lifeos.domain.model.ContextType.RUNNING -> Icons.Filled.DirectionsRun
        com.lifeos.domain.model.ContextType.CYCLING -> Icons.Filled.DirectionsBike
        com.lifeos.domain.model.ContextType.EXERCISING, com.lifeos.domain.model.ContextType.AT_GYM -> Icons.Filled.FitnessCenter
        com.lifeos.domain.model.ContextType.SLEEPING -> Icons.Filled.Bedtime
        com.lifeos.domain.model.ContextType.SOCIALIZING -> Icons.Filled.Groups
        com.lifeos.domain.model.ContextType.SHOPPING -> Icons.Filled.ShoppingCart
        com.lifeos.domain.model.ContextType.COOKING -> Icons.Filled.Restaurant
        com.lifeos.domain.model.ContextType.IN_MEETING -> Icons.Filled.MeetingRoom
        else -> Icons.Filled.Help
    }
}

@Composable
private fun getContextColor(contextType: com.lifeos.domain.model.ContextType): Color {
    return when (contextType) {
        com.lifeos.domain.model.ContextType.AT_HOME -> MaterialTheme.colorScheme.primary
        com.lifeos.domain.model.ContextType.WORKING, com.lifeos.domain.model.ContextType.AT_OFFICE -> MaterialTheme.colorScheme.tertiary
        com.lifeos.domain.model.ContextType.COMMUTING, com.lifeos.domain.model.ContextType.DRIVING, com.lifeos.domain.model.ContextType.IN_VEHICLE -> MaterialTheme.colorScheme.secondary
        com.lifeos.domain.model.ContextType.WALKING, com.lifeos.domain.model.ContextType.RUNNING, com.lifeos.domain.model.ContextType.CYCLING -> MaterialTheme.colorScheme.primary
        com.lifeos.domain.model.ContextType.EXERCISING, com.lifeos.domain.model.ContextType.AT_GYM -> MaterialTheme.colorScheme.error
        com.lifeos.domain.model.ContextType.SLEEPING -> MaterialTheme.colorScheme.tertiary
        com.lifeos.domain.model.ContextType.SOCIALIZING -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}
