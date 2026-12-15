package com.lifeos.feature.backup.screen

import android.os.Bundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.domain.model.BackupStatus
import com.lifeos.domain.model.BackupType
import com.lifeos.domain.model.RestoreType
import com.lifeos.feature.backup.engine.BackupEngine
import com.lifeos.feature.backup.viewmodel.BackupViewModel
import com.lifeos.feature.backup.viewmodel.BackupViewModel.UiEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(viewModel: BackupViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    val selectedConfigId by viewModel.selectedConfigId.collectAsStateWithLifecycle()
    val configs by viewModel.configs.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
    val currentOperation by viewModel.currentOperation.collectAsStateWithLifecycle()

    var showCreateConfig by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Backup & Restore", fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    if (selectedConfigId != null) {
                        IconButton(onClick = { viewModel.onEvent(UiEvent.SelectConfig(null)) }) {
                            Text("⬅️")
                        }
                    }
                },
                actions = {
                    if (selectedConfigId == null) {
                        IconButton(onClick = { showCreateConfig = true }) {
                            Text("➕")
                        }
                    } else {
                        IconButton(onClick = { /* Run backup */ }) {
                            Text("▶️")
                        }
                        IconButton(onClick = { /* Restore */ }) {
                            Text("🔄")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { paddingValues ->
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                currentOperation?.let { operation ->
                    OperationBanner(operation = operation)
                }

                if (selectedConfigId == null) {
                    ConfigListScreen(
                        configs = configs,
                        onConfigClick = { viewModel.onEvent(UiEvent.SelectConfig(it)) },
                        onCreateConfig = { showCreateConfig = true }
                    )
                } else {
                    ConfigDetailScreen(
                        config = viewModel.getSelectedConfig()!!,
                        records = viewModel.getRecordsForSelectedConfig(),
                        syncStatus = syncStatus.firstOrNull { it.configId == selectedConfigId },
                        onRunBackup = { type -> viewModel.onEvent(UiEvent.RunBackup(selectedConfigId!!, type)) },
                        onRestore = { backupId, type -> viewModel.onEvent(UiEvent.RestoreBackup(backupId, type)) },
                        onSync = { viewModel.onEvent(UiEvent.SyncToCloud(selectedConfigId!!)) },
                        onBack = { viewModel.onEvent(UiEvent.SelectConfig(null)) }
                    )
                }
            }
        }

        if (showCreateConfig) {
            CreateConfigDialog(onDismiss = { showCreateConfig = false }) { name, scheduleType, storageType, encryptionEnabled ->
                val config = com.lifeos.domain.model.BackupConfig(
                    name = name,
                    schedule = com.lifeos.domain.model.BackupSchedule(type = scheduleType),
                    storage = com.lifeos.domain.model.StorageConfig(type = storageType),
                    encryption = com.lifeos.domain.model.EncryptionConfig(enabled = encryptionEnabled)
                )
                viewModel.onEvent(UiEvent.CreateConfig(config))
                showCreateConfig = false
            }
        }
    }
}

@Composable
fun OperationBanner(operation: BackupEngine.BackupOperation) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${operation.type.name} in progress...", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text("${(operation.progress * 100).toInt()}%", color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            androidx.compose.material3.LinearProgressIndicator(progress = operation.progress)
            Text(operation.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
        }
    }
}

@Composable
fun ConfigListScreen(
    configs: List<com.lifeos.domain.model.BackupConfig>,
    onConfigClick: (String) -> Unit,
    onCreateConfig: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Backup Configurations", fontWeight = FontWeight.Bold, fontSize = 18.sp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(configs, key = { it.id }) { config ->
                ConfigCard(config = config, onClick = { onConfigClick(config.id) })
            }
        }

        if (configs.isEmpty()) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("💾", fontSize = 64.sp)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                    Text("No backup configurations", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Create your first backup config", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onCreateConfig) {
                        Text("Create Configuration")
                    }
                }
            }
        }
    }
}

@Composable
fun ConfigCard(
    config: com.lifeos.domain.model.BackupConfig,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(config.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                if (config.enabled) {
                    Text("✓", color = MaterialTheme.colorScheme.tertiaryContainer, fontSize = 20.sp)
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Schedule: ${config.schedule.type.displayName}", fontSize = 12.sp)
                Text("Storage: ${config.storage.type.displayName}", fontSize = 12.sp)
                Text("Encryption: ${if (config.encryption.enabled) "On" else "Off"}", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun ConfigDetailScreen(
    config: com.lifeos.domain.model.BackupConfig,
    records: List<com.lifeos.domain.model.BackupRecord>,
    syncStatus: com.lifeos.domain.model.CloudSyncStatus?,
    onRunBackup: (BackupType) -> Unit,
    onRestore: (String, RestoreType) -> Unit,
    onSync: () -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(config.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    if (config.enabled) {
                        Text("✓", color = MaterialTheme.colorScheme.tertiaryContainer, fontSize = 20.sp)
                    }
                }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Schedule: ${config.schedule.type.displayName}", fontSize = 12.sp)
                    Text("Storage: ${config.storage.type.displayName}", fontSize = 12.sp)
                    Text("Encryption: ${if (config.encryption.enabled) "On" else "Off"}", fontSize = 12.sp)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                onClick = { onRunBackup(BackupType.FULL) }
            ) {
                Text("Full Backup")
            }
            Button(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                onClick = { onRunBackup(BackupType.INCREMENTAL) }
            ) {
                Text("Incremental")
            }
        }

        Text("Backup History", fontWeight = FontWeight.Bold, fontSize = 18.sp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(records, key = { it.id }) { record ->
                BackupRecordCard(record = record, onRestore = { type -> onRestore(record.id, type) })
            }
        }

        if (records.isEmpty()) {
            Text("No backups yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun BackupRecordCard(
    record: com.lifeos.domain.model.BackupRecord,
    onRestore: (RestoreType) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Backup", fontWeight = FontWeight.Medium)
                    Text(record.startTime.toString(), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(record.status.name, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Size: ${formatBytes(record.totalSizeBytes)}", fontSize = 12.sp)
                Text("Files: ${record.fileCount}", fontSize = 12.sp)
            }

            if (record.status == BackupStatus.COMPLETED) {
                Button(
                    modifier = Modifier.align(Alignment.End),
                    onClick = { onRestore(RestoreType.FULL) }
                ) {
                    Text("Restore")
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    return when {
        bytes >= 1_000_000_000 -> "${String.format("%.1f", bytes / 1_000_000_000.0)} GB"
        bytes >= 1_000_000 -> "${String.format("%.1f", bytes / 1_000_000.0)} MB"
        bytes >= 1_000 -> "${String.format("%.1f", bytes / 1_000.0)} KB"
        else -> "$bytes B"
    }
}

@Composable
fun CreateConfigDialog(onDismiss: () -> Unit, onConfirm: (String, com.lifeos.domain.model.ScheduleType, com.lifeos.domain.model.StorageType, Boolean) -> Unit) {
    var name by remember { mutableStateOf("") }
    var scheduleType by remember { mutableStateOf(com.lifeos.domain.model.ScheduleType.DAILY) }
    var storageType by remember { mutableStateOf(com.lifeos.domain.model.StorageType.LOCAL) }
    var encryptionEnabled by remember { mutableStateOf(true) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Backup Configuration") },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp)) {
                androidx.compose.material3.TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Configuration Name *") },
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                Text("Schedule: ${scheduleType.displayName}", fontSize = 14.sp)
                Text("Storage: ${storageType.displayName}", fontSize = 14.sp)
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, scheduleType, storageType, encryptionEnabled) }) {
                Text("Create")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
