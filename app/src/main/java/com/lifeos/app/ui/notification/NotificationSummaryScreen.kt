package com.lifeos.app.ui.notification

import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.app.notification.LifeOSNotificationManager
import com.lifeos.app.notification.NotificationPriority
import com.lifeos.app.notification.SmartNotification
import com.lifeos.ui.components.EmptyState
import com.lifeos.ui.components.LifeOSCard
import com.lifeos.ui.theme.LifeOSTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Refresh
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSummaryScreen(
    notificationManager: LifeOSNotificationManager,
    onNavigateToAi: () -> Unit = {}
) {
    val notifications by notificationManager.notifications.collectAsStateWithLifecycle()
    var selectedFilter by remember { mutableStateOf("ALL") }
    val context = LocalContext.current

    val highCount = notifications.count { it.priority == NotificationPriority.HIGH }
    val medCount = notifications.count { it.priority == NotificationPriority.MEDIUM }
    val lowCount = notifications.count { it.priority == NotificationPriority.LOW }
    val unreadCount = notificationManager.getUnreadCount()

    val filteredList = when (selectedFilter) {
        "HIGH" -> notifications.filter { it.priority == NotificationPriority.HIGH }
        "MEDIUM" -> notifications.filter { it.priority == NotificationPriority.MEDIUM }
        "LOW" -> notifications.filter { it.priority == NotificationPriority.LOW }
        "UNREAD" -> notifications.filter { !it.isRead }
        else -> notifications
    }

    LifeOSTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                TopAppBar(
                    title = { Text("Smart Summary & Alerts", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                    actions = {
                        IconButton(onClick = { notificationManager.refreshSampleData() }) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                        }
                        IconButton(onClick = { notificationManager.clearAll() }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Clear All")
                        }
                    }
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Executive Summary Banner
                    item {
                        LifeOSCard {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text("AI Notification Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(onClick = onNavigateToAi) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Ask AI", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (highCount > 0)
                                        "You have $highCount high-priority alerts requiring attention (missed calls, meetings, & messages)."
                                    else
                                        "All clear! No urgent notifications pending.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PriorityBadgeCount("High Priority", highCount, MaterialTheme.colorScheme.error)
                                    PriorityBadgeCount("Medium", medCount, MaterialTheme.colorScheme.tertiary)
                                    PriorityBadgeCount("Low", lowCount, MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }

                    // Filters
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            FilterChip(
                                selected = selectedFilter == "ALL",
                                onClick = { selectedFilter = "ALL" },
                                label = { Text("All (${notifications.size})") }
                            )
                            FilterChip(
                                selected = selectedFilter == "UNREAD",
                                onClick = { selectedFilter = "UNREAD" },
                                label = { Text("Unread ($unreadCount)") }
                            )
                            FilterChip(
                                selected = selectedFilter == "HIGH",
                                onClick = { selectedFilter = "HIGH" },
                                label = { Text("High Priority ($highCount)") }
                            )
                            FilterChip(
                                selected = selectedFilter == "MEDIUM",
                                onClick = { selectedFilter = "MEDIUM" },
                                label = { Text("Medium ($medCount)") }
                            )
                            FilterChip(
                                selected = selectedFilter == "LOW",
                                onClick = { selectedFilter = "LOW" },
                                label = { Text("Low ($lowCount)") }
                            )
                        }
                    }

                    // Notification List
                    if (filteredList.isNotEmpty()) {
                        items(filteredList) { item ->
                            NotificationCard(
                                item = item,
                                onDismiss = { notificationManager.dismissNotification(item.id) },
                                onMarkAsRead = { notificationManager.markAsRead(item.id) },
                                onSendReply = { reply ->
                                    Toast.makeText(context, "AI Smart Reply copied & prepared: \"$reply\"", Toast.LENGTH_LONG).show()
                                }
                            )
                        }
                    } else {
                        item {
                            LifeOSCard {
                                EmptyState(
                                    icon = Icons.Filled.Notifications,
                                    title = "No Notifications",
                                    subtitle = "You are all caught up! New alerts and summaries will appear here.",
                                    actionLabel = "Refresh Alerts",
                                    action = { notificationManager.refreshSampleData() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PriorityBadgeCount(label: String, count: Int, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text("$label: $count", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun NotificationCard(
    item: SmartNotification,
    onDismiss: () -> Unit,
    onMarkAsRead: () -> Unit,
    onSendReply: (String) -> Unit
) {
    val timeFormat = DateTimeFormatter.ofPattern("h:mm a").withZone(ZoneId.systemDefault())
    val badgeColor = when (item.priority) {
        NotificationPriority.HIGH -> MaterialTheme.colorScheme.error
        NotificationPriority.MEDIUM -> MaterialTheme.colorScheme.tertiary
        NotificationPriority.LOW -> MaterialTheme.colorScheme.primary
    }

    LifeOSCard(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (item.isRead) 0.6f else 1f }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Unread indicator
                    if (!item.isRead) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(badgeColor)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(badgeColor)
                    )
                    Text(item.appName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("· ${item.category}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(timeFormat.format(item.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(item.text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            // AI Smart Reply Box
            item.suggestedReply?.let { reply ->
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text("AI Suggested Reply", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("\"$reply\"", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { onSendReply(reply) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Send Smart Reply", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Dismiss", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
