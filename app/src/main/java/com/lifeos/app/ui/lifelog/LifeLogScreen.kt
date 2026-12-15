package com.lifeos.app.ui.lifelog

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.domain.model.ContextType
import com.lifeos.domain.model.LifeLogEntry
import com.lifeos.domain.model.LifeLogType
import com.lifeos.feature.lifelog.timeline.LifeLogManager
import com.lifeos.ui.components.EmptyState
import com.lifeos.ui.components.LifeOSCard
import com.lifeos.ui.theme.LifeOSTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Place
import kotlinx.coroutines.launch
import java.time.Instant
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifeLogScreen(lifeLogManager: LifeLogManager = viewModel()) {
    val recentEntries by lifeLogManager.recentEntries.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf(LifeLogType.NOTE) }
    var titleText by remember { mutableStateOf("") }
    var descText by remember { mutableStateOf("") }
    
    fun openDialog(type: LifeLogType = LifeLogType.NOTE) {
        selectedType = type
        titleText = when (type) {
            LifeLogType.NOTE -> "Quick Note"
            LifeLogType.PHOTO_TAKEN -> "Photo Memory"
            LifeLogType.CALL -> "Audio Voice Note"
            LifeLogType.PLACE_VISIT -> "Visited Place"
            else -> "New Log Entry"
        }
        descText = ""
        showAddDialog = true
    }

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
                        title = { Text("LifeLog", fontWeight = FontWeight.Bold) },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                        actions = {
                            IconButton(onClick = { openDialog(LifeLogType.NOTE) }) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Add entry"
                                )
                            }
                        }
                    )
                    
                    // Quick Add Buttons
                    LifeOSCard {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("Quick Add", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.padding(top = 12.dp))
                            
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickLogButton("Note", Icons.Filled.Note, MaterialTheme.colorScheme.tertiary, Modifier.weight(1f)) { openDialog(LifeLogType.NOTE) }
                                QuickLogButton("Photo", Icons.Filled.Image, MaterialTheme.colorScheme.primary, Modifier.weight(1f)) { openDialog(LifeLogType.PHOTO_TAKEN) }
                                QuickLogButton("Audio", Icons.Filled.Mic, MaterialTheme.colorScheme.error, Modifier.weight(1f)) { openDialog(LifeLogType.CALL) }
                                QuickLogButton("Place", Icons.Filled.Place, MaterialTheme.colorScheme.secondary, Modifier.weight(1f)) { openDialog(LifeLogType.PLACE_VISIT) }
                            }
                        }
                    }
                    
                    // Recent Entries
                    if (recentEntries.isNotEmpty()) {
                        LifeOSCard {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text("Today", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.padding(top = 12.dp))
                                
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(recentEntries) { entry ->
                                        LifeLogEntryRow(entry = entry)
                                    }
                                }
                            }
                        }
                    } else {
                        LifeOSCard {
                            EmptyState(
                                icon = Icons.Filled.EventNote,
                                title = "No Entries Today",
                                subtitle = "Start logging your life - add notes, photos, places, and more",
                                actionLabel = "Add First Entry",
                                action = { openDialog(LifeLogType.NOTE) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New Log Entry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = titleText,
                        onValueChange = { titleText = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = descText,
                        onValueChange = { descText = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (titleText.isNotBlank()) {
                            val entry = LifeLogEntry(
                                id = System.currentTimeMillis(),
                                timestamp = Instant.now(),
                                type = selectedType,
                                title = titleText.trim(),
                                description = descText.ifBlank { null },
                                contextType = ContextType.UNKNOWN
                            )
                            coroutineScope.launch {
                                lifeLogManager.insertEntry(entry)
                            }
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun QuickLogButton(
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val buttonColor = color
    
    Card(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(32.dp).clip(CircleShape)
                    .background(buttonColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.padding(top = 4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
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
            modifier = Modifier.size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Note,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
        
        Column(modifier = Modifier.weight(1f)) {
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
