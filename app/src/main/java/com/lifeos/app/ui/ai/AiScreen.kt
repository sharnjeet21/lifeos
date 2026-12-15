package com.lifeos.app.ui.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.domain.model.AIChatMessage
import com.lifeos.domain.model.ChatRole
import com.lifeos.feature.ai.rag.RagEngine
import com.lifeos.ui.components.LifeOSCard
import com.lifeos.ui.theme.LifeOSTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.size

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiScreen(ragEngine: RagEngine) {
    var messageText by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val chatMessages = remember { mutableStateOf(
        listOf(
            AIChatMessage(
                sessionId = "default",
                role = ChatRole.ASSISTANT,
                content = "Hello! I'm your LifeOS assistant. I can help you with your schedule, health data, finances, and more. What would you like to know?",
                timestamp = java.time.Instant.now(),
                citations = emptyList(),
                modelUsed = "system",
                tokensUsed = null
            )
        )
    )}
    var isProcessing by remember { mutableStateOf(false) }
    var showQuickActions by remember { mutableStateOf(true) }

    LifeOSTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                TopAppBar(
                    title = { Text("AI Assistant", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    actions = {
                        IconButton(onClick = { showQuickActions = !showQuickActions }) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = "Quick Actions",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = {
                            ragEngine.newChatSession()
                            chatMessages.value = listOf(
                                AIChatMessage(
                                    sessionId = ragEngine.currentSessionId.value,
                                    role = ChatRole.ASSISTANT,
                                    content = "New chat started. How can I help you?",
                                    timestamp = java.time.Instant.now(),
                                    citations = emptyList(),
                                    modelUsed = "system",
                                    tokensUsed = null
                                )
                            )
                        }) {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = "New Chat",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )

                // Quick Actions
                if (showQuickActions) {
                    LifeOSCard(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Quick Actions", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))

                            LazyColumn(
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(listOf(
                                    QuickAction("Today's Schedule", "View your agenda", Icons.Filled.CalendarMonth, { sendQuickQuery("What's my schedule for today?", chatMessages, ragEngine, coroutineScope, { isProcessing = it }) }),
                                    QuickAction("Health Summary", "Check heart rate, steps & sleep", Icons.Filled.Favorite, { sendQuickQuery("Give me a health summary", chatMessages, ragEngine, coroutineScope, { isProcessing = it }) }),
                                    QuickAction("Finance Overview", "Spending & budget insights", Icons.Filled.AttachMoney, { sendQuickQuery("Show me my finance overview", chatMessages, ragEngine, coroutineScope, { isProcessing = it }) }),
                                    QuickAction("Fitness Plan", "Workout suggestions", Icons.Filled.FitnessCenter, { sendQuickQuery("Suggest a workout for today", chatMessages, ragEngine, coroutineScope, { isProcessing = it }) }),
                                    QuickAction("Productivity Tips", "Focus & time management", Icons.Filled.TrendingUp, { sendQuickQuery("Give me productivity tips for today", chatMessages, ragEngine, coroutineScope, { isProcessing = it }) }),
                                    QuickAction("Mental Wellness", "Stress & mood insights", Icons.Filled.Psychology, { sendQuickQuery("How can I improve my mental wellness today?", chatMessages, ragEngine, coroutineScope, { isProcessing = it }) })
                                )) { action ->
                                    QuickActionCard(action = action, onClick = action.onClick)
                                }
                            }
                        }
                    }
                }

                // Chat messages
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    reverseLayout = true,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)
                ) {
                    items(chatMessages.value.reversed()) { message ->
                        ChatBubble(message = message)
                    }

                    // Typing indicator
                    if (isProcessing) {
                        item {
                            ChatBubble(
                                message = AIChatMessage(
                                    sessionId = "default",
                                    role = ChatRole.ASSISTANT,
                                    content = "...",
                                    timestamp = java.time.Instant.now(),
                                    citations = emptyList(),
                                    modelUsed = "system",
                                    tokensUsed = null
                                ),
                                isTyping = true
                            )
                        }
                    }
                }

                // Input
                LifeOSCard(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { newText: String -> messageText = newText },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            enabled = !isProcessing,
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                if (messageText.isNotBlank() && !isProcessing) {
                                    val userMessage = messageText
                                    messageText = ""
                                    sendMessage(userMessage, chatMessages, ragEngine, coroutineScope, { isProcessing = it })
                                }
                            },
                            enabled = messageText.isNotBlank() && !isProcessing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = "Send")
                        }
                    }
                }
            }
        }
    }
}

private fun sendMessage(
    userMessage: String,
    chatMessages: androidx.compose.runtime.MutableState<List<AIChatMessage>>,
    ragEngine: RagEngine,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    setIsProcessing: (Boolean) -> Unit
) {
    val userMsg = AIChatMessage(
        sessionId = ragEngine.currentSessionId.value,
        role = ChatRole.USER,
        content = userMessage,
        timestamp = java.time.Instant.now(),
        citations = emptyList(),
        modelUsed = "user",
        tokensUsed = null
    )
    chatMessages.value = chatMessages.value + userMsg
    setIsProcessing(true)

    coroutineScope.launch {
        val response = ragEngine.sendMessage(userMessage)
        delay(100) // Small delay for UI

        val fallbackResponse = com.lifeos.domain.model.AIResponse(
            content = "I'm sorry, I couldn't process that request. Please try again.",
            citations = emptyList(),
            modelUsed = "error",
            tokensUsed = 0,
            latencyMs = 0
        )
        val aiResponse = response.getOrElse { fallbackResponse }

        val assistantMsg = AIChatMessage(
            sessionId = ragEngine.currentSessionId.value,
            role = ChatRole.ASSISTANT,
            content = aiResponse.content,
            timestamp = java.time.Instant.now(),
            citations = aiResponse.citations,
            modelUsed = aiResponse.modelUsed,
            tokensUsed = aiResponse.tokensUsed
        )
        chatMessages.value = chatMessages.value + assistantMsg
        setIsProcessing(false)
    }
}

private fun sendQuickQuery(
    query: String,
    chatMessages: androidx.compose.runtime.MutableState<List<AIChatMessage>>,
    ragEngine: RagEngine,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    setIsProcessing: (Boolean) -> Unit
) {
    val userMsg = AIChatMessage(
        sessionId = ragEngine.currentSessionId.value,
        role = ChatRole.USER,
        content = query,
        timestamp = java.time.Instant.now(),
        citations = emptyList(),
        modelUsed = "user",
        tokensUsed = null
    )
    chatMessages.value = chatMessages.value + userMsg
    setIsProcessing(true)

    coroutineScope.launch {
        val response = ragEngine.sendMessage(query)
        delay(100)

        val fallbackResponse = com.lifeos.domain.model.AIResponse(
            content = "I'm sorry, I couldn't process that request. Please try again.",
            citations = emptyList(),
            modelUsed = "error",
            tokensUsed = 0,
            latencyMs = 0
        )
        val aiResponse = response.getOrElse { fallbackResponse }

        val assistantMsg = AIChatMessage(
            sessionId = ragEngine.currentSessionId.value,
            role = ChatRole.ASSISTANT,
            content = aiResponse.content,
            timestamp = java.time.Instant.now(),
            citations = aiResponse.citations,
            modelUsed = aiResponse.modelUsed,
            tokensUsed = aiResponse.tokensUsed
        )
        chatMessages.value = chatMessages.value + assistantMsg
        setIsProcessing(false)
    }
}

@Composable
fun QuickActionCard(
    action: QuickAction,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    action.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column {
                Text(action.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(action.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

data class QuickAction(
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val onClick: () -> Unit
)

@Composable
fun ChatBubble(
    message: AIChatMessage,
    isTyping: Boolean = false
) {
    val isUser = message.role == ChatRole.USER

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp).widthIn(max = 280.dp)) {
                if (!isUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.SmartToy,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                if (isTyping) {
                    TypingIndicator()
                } else {
                    Text(
                        message.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun TypingIndicator() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val scale = animateFloatAsState(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, index * 150),
                    repeatMode = RepeatMode.Reverse
                )
            ).value

            Box(
                modifier = Modifier
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .size(8.dp)
                    .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
            )
        }
    }
}