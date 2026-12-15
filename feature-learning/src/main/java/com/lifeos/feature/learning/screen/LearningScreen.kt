package com.lifeos.feature.learning.screen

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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.domain.model.CardDifficulty
import com.lifeos.domain.model.Rating
import com.lifeos.feature.learning.viewmodel.LearningViewModel
import com.lifeos.feature.learning.viewmodel.LearningViewModel.UiEvent
import kotlinx.coroutines.launch

// @AndroidEntryPoint removed - not valid on @Composable functions
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningScreen(viewModel: LearningViewModel = hiltViewModel()) {
    val selectedDeckId by viewModel.selectedDeckId.collectAsStateWithLifecycle()
    val currentCard by viewModel.currentCard.collectAsStateWithLifecycle()
    val showAnswer by viewModel.showAnswer.collectAsStateWithLifecycle()
    val sessionActive by viewModel.sessionActive.collectAsStateWithLifecycle()
    val decks by viewModel.decks.collectAsStateWithLifecycle()
    val dueCounts by viewModel.dueCounts.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()

    var showDeckSelector by remember { mutableStateOf(false) }
    var showAnswerState by remember { mutableStateOf(false) }
    var showCreateDeck by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = selectedDeckId?.let { deckId -> decks.find { deck -> deck.id == deckId }?.name } ?: "Learning",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (selectedDeckId != null) {
                        IconButton(onClick = { viewModel.onEvent(UiEvent.SelectDeck(null)) }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back to decks")
                        }
                    }
                },
                actions = {
                    if (selectedDeckId == null) {
                        IconButton(onClick = { showCreateDeck = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Create deck")
                        }
                        IconButton(onClick = { /* Show settings */ }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    } else {
                        IconButton(onClick = { viewModel.onEvent(UiEvent.ShowAnswer) }) {
                            Icon(Icons.Default.Help, contentDescription = "Show answer")
                        }
                        IconButton(onClick = { /* Show deck options */ }) {
                            Icon(Icons.Default.Edit, contentDescription = "Deck options")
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
            if (selectedDeckId == null) {
                DeckListScreen(
                    decks = decks,
                    dueCounts = dueCounts,
                    stats = stats,
                    onDeckClick = { deckId -> viewModel.onEvent(UiEvent.SelectDeck(deckId)) },
                    onCreateDeck = { showCreateDeck = true }
                )
            } else if (sessionActive) {
                currentCard?.let { card ->
                    ReviewSessionScreen(
                        currentCard = card,
                        showAnswer = showAnswer,
                        stats = stats,
                        onShowAnswer = { viewModel.onEvent(UiEvent.ShowAnswer) },
                        onRate = { rating, timeMs -> viewModel.onEvent(UiEvent.ReviewCard(card.id, rating, timeMs)) },
                        onEndSession = { viewModel.onEvent(UiEvent.EndSession) }
                    )
                } ?: androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Loading card...", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                decks.find { deck -> deck.id == selectedDeckId }?.let { deck ->
                    DeckDetailScreen(
                        deck = deck,
                        stats = stats,
                        onStartSession = { viewModel.onEvent(UiEvent.StartSession(selectedDeckId!!)) },
                        onAddCard = { /* Show add card dialog */ }
                    )
                } ?: androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Deck not found", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (showCreateDeck) {
            CreateDeckDialog(onDismiss = { showCreateDeck = false }) { name, description ->
                val deck = com.lifeos.domain.model.Deck(name = name, description = description)
                viewModel.onEvent(UiEvent.CreateDeck(deck))
                showCreateDeck = false
            }
        }
    }
}

@Composable
fun DeckListScreen(
    decks: List<com.lifeos.domain.model.Deck>,
    dueCounts: Map<String, Int>,
    stats: com.lifeos.feature.learning.engine.LearningEngine.LearningStats,
    onDeckClick: (String) -> Unit,
    onCreateDeck: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Stats header
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Today's Overview", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem("Due", stats.cardsDueToday.toString(), Icons.Default.Book)
                    StatItem("New", stats.newCardsToday.toString(), Icons.Default.LibraryBooks)
                    StatItem("Reviews", stats.totalReviews.toString(), Icons.Default.Refresh)
                    StatItem("Streak", "${stats.currentStreak} days", Icons.Default.Check)
                }
            }
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

        Text("Decks", fontWeight = FontWeight.Bold, fontSize = 18.sp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(decks) { deck ->
                DeckCard(
                    deck = deck,
                    dueCount = dueCounts[deck.id] ?: 0,
                    onClick = { onDeckClick(deck.id) }
                )
            }
        }

        if (decks.isEmpty()) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.LibraryBooks, contentDescription = "", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(64.dp))
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                    Text("No decks yet", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Create your first deck to start learning", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onCreateDeck) {
                        Text("Create Deck")
                    }
                }
            }
        }
    }
}

@Composable
fun DeckCard(
    deck: com.lifeos.domain.model.Deck,
    dueCount: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .background(Color(deck.color), RoundedCornerShape(12.dp))
            .padding(16.dp),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(deck.icon + " " + deck.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                if (deck.description.isNotBlank()) {
                    Text(deck.description, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f), maxLines = 1)
                }
                Text("${deck.cardCount} cards • ${dueCount} due", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
            }
            androidx.compose.material3.Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "",
                tint = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun StatItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = "", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun DeckDetailScreen(
    deck: com.lifeos.domain.model.Deck,
    stats: com.lifeos.feature.learning.engine.LearningEngine.LearningStats,
    onStartSession: () -> Unit,
    onAddCard: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Deck info card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row {
                    Text(deck.icon + " " + deck.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                if (deck.description.isNotBlank()) {
                    Text(deck.description, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                }
                Row(modifier = Modifier.padding(top = 16.dp)) {
                    StatItem("Total", deck.cardCount.toString(), Icons.Default.Book)
                    StatItem("Due", stats.cardsDueToday.toString(), Icons.Default.CalendarMonth)
                    StatItem("New", stats.newCardsToday.toString(), Icons.Default.Add)
                }
            }
        }

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            androidx.compose.material3.Button(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                onClick = onStartSession
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "")
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                Text("Start Session")
            }
            androidx.compose.material3.OutlinedButton(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                onClick = onAddCard
            ) {
                Text("Add Cards")
            }
        }

        // Recent cards preview
        Text("Recent Cards", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("Card list would appear here", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ReviewSessionScreen(
    currentCard: com.lifeos.domain.model.Flashcard?,
    showAnswer: Boolean,
    stats: com.lifeos.feature.learning.engine.LearningEngine.LearningStats,
    onShowAnswer: () -> Unit,
    onRate: (Rating, Long) -> Unit,
    onEndSession: () -> Unit
) {
    val startTime = remember { System.currentTimeMillis() }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Progress
        Text("Card ${stats.totalReviews + 1} of ${stats.cardsDueToday}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        // Card
        Card(
            modifier = Modifier.fillMaxWidth().height(300.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                if (!showAnswer) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(currentCard?.front ?: "Loading...", fontSize = 24.sp, textAlign = TextAlign.Center)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
                        androidx.compose.material3.Button(onClick = onShowAnswer) {
                            Text("Show Answer")
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(currentCard?.back ?: "", fontSize = 24.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
                        RatingButtons(onRate = { rating ->
                            val timeTaken = System.currentTimeMillis() - startTime
                            onRate(rating, timeTaken)
                        })
                    }
                }
            }
        }

        // End session
        androidx.compose.material3.TextButton(onClick = onEndSession) {
            Text("End Session")
        }
    }
}

@Composable
fun RatingButtons(onRate: (Rating) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RatingButton(Rating.AGAIN, onRate)
        RatingButton(Rating.HARD, onRate)
        RatingButton(Rating.GOOD, onRate)
        RatingButton(Rating.EASY, onRate)
    }
}

@Composable
fun RatingButton(rating: Rating, onRate: (Rating) -> Unit) {
    androidx.compose.material3.Button(
        modifier = Modifier.fillMaxWidth(),
        onClick = { onRate(rating) },
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = when (rating) {
                Rating.AGAIN -> MaterialTheme.colorScheme.errorContainer
                Rating.HARD -> MaterialTheme.colorScheme.secondaryContainer
                Rating.GOOD -> MaterialTheme.colorScheme.primaryContainer
                Rating.EASY -> MaterialTheme.colorScheme.tertiaryContainer
            }
        )
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(rating.icon, fontSize = 20.sp)
            Text(rating.label, fontSize = 10.sp)
        }
    }
}

@Composable
fun CreateDeckDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Deck") },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp)) {
                androidx.compose.material3.TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Deck Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.TextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.Button(onClick = { onConfirm(name, description) }) {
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