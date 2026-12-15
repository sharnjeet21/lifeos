package com.lifeos.feature.ai.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.domain.model.AIChatMessage
import com.lifeos.domain.model.ChatRole
import com.lifeos.feature.ai.viewmodel.AIChatViewModel
import com.lifeos.feature.ai.viewmodel.AIChatViewModel.UiEvent
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Legacy error sentinel persisted by old app versions; never render as a bubble. */
private const val LEGACY_ERROR_SENTINEL = "Error generating response"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIChatScreen(viewModel: AIChatViewModel = hiltViewModel()) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val isProcessing by viewModel.isProcessing.collectAsStateWithLifecycle()
    val isStreaming by viewModel.isStreaming.collectAsStateWithLifecycle()
    // Ephemeral error from the ViewModel (never persisted to the message list).
    val error by viewModel.error.collectAsState(initial = null)

    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Show any ViewModel error as an ephemeral snackbar (not a chat bubble).
    LaunchedEffect(error) {
        val message = error ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message = message)
    }

    // Scroll to bottom when new messages arrive, content changes, or during streaming
    LaunchedEffect(messages.size, isProcessing, isStreaming, messages.lastOrNull()?.content?.length) {
        listState.animateScrollToItem(listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0)
    }

    // Defensive filter: legacy installs may have persisted an assistant message
    // whose content is exactly the old error sentinel. Never render it as a bubble.
    val visibleMessages = remember(messages) {
        messages.filterNot { it.role == ChatRole.ASSISTANT && it.content == LEGACY_ERROR_SENTINEL }
    }

    // Dynamic color theming: root background uses MaterialTheme.colorScheme.background
    // instead of a plain white background.
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "AI Chat",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                actions = {
                    IconButton(onClick = { viewModel.onEvent(UiEvent.NewSession) }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "New chat"
                        )
                    }
                }
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                state = listState
            ) {
                itemsIndexed(
                    visibleMessages,
                    key = { index, message -> "${index}_${message.timestamp}" }
                ) { index, message ->
                    // Smooth slide/fade-in animation for every message bubble.
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(animationSpec = tween(400)) +
                            slideInVertically(initialOffsetY = { 12 }, animationSpec = tween(400)),
                        exit = fadeOut(animationSpec = tween(250)) +
                            slideOutVertically(targetOffsetY = { 12 }, animationSpec = tween(250))
                    ) {
                        MessageRow(
                            message = message,
                            isStreaming = isStreaming && index == visibleMessages.lastIndex && message.role == ChatRole.ASSISTANT
                        )
                    }
                }
                // Show ThinkingIndicator only when processing but not yet streaming (initial delay)
                if (isProcessing && !isStreaming) {
                    item {
                        ThinkingIndicator()
                    }
                }
            }

            // Input row: a single OutlinedTextField + ONE clear send button at the end,
            // spaced by a fixed 8dp gap with no overlap.
            // imePadding() moves this row up when the keyboard (IME) opens.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Type a message...") },
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        disabledBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )

                // Single pill-shaped send button (Icon + text), primary colored.
                Button(
                    onClick = {
                        if (input.isNotBlank()) {
                            // New send dismisses any ephemeral error currently shown.
                            snackbarHostState.currentSnackbarData?.dismiss()
                            viewModel.onEvent(UiEvent.SendMessage(input))
                            input = ""
                        }
                    },
                    enabled = input.isNotBlank() && !isProcessing,
                    shape = RoundedCornerShape(28.dp),
                    contentPadding = ButtonDefaults.TextButtonContentPadding,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.onSurfaceVariant
                            .copy(alpha = 0.3f),
                        disabledContentColor = MaterialTheme.colorScheme.onSurface
                            .copy(alpha = 0.3f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Send",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/**
 * A single chat message bubble.
 *
 * User messages are right-aligned, colored with primaryContainer.
 * AI messages are left-aligned, colored with surfaceVariant.
 * Both have rounded corners (16dp) and subtle elevation for depth.
 */
@Composable
private fun MessageRow(message: AIChatMessage, isStreaming: Boolean = false) {
    val isUser = message.role == ChatRole.USER
    val containerColor =
        if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant

    // Blinking cursor animation for streaming messages
    val cursorAlpha by animateFloatAsState(
        targetValue = if (isStreaming) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(530),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(if (isUser) 0.82f else 0.92f),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isUser) "You" else "LifeOS AI",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                    Text(
                        text = formatTimestamp(message.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // Blinking cursor for streaming assistant messages
                    if (isStreaming && !isUser) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(20.dp)
                                .alpha(cursorAlpha)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }
    }
}

private fun formatTimestamp(timestamp: Instant): String {
    return DateTimeFormatter.ofPattern("HH:mm")
        .withZone(ZoneId.systemDefault())
        .format(timestamp)
}

/**
 * Subtle shimmer/pulse "Thinking..." indicator shown while the AI is processing.
 * Replaces the previous plain static text.
 */
@Composable
private fun ThinkingIndicator() {
    // Looping pulse opacity for a gentle "breathing" effect.
    val pulse by animateFloatAsState(
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, delayMillis = 100),
            repeatMode = RepeatMode.Reverse
        )
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .alpha(pulse),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar chip: container color with a pulsing inner dot.
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = "Thinking",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // Animated typing dots: pulse sequentially.
            ThinkingDots()
        }
    }
}

/** Three dots that pulse one after another to convey activity. */
@Composable
private fun ThinkingDots() {
    val dot1 by animateFloatAsState(
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(450), repeatMode = RepeatMode.Reverse)
    )
    val dot2 by animateFloatAsState(
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(450, delayMillis = 150),
            repeatMode = RepeatMode.Reverse
        )
    )
    val dot3 by animateFloatAsState(
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(450, delayMillis = 300),
            repeatMode = RepeatMode.Reverse
        )
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        ThinkingDot(alpha = dot1)
        ThinkingDot(alpha = dot2)
        ThinkingDot(alpha = dot3)
    }
}

@Composable
private fun ThinkingDot(alpha: Float) {
    Box(
        modifier = Modifier
            .size(4.dp)
            .background(MaterialTheme.colorScheme.primary)
            .alpha(alpha)
    )
    Spacer(modifier = Modifier.width(3.dp))
}