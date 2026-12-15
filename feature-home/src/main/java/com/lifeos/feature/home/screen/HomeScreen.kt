package com.lifeos.feature.home.screen

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.domain.model.DeviceType
import com.lifeos.domain.model.EnergyPeriod
import com.lifeos.feature.home.viewmodel.HomeViewModel
import com.lifeos.feature.home.viewmodel.HomeViewModel.UiEvent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.hilt.navigation.compose.hiltViewModel
import kotlin.math.roundToInt

// @AndroidEntryPoint removed - not valid on @Composable functions
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val selectedRoomId by viewModel.selectedRoomId.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val energyPeriod by viewModel.energyPeriod.collectAsStateWithLifecycle()
    val devices by viewModel.devices.collectAsStateWithLifecycle()
    val rooms by viewModel.rooms.collectAsStateWithLifecycle()
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    val scenes by viewModel.scenes.collectAsStateWithLifecycle()
    val automations by viewModel.automations.collectAsStateWithLifecycle()
    val energySummary by viewModel.energySummary.collectAsStateWithLifecycle()
    val modes by viewModel.modes.collectAsStateWithLifecycle()
    val matterNetworks by viewModel.matterNetworks.collectAsStateWithLifecycle()

    var showCreateDevice by remember { mutableStateOf(false) }
    var showCreateRoom by remember { mutableStateOf(false) }
    var showCreateScene by remember { mutableStateOf(false) }
    var showCreateAutomation by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = selectedRoomId?.let { roomId ->
                            rooms.find { it.id == roomId }?.name
                        } ?: "Home",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (selectedRoomId != null) {
                        IconButton(onClick = { viewModel.onEvent(UiEvent.SelectRoom(null)) }) {
                            Text("←")
                        }
                    }
                },
                actions = {
                    if (selectedRoomId == null) {
                        IconButton(onClick = { showCreateRoom = true }) {
                            Text("+")
                        }
                        IconButton(onClick = { /* Settings */ }) {
                            Text("⚙")
                        }
                    } else {
                        IconButton(onClick = { showCreateDevice = true }) {
                            Text("+")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Room selector / tabs
                if (selectedRoomId == null) {
                    RoomSelector(
                        rooms = rooms,
                        onRoomClick = { viewModel.onEvent(UiEvent.SelectRoom(it)) }
                    )
                }

                // Tab row
                TabRow(
                    selectedTab = selectedTab,
                    onTabClick = { viewModel.onEvent(UiEvent.SelectTab(it)) },
                    tabs = listOf("Devices", "Groups", "Scenes", "Automations", "Energy", "Modes")
                )

                // Tab content
                when (selectedTab) {
                    0 -> DevicesTab(
                        devices = if (selectedRoomId != null) viewModel.getDevicesForSelectedRoom() else devices,
                        favorites = viewModel.getFavorites(),
                        onDeviceAction = { deviceId, action -> handleDeviceAction(viewModel, deviceId, action) }
                    )
                    1 -> GroupsTab(
                        groups = groups,
                        onActivate = { viewModel.onEvent(UiEvent.ActivateGroup(it)) }
                    )
                    2 -> ScenesTab(
                        scenes = scenes,
                        onActivate = { viewModel.onEvent(UiEvent.ActivateScene(it)) }
                    )
                    3 -> AutomationsTab(
                        automations = automations,
                        onToggle = { id, enabled -> viewModel.onEvent(UiEvent.ToggleAutomation(id, enabled)) }
                    )
                    4 -> EnergyTab(
                        energySummary = energySummary,
                        energyPeriod = energyPeriod,
                        onPeriodChange = { viewModel.onEvent(UiEvent.SelectEnergyPeriod(it)) }
                    )
                    5 -> ModesTab(
                        modes = modes,
                        onActivate = { viewModel.onEvent(UiEvent.ActivateMode(it)) }
                    )
                }
            }
        }

        if (showCreateDevice) {
            CreateDeviceDialog(onDismiss = { showCreateDevice = false }) { name, type, roomId ->
                val device = com.lifeos.domain.model.Device(
                    id = java.util.UUID.randomUUID().toString(),
                    name = name,
                    type = type,
                    roomId = roomId ?: ""
                )
                viewModel.onEvent(UiEvent.AddDevice(device))
                showCreateDevice = false
            }
        }

        if (showCreateRoom) {
            CreateRoomDialog(onDismiss = { showCreateRoom = false }) { name, icon ->
                val room = com.lifeos.domain.model.Room(name = name, icon = icon)
                viewModel.onEvent(UiEvent.AddRoom(room))
                showCreateRoom = false
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomSelector(
    rooms: List<com.lifeos.domain.model.Room>,
    onRoomClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth().height(100.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
    ) {
        items(rooms, key = { it.id }) { room ->
            RoomChip(room = room, onClick = { onRoomClick(room.id) })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomChip(room: com.lifeos.domain.model.Room, onClick: () -> Unit) {
    androidx.compose.material3.OutlinedCard(
        modifier = Modifier
            .width(80.dp)
            .padding(vertical = 8.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.size(40.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(room.icon, fontSize = 20.sp)
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            Text(room.name, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabRow(
    selectedTab: Int,
    onTabClick: (Int) -> Unit,
    tabs: List<String>
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEachIndexed { index, tab ->
            androidx.compose.material3.TextButton(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                onClick = { onTabClick(index) },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (index == selectedTab) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Text(tab, fontSize = 12.sp, fontWeight = if (index == selectedTab) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevicesTab(
    devices: List<com.lifeos.domain.model.Device>,
    favorites: List<com.lifeos.domain.model.Device>,
    onDeviceAction: (String, DeviceAction) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Favorites
        if (favorites.isNotEmpty()) {
            Text("⭐ Favorites", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(100.dp),
            ) {
                items(favorites, key = { it.id }) { device ->
                    FavoriteDeviceChip(device = device, onAction = { action -> onDeviceAction(device.id, action) })
                }
            }
        }

        // All devices by type
        val byType = devices.groupBy { it.type }.toList().sortedBy { it.first.ordinal }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(byType, key = { it.first.name }) { (type, typeDevices) ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("${type.icon} ${type.displayName}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    typeDevices.forEach { device ->
                        DeviceCard(device = device, onAction = { action -> onDeviceAction(device.id, action) })
                    }
                }
            }
        }

        if (devices.isEmpty()) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⌂", fontSize = 64.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                    Text("No devices yet", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Add your first smart device", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteDeviceChip(
    device: com.lifeos.domain.model.Device,
    onAction: (DeviceAction) -> Unit
) {
    androidx.compose.material3.OutlinedCard(
        modifier = Modifier
            .width(80.dp)
            .padding(vertical = 8.dp),
        onClick = { onAction(DeviceAction.TOGGLE) }
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.size(40.dp)
                    .background(
                        if (device.online) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                        RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(device.type.icon, fontSize = 20.sp)
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            Text(device.name, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceCard(
    device: com.lifeos.domain.model.Device,
    onAction: (DeviceAction) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Type icon
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.size(48.dp)
                    .background(
                        if (device.online) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                        RoundedCornerShape(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(device.type.icon, fontSize = 24.sp)
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(device.name, fontWeight = FontWeight.Medium)
                    Switch(
                        checked = device.online,
                        onCheckedChange = { onAction(if (it) DeviceAction.TURN_ON else DeviceAction.TURN_OFF) }
                    )
                }

                // Quick controls based on type
                when (device.type) {
                    DeviceType.LIGHT -> {
                        DeviceSlider(
                            label = "Brightness",
                            value = (device.attributes["brightness"] as? Number)?.toInt() ?: 100,
                            onChange = { onAction(DeviceAction.SET_BRIGHTNESS(it)) }
                        )
                    }
                    DeviceType.THERMOSTAT -> {
                        DeviceTemperatureControl(
                            current = (device.attributes["currentTemperature"] as? Number)?.toDouble() ?: 20.0,
                            target = (device.attributes["targetTemperature"] as? Number)?.toDouble() ?: 21.0,
                            onChange = { onAction(DeviceAction.SET_TEMPERATURE(it.toFloat())) }
                        )
                    }
                    DeviceType.LOCK -> {
                        Row {
                            Text(if (device.online) "Locked" else "Unlocked", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    else -> {
                        Text(device.attributes.entries.map { "${it.key}=${it.value}" }.joinToString(", "), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceSlider(label: String, value: Int, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(80.dp))
        Slider(
            modifier = Modifier.fillMaxWidth(),
            value = value.toFloat(),
            onValueChange = { onChange(it.roundToInt()) },
            valueRange = 0f..100f
        )
        Text("$value%", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(40.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceTemperatureControl(current: Double, target: Double, onChange: (Double) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Current: ${current}°C", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth())
        Text("Target: ", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        androidx.compose.material3.TextField(
            value = target.toString(),
            onValueChange = { onChange(it.toDoubleOrNull() ?: target) },
            modifier = Modifier.width(60.dp)
        )
        Text("°C", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupsTab(
    groups: List<com.lifeos.domain.model.DeviceGroup>,
    onActivate: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        groups.forEach { group ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onActivate(group.id) },
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(group.icon, fontSize = 24.sp)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(group.name, fontWeight = FontWeight.Medium)
                        Text("${group.deviceIds.size} devices", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = { onActivate(group.id) }) {
                        Text("▶")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScenesTab(
    scenes: List<com.lifeos.domain.model.Scene>,
    onActivate: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        scenes.forEach { scene ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onActivate(scene.id) },
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(scene.icon, fontSize = 24.sp)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(scene.name, fontWeight = FontWeight.Medium)
                        Text("${scene.deviceStates.size} devices", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = { onActivate(scene.id) }) {
                        Text("▶")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutomationsTab(
    automations: List<com.lifeos.domain.model.Automation>,
    onToggle: (String, Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        automations.forEach { automation ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⚙", fontSize = 24.sp)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(automation.name, fontWeight = FontWeight.Medium)
                        Text("${automation.triggers.size} triggers • ${automation.actions.size} actions", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (automation.lastTriggered != null) {
                            Text("Last run: ${automation.lastTriggered}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = automation.enabled,
                        onCheckedChange = { onToggle(automation.id, it) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnergyTab(
    energySummary: com.lifeos.domain.model.EnergySummary?,
    energyPeriod: EnergyPeriod,
    onPeriodChange: (EnergyPeriod) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Period selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EnergyPeriod.values().forEach { period ->
                androidx.compose.material3.FilterChip(
                    selected = period == energyPeriod,
                    onClick = { onPeriodChange(period) },
                    label = { Text(period.name) }
                )
            }
        }

        energySummary?.let { summary ->
            // Summary cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                EnergyStatCard("Total Energy", "${String.format("%.2f", summary.totalEnergyKwh)} kWh", "⚡")
                EnergyStatCard("Cost", String.format("$%.2f", summary.totalCost), "💰")
                EnergyStatCard("Peak Power", "${summary.peakPowerWatts.toInt()} W", "⬆")
            }

            // By device
            if (summary.byDevice.isNotEmpty()) {
                Text("By Device", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(summary.byDevice.toList().sortedByDescending { it.second }.take(10), key = { it.first }) { (deviceId, energy) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(deviceId)
                            Text("${String.format("%.2f", energy)} kWh")
                        }
                    }
                }
            }

            // By room
            if (summary.byRoom.isNotEmpty()) {
                Text("By Room", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(summary.byRoom.toList().sortedByDescending { it.second }, key = { it.first }) { (room, energy) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(room)
                            Text("${String.format("%.2f", energy)} kWh")
                        }
                    }
                }
            }
        } ?: run {
            Text("No energy data available", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = { /* Refresh */ }) {
                Text("Load Data")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnergyStatCard(label: String, value: String, icon: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModesTab(
    modes: List<com.lifeos.domain.model.HomeMode>,
    onActivate: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        modes.forEach { mode ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onActivate(mode.id) },
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(mode.icon, fontSize = 24.sp)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(mode.name, fontWeight = FontWeight.Medium)
                        Text("${mode.deviceStates.size} devices • ${mode.automationsEnabled.size} automations on", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = { onActivate(mode.id) }) {
                        Text("▶")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateDeviceDialog(onDismiss: () -> Unit, onConfirm: (String, com.lifeos.domain.model.DeviceType, String?) -> Unit) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(com.lifeos.domain.model.DeviceType.LIGHT) }
    var roomId by remember { mutableStateOf("") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Device") },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp)) {
                androidx.compose.material3.TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Device Name *") },
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { /* Show menu */ }) {
                    Text("Select type: ${type.displayName}")
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.TextField(
                    value = roomId,
                    onValueChange = { roomId = it },
                    label = { Text("Room ID (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.Button(onClick = { onConfirm(name, type, roomId.ifBlank { null }) }) {
                Text("Add")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRoomDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var icon by remember { mutableStateOf("🏠") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Room") },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp)) {
                androidx.compose.material3.TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Room Name *") },
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.TextField(
                    value = icon,
                    onValueChange = { icon = it },
                    label = { Text("Icon") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.Button(onClick = { onConfirm(name, icon) }) {
                Text("Add")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

sealed class DeviceAction {
    object TOGGLE : DeviceAction()
    object TURN_ON : DeviceAction()
    object TURN_OFF : DeviceAction()
    data class SET_BRIGHTNESS(val value: Int) : DeviceAction()
    object SET_COLOR_TEMPERATURE : DeviceAction()
    object SET_COLOR : DeviceAction()
    data class SET_TEMPERATURE(val value: Float) : DeviceAction()
    object LOCK : DeviceAction()
    object UNLOCK : DeviceAction()
}
private fun handleDeviceAction(viewModel: Any, deviceId: String, action: DeviceAction) {
    // Device action handling placeholder
}
