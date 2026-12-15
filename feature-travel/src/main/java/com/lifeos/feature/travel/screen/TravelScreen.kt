@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.lifeos.feature.travel.screen

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.feature.travel.viewmodel.TravelViewModel
import com.lifeos.feature.travel.viewmodel.TravelViewModel.UiEvent
import dagger.hilt.android.AndroidEntryPoint
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch

// @AndroidEntryPoint removed - not valid on @Composable functions
@Composable
fun TravelScreen(viewModel: TravelViewModel = hiltViewModel()) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val trips by viewModel.trips.collectAsStateWithLifecycle()
    val currentTrip by viewModel.currentTrip.collectAsStateWithLifecycle()
    val itinerary by viewModel.itinerary.collectAsStateWithLifecycle()
    val packingLists by viewModel.packingLists.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val companions by viewModel.companions.collectAsStateWithLifecycle()

    var showCreateTrip by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val tripTitle = currentTrip?.title ?: "Travel"
                    Text(tripTitle, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    if (currentTrip != null) {
                        IconButton(onClick = { viewModel.onEvent(UiEvent.SelectTrip(null)) }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back to trips")
                        }
                    }
                },
                actions = {
                    if (currentTrip == null) {
                        IconButton(onClick = { showCreateTrip = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Create trip")
                        }
                        IconButton(onClick = { /* Settings */ }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    } else {
                        // Tab icons
                        IconButton(onClick = { viewModel.onEvent(UiEvent.SelectTab(0)) }) {
                            Icon(Icons.Default.Map, contentDescription = "Itinerary", tint = if (selectedTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                        IconButton(onClick = { viewModel.onEvent(UiEvent.SelectTab(1)) }) {
                            Icon(Icons.Default.Luggage, contentDescription = "Packing", tint = if (selectedTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                        IconButton(onClick = { viewModel.onEvent(UiEvent.SelectTab(2)) }) {
                            Icon(Icons.Default.Payment, contentDescription = "Expenses", tint = if (selectedTab == 2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                        IconButton(onClick = { viewModel.onEvent(UiEvent.SelectTab(3)) }) {
                            Icon(Icons.Default.Description, contentDescription = "Documents", tint = if (selectedTab == 3) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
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
            if (currentTrip == null) {
                TripListScreen(
                    trips = trips,
                    onTripClick = { viewModel.onEvent(UiEvent.SelectTrip(it)) },
                    onCreateTrip = { showCreateTrip = true }
                )
            } else {
                currentTrip?.let { trip ->
                    when (selectedTab) {
                        0 -> ItineraryTab(
                            trip = trip,
                            itinerary = itinerary,
                            onAddItem = { /* Show add item dialog */ }
                        )
                        1 -> PackingTab(
                            trip = trip,
                            packingLists = packingLists,
                            onAddList = { /* Show add list dialog */ }
                        )
                        2 -> ExpensesTab(
                            trip = trip,
                            expenses = expenses,
                            onAddExpense = { /* Show add expense dialog */ }
                        )
                        3 -> DocumentsTab(
                            trip = trip,
                            documents = documents,
                            onAddDocument = { /* Show add document dialog */ }
                        )
                        else -> ItineraryTab(
                            trip = trip,
                            itinerary = itinerary,
                            onAddItem = { }
                        )
                    }
                }
            }
        }

        if (showCreateTrip) {
            CreateTripDialog(onDismiss = { showCreateTrip = false }) { name, destination, startDate, endDate ->
                val trip = com.lifeos.domain.model.Trip(
                    title = name,
                    destination = destination,
                    startDate = startDate,
                    endDate = endDate
                )
                viewModel.onEvent(UiEvent.CreateTrip(trip))
                showCreateTrip = false
            }
        }
    }
}

@Composable
fun TripListScreen(
    trips: List<com.lifeos.domain.model.Trip>,
    onTripClick: (String) -> Unit,
    onCreateTrip: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Stats
        val upcoming = trips.filter { it.status != com.lifeos.domain.model.TripStatus.COMPLETED && it.status != com.lifeos.domain.model.TripStatus.CANCELLED }
        val completed = trips.filter { it.status == com.lifeos.domain.model.TripStatus.COMPLETED }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard("Upcoming", upcoming.size.toString(), Icons.Default.Directions, MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            StatCard("Completed", completed.size.toString(), Icons.Default.CheckCircle, MaterialTheme.colorScheme.tertiary, modifier = Modifier.weight(1f))
            StatCard("Countries", completed.flatMap { it.destination.split(",").map { it.trim() } }.distinct().size.toString(), Icons.Default.Public, MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f))
        }

        // Upcoming trips
        if (upcoming.isNotEmpty()) {
            Text("Upcoming Trips", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(upcoming, key = { it.id }) { trip ->
                    TripCard(trip = trip, onClick = { onTripClick(trip.id) })
                }
            }
        }

        // Past trips
        if (completed.isNotEmpty()) {
            Text("Past Trips", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(completed, key = { it.id }) { trip ->
                    TripCard(trip = trip, onClick = { onTripClick(trip.id) })
                }
            }
        }

        if (trips.isEmpty()) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Directions, contentDescription = "", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No trips yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Plan your first adventure", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onCreateTrip) {
                        Text("Create Trip")
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().padding(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = "", tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TripCard(
    trip: com.lifeos.domain.model.Trip,
    onClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        onClick = { expanded = !expanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Main compact row (always visible)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status indicator
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(48.dp)
                        .background(trip.status.statusColor(), RoundedCornerShape(2.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    // Line 1: Title + Status badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(trip.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        Text(
                            trip.status.label(),
                            style = MaterialTheme.typography.labelSmall,
                            color = trip.status.statusColor()
                        )
                    }
                    // Line 2: Destination + Dates
                    Text(
                        "${trip.destination} • ${trip.startDate} - ${trip.endDate} (${trip.durationDays}d)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Expand/collapse indicator
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Expanded content (optional details)
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(start = 56.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 56.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Budget
                    if (trip.budget.totalBudget > 0) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Budget", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                String.format("$%.0f / $%.0f", trip.budget.spent, trip.budget.totalBudget),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (trip.budget.percentUsed > 80) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    // Tags
                    if (trip.tags.isNotEmpty()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Tags", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                trip.tags.joinToString(", "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    // Status
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Status", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            trip.status.label(),
                            style = MaterialTheme.typography.bodySmall,
                            color = trip.status.statusColor()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ItineraryTab(
    trip: com.lifeos.domain.model.Trip,
    itinerary: List<com.lifeos.domain.model.ItineraryItem>,
    onAddItem: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Trip overview - compact
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
            Row(
                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ItineraryStat("Items", itinerary.size.toString())
                ItineraryStat("Days", trip.durationDays.toString())
            }
        }

        // Itinerary items grouped by date
        val grouped = itinerary.groupBy { it.startDateTime.toLocalDate() }
            .toList()
            .sortedBy { it.first }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(grouped, key = { it.first.toString() }) { (date, items) ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        date.format(java.time.format.DateTimeFormatter.ofPattern("EEE, MMM d")),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    items.sortedBy { it.startDateTime }.forEach { item ->
                        ItineraryItemCard(item = item)
                    }
                }
            }
        }

        if (itinerary.isEmpty()) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.EventNote, contentDescription = "", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No itinerary items yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onAddItem) {
                        Text("Add Item")
                    }
                }
            }
        }
    }
}

@Composable
fun ItineraryStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ItineraryItemCard(item: com.lifeos.domain.model.ItineraryItem) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Main compact row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.type.icon, fontSize = 20.sp)
                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    // Line 1: Title + Time
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        Text(
                            "${item.startDateTime.toLocalTime()} - ${item.endDateTime.toLocalTime()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Line 2: Location + Type
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            item.location ?: "No location",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            item.type.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Status indicator
                if (!item.paid) {
                    Icon(Icons.Default.Pending, contentDescription = "Pending", tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(18.dp))
                } else {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Paid", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                }

                // Expand indicator
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Expanded details
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(start = 36.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(modifier = Modifier.fillMaxWidth().padding(start = 36.dp)) {
                    if (!item.notes.isNullOrBlank()) {
                        Text(
                            item.notes ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    if (!item.confirmationCode.isNullOrBlank()) {
                        Row {
                            Text("Confirmation: ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(item.confirmationCode ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    if (!item.bookingUrl.isNullOrBlank()) {
                        Row {
                            Text("Booking: ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(item.bookingUrl ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    if (item.cost > 0) {
                        Row {
                            Text("Cost: ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(String.format("$%.2f %s", item.cost, item.currency), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PackingTab(
    trip: com.lifeos.domain.model.Trip,
    packingLists: List<com.lifeos.domain.model.PackingList>,
    onAddList: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Overall progress - compact
        val totalItems = packingLists.sumOf { it.items.size }
        val packedItems = packingLists.sumOf { it.items.count { it.packed } }
        val progress = if (totalItems > 0) packedItems.toFloat() / totalItems else 0f

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Packing Progress", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text("$packedItems / $totalItems", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(4.dp))
                Text("${(progress * 100).toInt()}% complete", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Packing lists - compact cards
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(packingLists, key = { it.id }) { list ->
                PackingListCard(list = list)
            }
        }

        if (packingLists.isEmpty()) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Backpack, contentDescription = "", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No packing lists yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onAddList) {
                        Text("Create List")
                    }
                }
            }
        }
    }
}

@Composable
fun PackingListCard(list: com.lifeos.domain.model.PackingList) {
    val packed = list.items.count { it.packed }
    val total = list.items.size
    val progress = if (total > 0) packed.toFloat() / total else 0f

    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Main compact row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(list.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text("$packed / $total", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                LinearProgressIndicator(progress = progress, modifier = Modifier.width(80.dp))
            }

            if (expanded && list.items.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    list.items.groupBy { it.category }.toList().sortedBy { it.first.ordinal }.forEach { (category, items) ->
                        PackingCategoryRow(category = category, items = items)
                    }
                }
            }

            // Expand indicator at bottom
            if (list.items.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun PackingCategoryRow(category: com.lifeos.domain.model.PackingCategory, items: List<com.lifeos.domain.model.PackingItem>) {
    val packed = items.count { it.packed }
    val total = items.size

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("${category.icon} ${category.displayName} ($packed/$total)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        Row {
            items.forEach { item ->
                androidx.compose.material3.Checkbox(
                    checked = item.packed,
                    onCheckedChange = { /* Toggle */ },
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
        }
    }
}

@Composable
fun ExpensesTab(
    trip: com.lifeos.domain.model.Trip,
    expenses: List<com.lifeos.domain.model.Expense>,
    onAddExpense: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Summary - compact
        val total: Float = expenses.map { it.amount }.sum()
        val byCategory: List<Pair<com.lifeos.domain.model.ExpenseCategory, Float>> =
            expenses.groupBy { it.category }
                .map { entry -> entry.key to entry.value.map { it.amount }.sum() }
                .sortedByDescending { entry -> entry.second }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Expenses", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        String.format("$%.2f", total),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(byCategory) { entry ->
                        val category = entry.first
                        val amount: Float = entry.second
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${category.icon} ${category.displayName}", style = MaterialTheme.typography.bodySmall)
                            Text(String.format("$%.2f", amount), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // Expense list
        Text("All Expenses", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(expenses.sortedByDescending { it.date }, key = { it.id }) { expense ->
                ExpenseCard(expense = expense)
            }
        }

        if (expenses.isEmpty()) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AttachMoney, contentDescription = "", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No expenses yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onAddExpense) {
                        Text("Add Expense")
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseCard(expense: com.lifeos.domain.model.Expense) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(expense.category.icon, fontSize = 20.sp)
                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    // Line 1: Title + Amount
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(expense.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        Text(
                            String.format("$%.2f", expense.amount),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    // Line 2: Category + Date
                    Row {
                        Text(expense.category.displayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            expense.date.atZone(java.time.ZoneId.systemDefault()).format(java.time.format.DateTimeFormatter.ofPattern("MMM d")),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Expand indicator
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (!expense.notes.isNullOrBlank()) {
                    Text(
                        expense.notes ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (!expense.receiptPath.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Receipt attached", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun DocumentsTab(
    trip: com.lifeos.domain.model.Trip,
    documents: List<com.lifeos.domain.model.TravelDocument>,
    onAddDocument: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Documents", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(documents, key = { it.id }) { doc ->
                DocumentCard(doc = doc)
            }
        }

        if (documents.isEmpty()) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Description, contentDescription = "", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No documents yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onAddDocument) {
                        Text("Add Document")
                    }
                }
            }
        }
    }
}

@Composable
fun DocumentCard(doc: com.lifeos.domain.model.TravelDocument) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(doc.type.icon, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(doc.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    "${doc.type.displayName} • Expires: ${doc.expiryDate?.format(java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy")) ?: "No expiry"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (doc.expiryDate != null && doc.expiryDate!! < java.time.LocalDate.now().plusDays(30)) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Expiring soon",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun CreateTripDialog(onDismiss: () -> Unit, onConfirm: (String, String, java.time.LocalDate, java.time.LocalDate) -> Unit) {
    var name by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(java.time.LocalDate.now()) }
    var endDate by remember { mutableStateOf(java.time.LocalDate.now().plusDays(7)) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Trip") },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp)) {
                androidx.compose.material3.TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Trip Name *") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.TextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("Destination *") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    androidx.compose.material3.TextField(
                        value = startDate.toString(),
                        onValueChange = { startDate = java.time.LocalDate.parse(it) },
                        label = { Text("Start Date") },
                        modifier = Modifier.weight(1f)
                    )
                    androidx.compose.material3.TextField(
                        value = endDate.toString(),
                        onValueChange = { endDate = java.time.LocalDate.parse(it) },
                        label = { Text("End Date") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.Button(onClick = { onConfirm(name, destination, startDate, endDate) }) {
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

// Extension for TripStatus
@Composable
fun com.lifeos.domain.model.TripStatus.statusColor(): Color = when (this) {
    com.lifeos.domain.model.TripStatus.PLANNING -> MaterialTheme.colorScheme.outline
    com.lifeos.domain.model.TripStatus.BOOKED -> MaterialTheme.colorScheme.primary
    com.lifeos.domain.model.TripStatus.IN_PROGRESS -> MaterialTheme.colorScheme.tertiary
    com.lifeos.domain.model.TripStatus.COMPLETED -> MaterialTheme.colorScheme.secondary
    com.lifeos.domain.model.TripStatus.CANCELLED -> MaterialTheme.colorScheme.error
}

fun com.lifeos.domain.model.TripStatus.label(): String = when (this) {
    com.lifeos.domain.model.TripStatus.PLANNING -> "Planning"
    com.lifeos.domain.model.TripStatus.BOOKED -> "Booked"
    com.lifeos.domain.model.TripStatus.IN_PROGRESS -> "In Progress"
    com.lifeos.domain.model.TripStatus.COMPLETED -> "Completed"
    com.lifeos.domain.model.TripStatus.CANCELLED -> "Cancelled"
}