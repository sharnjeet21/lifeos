@file:OptIn(ExperimentalMaterial3Api::class)

package com.lifeos.feature.voice.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lifeos.domain.model.VoiceSessionState
import com.lifeos.ui.theme.LifeOSTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

@Composable
fun VoiceScreen(
    viewModel: VoiceViewModel = viewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val hasRecordPermission = remember { mutableStateOf(false) }

    // Initialize the engine and load history on first composition
    LaunchedEffect(Unit) {
        viewModel.initialize()
        viewModel.onEvent(VoiceViewModel.VoiceUiEvent.LoadHistory)
    }

    // Check microphone permission on first composition
    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        hasRecordPermission.value = granted
    }

    // Collect one-time events (navigation, toasts, errors)
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is VoiceViewModel.VoiceEvent.Navigate -> onNavigate(event.route)
                is VoiceViewModel.VoiceEvent.ShowToast -> showToast(context, event.message)
                is VoiceViewModel.VoiceEvent.ShowError -> showToast(context, event.message, true)
                else -> Unit
            }
        }
    }

    // Show permission rationale / request if needed
    if (!hasRecordPermission.value) {
        PermissionRequiredScreen(onRequestPermission = {
            // This will trigger system permission dialog
            // In a real app you'd use rememberLauncherForActivityResult
            hasRecordPermission.value = ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        })
        return
    }

    LifeOSTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top
            ) {
                // Top App Bar
                TopAppBar(
                    title = { Text("Voice Assistant", fontWeight = FontWeight.Medium) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    actions = {
                        IconButton(onClick = { viewModel.onEvent(VoiceViewModel.VoiceUiEvent.OpenSettings) }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                        IconButton(onClick = { viewModel.onEvent(VoiceViewModel.VoiceUiEvent.OpenHistory) }) {
                            Icon(Icons.Default.History, contentDescription = "History")
                        }
                    }
                )

                // Main Content
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        // Waveform Visualization
                        VoiceWaveformView(
                            sessionState = uiState.sessionState,
                            transcript = uiState.currentTranscript,
                            modifier = Modifier.size(280.dp)
                        )

                        // Status Text
                        Text(
                            text = getStatusText(uiState.sessionState, uiState.currentTranscript),
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        // Main Action Button
                        VoiceActionButton(
                            sessionState = uiState.sessionState,
                            isLoading = uiState.isLoading,
                            onClick = {
                                when (uiState.sessionState) {
                                    VoiceSessionState.IDLE -> viewModel.onEvent(VoiceViewModel.VoiceUiEvent.StartListening)
                                    VoiceSessionState.LISTENING -> viewModel.onEvent(VoiceViewModel.VoiceUiEvent.StopListening)
                                    else -> Unit
                                }
                            }
                        )

                        // Quick Actions
                        if (uiState.sessionState == VoiceSessionState.IDLE) {
                            QuickActionsRow(onRecordNote = { viewModel.onEvent(VoiceViewModel.VoiceUiEvent.RecordVoiceNote) })
                        }

                        // Transcript Display
                        if (uiState.currentTranscript.isNotBlank()) {
                            TranscriptCard(transcript = uiState.currentTranscript)
                        }

                        // Help Text
                        HelpCard()
                    }
                }
            }
        }
    }
}

@Composable
fun VoiceWaveformView(
    sessionState: VoiceSessionState,
    transcript: String,
    modifier: Modifier = Modifier
) {
    val waveformData = remember { mutableStateListOf<Float>() }

    // Generate waveform based on state
    LaunchedEffect(sessionState, transcript) {
        while (true) {
            when (sessionState) {
                VoiceSessionState.LISTENING -> {
                    val newData = (0..40).map {
                        ((Math.sin(System.currentTimeMillis() / 100.0 + it * 0.5) * 0.5 + 0.5) * 0.8 + 0.2).toFloat()
                    }
                    waveformData.clear()
                    waveformData.addAll(newData)
                    delay(50)
                }
                VoiceSessionState.PROCESSING -> {
                    val newData = (0..40).map {
                        ((Math.sin(System.currentTimeMillis() / 200.0 + it * 0.3) * 0.3 + 0.5) * 0.5 + 0.3).toFloat()
                    }
                    waveformData.clear()
                    waveformData.addAll(newData)
                    delay(80)
                }
                VoiceSessionState.SPEAKING -> {
                    val newData = (0..40).map {
                        ((Math.sin(System.currentTimeMillis() / 80.0 + it * 0.7) * 0.6 + 0.4) * 0.7 + 0.2).toFloat()
                    }
                    waveformData.clear()
                    waveformData.addAll(newData)
                    delay(40)
                }
                else -> {
                    waveformData.clear()
                    waveformData.addAll((0..40).map { (0.1 + Math.random() * 0.1).toFloat() })
                    delay(200)
                }
            }
        }
    }

    val backgroundColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val circleColor = when (sessionState) {
        VoiceSessionState.LISTENING -> MaterialTheme.colorScheme.primary
        VoiceSessionState.PROCESSING -> MaterialTheme.colorScheme.secondary
        VoiceSessionState.SPEAKING -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    }
    val barColor = when (sessionState) {
        VoiceSessionState.LISTENING -> MaterialTheme.colorScheme.onPrimary
        VoiceSessionState.PROCESSING -> MaterialTheme.colorScheme.onSecondary
        VoiceSessionState.SPEAKING -> MaterialTheme.colorScheme.onTertiary
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(140.dp))
            .background(backgroundColor)
    ) {
        if (waveformData.isEmpty()) return@Canvas

        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val radius = min(size.width, size.height) / 2f - 20
        val barWidth = (radius * 2) / waveformData.size.toFloat()

        // Draw center circle (pulsing)
        val pulseRadius = when (sessionState) {
            VoiceSessionState.LISTENING -> 40f + (Math.sin(System.currentTimeMillis() / 200.0) * 8).toFloat()
            VoiceSessionState.PROCESSING -> 35f + (Math.sin(System.currentTimeMillis() / 300.0) * 5).toFloat()
            VoiceSessionState.SPEAKING -> 42f + (Math.sin(System.currentTimeMillis() / 150.0) * 10).toFloat()
            else -> 30f
        }

        drawCircle(
            color = circleColor,
            radius = pulseRadius,
            center = Offset(centerX, centerY)
        )

        // Draw waveform bars
        waveformData.forEachIndexed { index, amplitude ->
            val angle = (index * 360f / waveformData.size) * Math.PI / 180
            val barHeight = radius * amplitude
            val startX = centerX + (radius - barHeight) * Math.cos(angle)
            val startY = centerY + (radius - barHeight) * Math.sin(angle)
            val endX = centerX + radius * Math.cos(angle)
            val endY = centerY + radius * Math.sin(angle)

            drawLine(
                color = barColor,
                start = Offset(startX.toFloat(), startY.toFloat()),
                end = Offset(endX.toFloat(), endY.toFloat()),
                strokeWidth = barWidth * 0.8f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun VoiceActionButton(
    sessionState: VoiceSessionState,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (sessionState) {
        VoiceSessionState.IDLE -> Icons.Default.Mic
        VoiceSessionState.LISTENING -> Icons.Default.Stop
        VoiceSessionState.PROCESSING -> Icons.Default.Send
        VoiceSessionState.SPEAKING -> Icons.Default.VolumeUp
        else -> Icons.Default.Mic
    }
    val label = when (sessionState) {
        VoiceSessionState.IDLE -> "Tap to Speak"
        VoiceSessionState.LISTENING -> "Listening..."
        VoiceSessionState.PROCESSING -> "Processing..."
        VoiceSessionState.SPEAKING -> "Speaking..."
        else -> "Error"
    }
    val backgroundColor = when (sessionState) {
        VoiceSessionState.IDLE -> MaterialTheme.colorScheme.primary
        VoiceSessionState.LISTENING -> MaterialTheme.colorScheme.error
        VoiceSessionState.PROCESSING -> MaterialTheme.colorScheme.secondary
        VoiceSessionState.SPEAKING -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = when (sessionState) {
        VoiceSessionState.IDLE -> MaterialTheme.colorScheme.onPrimary
        VoiceSessionState.LISTENING -> MaterialTheme.colorScheme.onError
        VoiceSessionState.PROCESSING -> MaterialTheme.colorScheme.onSecondary
        VoiceSessionState.SPEAKING -> MaterialTheme.colorScheme.onTertiary
        else -> MaterialTheme.colorScheme.onErrorContainer
    }

    Button(
        onClick = { if (!isLoading) onClick() },
        modifier = modifier.size(80.dp).clip(RoundedCornerShape(40.dp)),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(40.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = contentColor,
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )
        } else {
            Icon(icon, contentDescription = label, modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
fun QuickActionsRow(onRecordNote: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        QuickActionButton(
            icon = Icons.Default.Mic,
            label = "Voice Note",
            onClick = onRecordNote,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            icon = Icons.Default.Help,
            label = "Commands",
            onClick = { },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun QuickActionButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp))
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun TranscriptCard(transcript: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Box(
            modifier = Modifier.padding(16.dp).fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("You said:", fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                    Text("Just now", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(transcript, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
fun HelpCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Try saying:", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ExampleCommand("Go to Focus")
                    ExampleCommand("Start a 25 minute timer")
                    ExampleCommand("What's my schedule?")
                    ExampleCommand("Note: buy milk")
                    ExampleCommand("Show health stats")
                    ExampleCommand("Search for meeting notes")
                }
            }
        }
    }
}

@Composable
fun ExampleCommand(text: String) {
    Text(
        text = "• $text",
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontFamily = FontFamily.Monospace
    )
}

fun getStatusText(state: VoiceSessionState, transcript: String): String {
    return when (state) {
        VoiceSessionState.IDLE -> if (transcript.isBlank()) "Tap the microphone to start" else "Ready"
        VoiceSessionState.LISTENING -> "Listening... Speak now"
        VoiceSessionState.PROCESSING -> "Processing your request..."
        VoiceSessionState.SPEAKING -> "Speaking response..."
        VoiceSessionState.ERROR -> "Error occurred. Tap to try again."
    }
}

private fun showToast(context: android.content.Context, message: String, isError: Boolean = false) {
    android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
}

@Composable
private fun PermissionRequiredScreen(onRequestPermission: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Microphone",
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Text(
                text = "Microphone permission required",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Voice features need microphone access to listen and respond.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            androidx.compose.material3.Button(
                onClick = onRequestPermission,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Grant Permission", fontWeight = FontWeight.Medium)
            }
        }
    }
}
