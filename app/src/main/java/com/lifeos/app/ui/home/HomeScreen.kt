package com.lifeos.app.ui.home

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.app.ui.components.DashboardComponents
import com.lifeos.domain.model.ContextType
import com.lifeos.feature.home.dashboard.HomeDashboardViewModel
import com.lifeos.ui.components.LifeOSCard
import com.lifeos.ui.components.StatusChip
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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Work

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeDashboardViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
    onNavigateToFocus: () -> Unit = {},
    onNavigateToLifeLog: () -> Unit = {},
    onNavigateToHealth: () -> Unit = {},
    onNavigateToFinance: () -> Unit = {},
    onNavigateToSafety: () -> Unit = {},
    onNavigateToAi: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToContext: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {}
) {
    val currentContext by viewModel.currentContext.collectAsStateWithLifecycle()
    val dailySchedule by viewModel.dailySchedule.collectAsStateWithLifecycle()
    val heartRate by viewModel.heartRate.collectAsStateWithLifecycle()
    val steps by viewModel.steps.collectAsStateWithLifecycle()
    val sleep by viewModel.sleep.collectAsStateWithLifecycle()
    val activeFocus by viewModel.activeFocus.collectAsStateWithLifecycle()
    val recentLifeLog by viewModel.recentLifeLog.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    
    val contextIcon = getContextIcon(currentContext.contextType)
    val scrollState = rememberScrollState()
    
    LifeOSTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top App Bar
                TopAppBar(
                    title = { Text("LifeOS", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    actions = {
                        IconButton(onClick = onNavigateToNotifications) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Alerts"
                            )
                        }
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Settings"
                            )
                        }
                    }
                )
                
                // Current Context Card
                LifeOSCard(
                    onClick = onNavigateToContext
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "Current Context",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.padding(top = 4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(40.dp)
                                        .clip(CircleShape)
                                        .background(getContextColor(currentContext.contextType)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = contextIcon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = currentContext.contextType.name.replace("_", " "),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${(currentContext.confidence * 100).toInt()}% confidence",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        
                        currentContext.activityType?.let { activity ->
                            StatusChip(
                                text = activity.name.replace("_", " "),
                                icon = Icons.Filled.DirectionsWalk
                            )
                        }
                    }
                }
                
                // Health Metrics Row
                if (heartRate != null || steps != null || sleep != null) {
                    DashboardComponents.HealthMetricsRow(
                        heartRate = heartRate,
                        steps = steps,
                        sleep = sleep
                    )
                }
                
                // Active Focus Session
                activeFocus?.let { session ->
                    DashboardComponents.ActiveFocusCard(session = session)
                }
                
                // Today's Schedule
                dailySchedule?.let { schedule ->
                    DashboardComponents.ScheduleCard(schedule = schedule)
                }
                
                // Recent LifeLog Entries
                if (recentLifeLog.isNotEmpty()) {
                    DashboardComponents.RecentLifeLogCard(entries = recentLifeLog)
                }
                
                // Quick Actions
                DashboardComponents.QuickActionsGrid(
                    onNavigateToFocus = onNavigateToFocus,
                    onNavigateToLifeLog = onNavigateToLifeLog,
                    onNavigateToHealth = onNavigateToHealth,
                    onNavigateToFinance = onNavigateToFinance,
                    onNavigateToSafety = onNavigateToSafety,
                    onNavigateToAi = onNavigateToAi
                )
            }
        }
    }
}

private fun getContextIcon(contextType: ContextType): ImageVector {
    return when (contextType) {
        ContextType.AT_HOME -> Icons.Filled.Home
        ContextType.WORKING, ContextType.AT_OFFICE -> Icons.Filled.Work
        ContextType.COMMUTING, ContextType.DRIVING, ContextType.IN_VEHICLE -> Icons.Filled.DirectionsCar
        ContextType.WALKING -> Icons.Filled.DirectionsWalk
        ContextType.RUNNING -> Icons.Filled.DirectionsRun
        ContextType.CYCLING -> Icons.Filled.DirectionsBike
        ContextType.EXERCISING, ContextType.AT_GYM -> Icons.Filled.FitnessCenter
        ContextType.SLEEPING -> Icons.Filled.Bedtime
        ContextType.SOCIALIZING -> Icons.Filled.Groups
        ContextType.SHOPPING -> Icons.Filled.ShoppingCart
        ContextType.COOKING -> Icons.Filled.Restaurant
        ContextType.IN_MEETING -> Icons.Filled.MeetingRoom
        else -> Icons.Filled.Help
    }
}

@Composable
private fun getContextColor(contextType: ContextType): Color {
    return when (contextType) {
        ContextType.AT_HOME -> MaterialTheme.colorScheme.primary
        ContextType.WORKING, ContextType.AT_OFFICE -> MaterialTheme.colorScheme.tertiary
        ContextType.COMMUTING, ContextType.DRIVING, ContextType.IN_VEHICLE -> MaterialTheme.colorScheme.secondary
        ContextType.WALKING, ContextType.RUNNING, ContextType.CYCLING -> MaterialTheme.colorScheme.primary
        ContextType.EXERCISING, ContextType.AT_GYM -> MaterialTheme.colorScheme.error
        ContextType.SLEEPING -> MaterialTheme.colorScheme.tertiary
        ContextType.SOCIALIZING -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}
