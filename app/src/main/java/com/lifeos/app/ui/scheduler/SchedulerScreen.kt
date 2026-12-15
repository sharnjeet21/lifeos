package com.lifeos.app.ui.scheduler

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.app.ui.components.DashboardComponents.ScheduleCard
import com.lifeos.domain.model.DailySchedule
import com.lifeos.domain.model.EnergyLevel
import com.lifeos.domain.model.HourlyEnergy
import com.lifeos.feature.scheduler.SmartScheduler
import com.lifeos.ui.components.EmptyState
import com.lifeos.ui.components.LifeOSCard
import com.lifeos.ui.theme.LifeOSTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchedulerScreen(smartScheduler: SmartScheduler = androidx.hilt.navigation.compose.hiltViewModel()) {
    val dailySchedule by smartScheduler.currentSchedule.collectAsStateWithLifecycle()
    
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
                        title = { Text("Scheduler", fontWeight = FontWeight.Bold) },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                        actions = {
                            IconButton(onClick = { /* Generate schedule */ }) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "Generate schedule"
                                )
                            }
                        }
                    )
                    
                    // Today's Schedule
                    dailySchedule?.let { schedule ->
                        ScheduleCard(schedule = schedule)
                    } ?: run {
                        LifeOSCard {
                            EmptyState(
                                icon = Icons.Filled.CalendarToday,
                                title = "No Schedule Generated",
                                subtitle = "Generate your optimized daily schedule",
                                actionText = "Generate Schedule",
                                onAction = { }
                            )
                        }
                    }
                    
                    // Energy Profile
                    dailySchedule?.let { schedule ->
                        if (schedule.energyProfile.isNotEmpty()) {
                            LifeOSCard {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text("Energy Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.padding(top = 12.dp))
                                    
                                    EnergyProfileChart(energyProfile = schedule.energyProfile)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EnergyProfileChart(energyProfile: List<HourlyEnergy>) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        energyProfile.forEach { hourEnergy ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((hourEnergy.confidence * 100).dp.coerceIn(4.dp, 100.dp))
                        .background(getEnergyColor(hourEnergy.level))
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                )
                
                Spacer(modifier = Modifier.padding(top = 4.dp))
                Text("${hourEnergy.hour}:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun getEnergyColor(level: EnergyLevel): Color {
    return when (level) {
        EnergyLevel.VERY_HIGH -> MaterialTheme.colorScheme.primary
        EnergyLevel.HIGH -> MaterialTheme.colorScheme.tertiary
        EnergyLevel.MEDIUM -> MaterialTheme.colorScheme.secondary
        EnergyLevel.LOW -> MaterialTheme.colorScheme.error
        EnergyLevel.VERY_LOW -> MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
    }
}
