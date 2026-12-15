package com.lifeos.feature.social.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.domain.model.RelationshipTier
import com.lifeos.feature.social.viewmodel.SocialViewModel
import com.lifeos.feature.social.viewmodel.SocialViewModel.UiEvent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// @AndroidEntryPoint removed - not valid on @Composable functions
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialScreen(viewModel: SocialViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val insights by viewModel.insights.collectAsStateWithLifecycle()
    val upcomingDates by viewModel.upcomingDates.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filterTier by viewModel.filterTier.collectAsStateWithLifecycle()
    val selectedContactId by viewModel.selectedContactId.collectAsStateWithLifecycle()
    val interactionsForSelectedContact by viewModel.interactionsForSelectedContact.collectAsStateWithLifecycle()

    var showFilterMenu by remember { mutableStateOf(false) }
    var showCreateContact by remember { mutableStateOf(false) }
    var showContactDetail by remember { mutableStateOf(false) }

    // Permission handling for READ_CONTACTS
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            viewModel.onEvent(UiEvent.SyncContacts)
        }
    }

    val filteredContacts = remember { viewModel.getFilteredContacts() }

    // Check if we have permission when contacts are empty
    LaunchedEffect(contacts.isEmpty()) {
        if (contacts.isEmpty() && ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            viewModel.onEvent(UiEvent.SyncContacts)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (selectedContactId != null) {
                        Text("Contact Detail", fontWeight = FontWeight.Bold)
                    } else {
                        Text("Social", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    if (selectedContactId != null) {
                        IconButton(onClick = { viewModel.onEvent(UiEvent.SelectContact(null)) }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    if (selectedContactId == null) {
                        IconButton(onClick = { showFilterMenu = true }) {
                            Icon(Icons.Default.FilterList, contentDescription = "Filter")
                        }
                        IconButton(onClick = {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                                viewModel.onEvent(UiEvent.SyncContacts)
                            } else {
                                permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                            }
                        }) {
                            Icon(Icons.Default.Sync, contentDescription = "Sync contacts")
                        }
                        IconButton(onClick = { showCreateContact = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add contact")
                        }
                    } else {
                        IconButton(onClick = {
                            val contact = viewModel.getSelectedContact()
                            contact?.let { c ->
                                viewModel.onEvent(UiEvent.ToggleFavorite(c.id))
                            }
                        }) {
                            val contact = viewModel.getSelectedContact()
                            Icon(
                                if (contact?.favorite == true) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Toggle favorite",
                                tint = if (contact?.favorite == true) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = { /* Edit contact */ }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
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
            if (selectedContactId == null) {
                ContactListScreen(
                    contacts = filteredContacts,
                    favorites = favorites,
                    insights = insights,
                    upcomingDates = upcomingDates,
                    searchQuery = searchQuery,
                    filterTier = filterTier,
                    onSearchChange = { viewModel.onEvent(UiEvent.SearchContacts(it)) },
                    onFilterClick = { showFilterMenu = true },
                    onContactClick = { viewModel.onEvent(UiEvent.SelectContact(it)) },
                    onCreateContact = { showCreateContact = true }
                )
            } else {
                viewModel.getSelectedContact()?.let { contact ->
                    ContactDetailScreen(
                        contact = contact,
                        interactions = interactionsForSelectedContact,
                        onBack = { viewModel.onEvent(UiEvent.SelectContact(null)) }
                    )
                } ?: Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Contact not found", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Filter dropdown
        DropdownMenu(
            expanded = showFilterMenu,
            onDismissRequest = { showFilterMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text("All Tiers") },
                onClick = {
                    viewModel.onEvent(UiEvent.FilterByTier(null))
                    showFilterMenu = false
                }
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            RelationshipTier.values().forEach { tier ->
                DropdownMenuItem(
                    text = {
                        Row {
                            Text(tier.icon + " " + tier.label)
                        }
                    },
                    onClick = {
                        viewModel.onEvent(UiEvent.FilterByTier(tier))
                        showFilterMenu = false
                    }
                )
            }
        }

        // Create contact dialog
        if (showCreateContact) {
            CreateContactDialog(onDismiss = { showCreateContact = false }) { name, email, phone ->
                val contact = com.lifeos.domain.model.Contact(
                    displayName = name,
                    emails = if (email.isNotBlank()) listOf(com.lifeos.domain.model.ContactEmail(email)) else emptyList(),
                    phones = if (phone.isNotBlank()) listOf(com.lifeos.domain.model.ContactPhone(phone)) else emptyList()
                )
                viewModel.onEvent(UiEvent.CreateContact(contact))
                showCreateContact = false
            }
        }
    }
}

@Composable
fun ContactListScreen(
    contacts: List<com.lifeos.domain.model.Contact>,
    favorites: List<com.lifeos.domain.model.Contact>,
    insights: List<com.lifeos.domain.model.SocialInsight>,
    upcomingDates: List<com.lifeos.domain.model.SpecialDate>,
    searchQuery: String,
    filterTier: com.lifeos.domain.model.RelationshipTier?,
    onSearchChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onContactClick: (String) -> Unit,
    onCreateContact: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Search bar
        androidx.compose.material3.TextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            label = { Text("Search contacts") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = {
                if (filterTier != null) {
                    IconButton(onClick = { onFilterClick() }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter active", tint = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    IconButton(onClick = { onFilterClick() }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Insights section
        if (insights.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row {
                        Text("💡 Insights", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn {
                        items(insights.take(3)) { insight ->
                            InsightCard(insight = insight)
                        }
                    }
                }
            }
        }

        // Upcoming dates
        if (upcomingDates.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row {
                        Text("🎂 Upcoming Dates", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn {
                        items(upcomingDates.take(5)) { date ->
                            UpcomingDateCard(date = date)
                        }
                    }
                }
            }
        }

        // Favorites
        if (favorites.isNotEmpty()) {
            Text("⭐ Favorites", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(120.dp)
            ) {
                items(favorites) { contact ->
                    FavoriteContactChip(contact = contact, onClick = { onContactClick(contact.id) })
                }
            }
        }

        // All contacts
        Text("👥 All Contacts", fontWeight = FontWeight.Bold, fontSize = 18.sp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(contacts) { contact ->
                ContactCard(
                    contact = contact,
                    onClick = { onContactClick(contact.id) }
                )
            }
        }

        if (contacts.isEmpty()) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Person, contentDescription = "", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(64.dp))
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                    Text("No contacts found", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Sync your contacts or add manually", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onCreateContact) {
                        Text("Add Contact")
                    }
                }
            }
        }
    }
}

@Composable
fun ContactCard(
    contact: com.lifeos.domain.model.Contact,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.size(48.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    contact.displayName.firstOrNull()?.uppercase() ?: "?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(contact.displayName, fontWeight = FontWeight.Medium)
                    if (contact.favorite) {
                        Icon(Icons.Default.Favorite, contentDescription = "", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    }
                }

                // Primary info
                contact.emails.firstOrNull()?.let { email ->
                    Text(email.address, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                contact.phones.firstOrNull()?.let { phone ->
                    Text(phone.number, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                // Relationship
                contact.relationship?.let { rel ->
                    Text("${rel.icon} ${rel.displayName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }

                // Strength indicator
                if (contact.strengthScore > 0) {
                    StrengthBar(score = contact.strengthScore)
                }
            }
        }
    }
}

@Composable
fun FavoriteContactChip(
    contact: com.lifeos.domain.model.Contact,
    onClick: () -> Unit
) {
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
                    .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    contact.displayName.firstOrNull()?.uppercase() ?: "?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            Text(contact.displayName.split(" ").first(), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun InsightCard(insight: com.lifeos.domain.model.SocialInsight) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(insight.priority.icon, fontSize = 16.sp)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(insight.title, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(insight.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun UpcomingDateCard(date: com.lifeos.domain.model.SpecialDate) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(date.type.icon, fontSize = 16.sp)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("${date.type.displayName}: ${date.title ?: "Event"}", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(date.date.format(java.time.format.DateTimeFormatter.ofPattern("MMM d")), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun StrengthBar(score: Int) {
    val color = when {
        score >= 90 -> MaterialTheme.colorScheme.tertiary
        score >= 70 -> MaterialTheme.colorScheme.primary
        score >= 50 -> MaterialTheme.colorScheme.secondary
        score >= 30 -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.error
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        (1..5).forEach { i ->
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .background(
                        if (i * 20 <= score) color else MaterialTheme.colorScheme.surfaceContainerHighest,
                        RoundedCornerShape(2.dp)
                    )
            )
        }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
        Text("$score", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ContactDetailScreen(
    contact: com.lifeos.domain.model.Contact,
    interactions: List<com.lifeos.domain.model.Interaction>,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Contact header
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.size(80.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(40.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            contact.displayName.firstOrNull()?.uppercase() ?: "?",
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(contact.displayName, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        contact.relationship?.let { rel ->
                            Text("${rel.icon} ${rel.displayName}", color = MaterialTheme.colorScheme.primary)
                        }
                        StrengthBar(score = contact.strengthScore)
                    }
                }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                // Contact details
                contact.emails.forEach { email ->
                    DetailRow(label = email.type.name, value = email.address, icon = Icons.Default.Email)
                }
                contact.phones.forEach { phone ->
                    DetailRow(label = phone.type.name, value = phone.number, icon = Icons.Default.Phone)
                }
                contact.birthday?.let { bday ->
                    DetailRow(label = "Birthday", value = bday.format(java.time.format.DateTimeFormatter.ofPattern("MMM d")), icon = Icons.Default.Cake)
                }
                contact.anniversary?.let { ann ->
                    DetailRow(label = "Anniversary", value = ann.format(java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy")), icon = Icons.Default.Favorite)
                }
            }
        }

        // Interactions
        Text("Recent Interactions", fontWeight = FontWeight.Bold, fontSize = 18.sp)

        LazyColumn {
            items(interactions.take(20)) { interaction ->
                InteractionCard(interaction = interaction)
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = "", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun InteractionCard(interaction: com.lifeos.domain.model.Interaction) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(interaction.type.icon, fontSize = 24.sp)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row {
                    Text(interaction.type.displayName, fontWeight = FontWeight.Medium)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                    Text(interaction.mood.icon, fontSize = 12.sp)
                }
                Text(interaction.date.toString(), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                interaction.notes?.let { notes ->
                    Text(notes, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun CreateContactDialog(onDismiss: () -> Unit, onConfirm: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Contact") },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp)) {
                androidx.compose.material3.TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name *") },
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.TextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.TextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.Button(onClick = { onConfirm(name, email, phone) }) {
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

// Extension for direction icon
val com.lifeos.domain.model.InteractionDirection.icon: String
    get() = when (this) {
        com.lifeos.domain.model.InteractionDirection.INCOMING -> "📥"
        com.lifeos.domain.model.InteractionDirection.OUTGOING -> "📤"
        com.lifeos.domain.model.InteractionDirection.MUTUAL -> "🔄"
    }