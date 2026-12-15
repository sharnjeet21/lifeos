package com.lifeos.feature.voice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.lifeos.ui.theme.LifeOSTheme
import com.lifeos.feature.voice.engine.VoiceEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import com.lifeos.domain.model.AsrModelSize
import com.lifeos.domain.model.AsrSettings
import com.lifeos.domain.model.TtsSettings
import com.lifeos.domain.model.WakeWordSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceSettingsScreen(viewModel: VoiceSettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    LifeOSTheme {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Top) {
            TopAppBar(
                title = { Text("Voice Settings", fontWeight = androidx.compose.ui.text.font.FontWeight.Medium) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            )

            androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // ASR Settings
                    SettingsCard(title = "Speech Recognition (ASR)", icon = Icons.Default.Mic) {
                        SettingsRow(
                            label = "Enable ASR",
                            description = "Process voice commands on-device",
                            trailing = { Switch(checked = uiState.asrSettings.enabled, onCheckedChange = { viewModel.updateAsrSettings(uiState.asrSettings.copy(enabled = it)) }) }
                        )
                        Divider()
                        SettingsRow(
                            label = "Model Size",
                            description = "Larger models = better accuracy, more storage",
                            trailing = {
                                androidx.compose.material3.Text(text = uiState.asrSettings.modelSize.name, fontSize = 14.sp)
                            }
                        )
                        Divider()
                        SettingsRow(
                            label = "Language",
                            description = "Speech recognition language",
                            trailing = { androidx.compose.material3.Text(text = uiState.asrSettings.language, fontSize = 14.sp) }
                        )
                    }

                    // TTS Settings
                    SettingsCard(title = "Text-to-Speech (TTS)", icon = Icons.Default.VolumeUp) {
                        SettingsRow(
                            label = "Enable TTS",
                            description = "Speak responses aloud",
                            trailing = { Switch(checked = uiState.ttsSettings.enabled, onCheckedChange = { viewModel.updateTtsSettings(uiState.ttsSettings.copy(enabled = it)) }) }
                        )
                        Divider()
                        SettingsRow(
                            label = "Voice",
                            description = "Piper voice model",
                            trailing = { androidx.compose.material3.Text(text = uiState.ttsSettings.voiceId, fontSize = 14.sp) }
                        )
                        Divider()
                        SettingsRow(
                            label = "Speed",
                            description = "${"%.1f".format(uiState.ttsSettings.speed)}x",
                            trailing = {
                                androidx.compose.material3.Slider(
                                    value = uiState.ttsSettings.speed,
                                    onValueChange = { viewModel.updateTtsSettings(uiState.ttsSettings.copy(speed = it)) },
                                    valueRange = 0.5f..2.0f
                                )
                            }
                        )
                    }

                    // Wake Word Settings
                    SettingsCard(title = "Wake Word", icon = Icons.Default.Headphones) {
                        SettingsRow(
                            label = "Enable Wake Word",
                            description = "Say 'Hey LifeOS' to activate",
                            trailing = { Switch(checked = uiState.wakeWordSettings.enabled, onCheckedChange = { viewModel.updateWakeWordSettings(uiState.wakeWordSettings.copy(enabled = it)) }) }
                        )
                        Divider()
                        SettingsRow(
                            label = "Wake Words",
                            description = uiState.wakeWordSettings.wakeWords.joinToString(", "),
                            trailing = {}
                        )
                    }

                    // Model Download Status
                    SettingsCard(title = "Model Status", icon = Icons.Default.Download) {
                        SettingsRow(
                            label = "ASR Model",
                            description = "Downloaded: ${uiState.asrSettings.modelSize.name} (~${uiState.asrSettings.modelSize.approxSizeMb} MB)",
                            trailing = { Button(onClick = { /* trigger download */ }) { Text("Manage") } }
                        )
                        Divider()
                        SettingsRow(
                            label = "TTS Voice",
                            description = "Default voice (Piper)",
                            trailing = { Button(onClick = { /* trigger download */ }) { Text("Manage") } }
                        )
                    }

                    // About
                    SettingsCard(title = "About", icon = Icons.Default.Mic) {
                        SettingsRow(
                            label = "Version",
                            description = "1.0.0 (Stub Mode)",
                            trailing = {}
                        )
                        Divider()
                        SettingsRow(
                            label = "Privacy",
                            description = "All processing on-device. No audio leaves your device.",
                            trailing = {}
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
                Text(text = title, fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
            }
            Divider()
            content()
        }
    }
}

@Composable
fun SettingsRow(label: String, description: String, trailing: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = label, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
            if (description.isNotBlank()) {
                Text(text = description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        trailing()
    }
}

@HiltViewModel
class VoiceSettingsViewModel @Inject constructor(
    private val voiceEngine: VoiceEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(VoiceSettingsUiState())
    val uiState = _uiState.asStateFlow()

    data class VoiceSettingsUiState(
        val asrSettings: AsrSettings = AsrSettings(),
        val ttsSettings: TtsSettings = TtsSettings(),
        val wakeWordSettings: WakeWordSettings = WakeWordSettings()
    )

    fun updateAsrSettings(settings: AsrSettings) {
        _uiState.update { it.copy(asrSettings = settings) }
        voiceEngine.updateAsrSettings(settings)
    }

    fun updateTtsSettings(settings: TtsSettings) {
        _uiState.update { it.copy(ttsSettings = settings) }
        voiceEngine.updateTtsSettings(settings)
    }

    fun updateWakeWordSettings(settings: WakeWordSettings) {
        _uiState.update { it.copy(wakeWordSettings = settings) }
        voiceEngine.updateWakeWordSettings(settings)
    }
}
