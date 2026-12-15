package com.lifeos.app.ui.safety

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.domain.model.SOSTriggerMethod
import com.lifeos.ui.components.EmptyState
import com.lifeos.ui.components.LifeOSCard
import com.lifeos.feature.safety.sos.SosManager
import com.lifeos.ui.theme.LifeOSTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.Warning
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetyScreen(sosManager: SosManager = viewModel()) {
    val sosState by sosManager.sosState.collectAsStateWithLifecycle()
    val countdown by sosManager.countdownSeconds.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    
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
                        title = { Text("Safety", fontWeight = FontWeight.Bold) },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                    
                    // SOS Button
                    LifeOSCard {
                        Column(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            when (sosState) {
                                is SosManager.SosState.COUNTDOWN -> {
                                    Text("SOS Activating in ${countdown}s", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                    CircularProgressIndicator(
                                        progress = { (countdown.toFloat() / 5f).coerceIn(0f, 1f) },
                                        modifier = Modifier.size(80.dp),
                                        strokeWidth = 8.dp,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Button(
                                        onClick = { coroutineScope.launch { sosManager.cancelSos() } },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest, contentColor = MaterialTheme.colorScheme.onSurface)
                                    ) {
                                        Text("Cancel SOS", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                                is SosManager.SosState.ACTIVE -> {
                                    Text("SOS ACTIVE", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                    Text(text = "✓ Emergency contacts notified", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(text = "✓ Location shared", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                    Button(
                                        onClick = { coroutineScope.launch { sosManager.cancelSos() } },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Text("I'm Safe", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                                else -> {
                                    Surface(
                                        modifier = Modifier.size(120.dp),
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.error
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Warning,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(50.dp)
                                            )
                                        }
                                    }
                                    Text("Hold for Emergency", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                    Text("Press and hold to trigger SOS", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    
                                    Button(
                                        onClick = { coroutineScope.launch { sosManager.triggerSos(SOSTriggerMethod.POWER_BUTTON_5X) } },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Text("Trigger SOS", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                    
                    // Emergency Contacts
                    LifeOSCard {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("Emergency Contacts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.padding(top = 12.dp))
                            
                            EmptyState(
                                icon = Icons.Filled.ContactPhone,
                                title = "No Emergency Contacts",
                                subtitle = "Add contacts who will be notified during SOS",
                                actionText = "Add Contact",
                                onAction = { /* Navigate to add contact */ }
                            )
                        }
                    }
                    
                    // Emergency Info
                    LifeOSCard {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("Medical Info", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.padding(top = 12.dp))
                            
                            EmptyState(
                                icon = Icons.Filled.MedicalInformation,
                                title = "No Medical Info Set",
                                subtitle = "Add blood type, allergies, medications for emergency responders",
                                actionText = "Add Medical Info",
                                onAction = { /* Navigate to add medical info */ }
                            )
                        }
                    }
                    
                    // Fall Detection
                    LifeOSCard {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("Fall Detection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.padding(top = 12.dp))
                            
                            EmptyState(
                                icon = Icons.Filled.AccessibilityNew,
                                title = "Fall Detection Off",
                                subtitle = "Enable automatic fall detection using sensors",
                                actionText = "Enable",
                                onAction = { /* Enable fall detection */ }
                            )
                        }
                    }
                }
            }
        }
    }
}
