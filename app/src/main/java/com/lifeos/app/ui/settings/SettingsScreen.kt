package com.lifeos.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.lifeos.ui.components.LifeOSCard
import com.lifeos.ui.theme.LifeOSTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Warning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    var darkTheme by remember { mutableStateOf(false) }
    
    LifeOSTheme(darkTheme = darkTheme) {
        MaterialTheme {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column {
                    TopAppBar(
                        title = { Text("Settings", fontWeight = FontWeight.Bold) },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Appearance
                        item {
                            SettingsSection(title = settingsSections.appearance.title) {
                                settingsSections.appearance.items.forEach { item ->
                                    SettingsItem(item = item)
                                }
                            }
                        }
                        
                        // Notifications
                        item {
                            SettingsSection(title = settingsSections.notifications.title) {
                                settingsSections.notifications.items.forEach { item ->
                                    SettingsItem(item = item)
                                }
                            }
                        }
                        
                        // Privacy & Security
                        item {
                            SettingsSection(title = settingsSections.privacy.title) {
                                settingsSections.privacy.items.forEach { item ->
                                    SettingsItem(item = item)
                                }
                            }
                        }
                        
                        // Data & Sync
                        item {
                            SettingsSection(title = settingsSections.data.title) {
                                settingsSections.data.items.forEach { item ->
                                    SettingsItem(item = item)
                                }
                            }
                        }
                        
                        // About
                        item {
                            SettingsSection(title = settingsSections.about.title) {
                                settingsSections.about.items.forEach { item ->
                                    SettingsItem(item = item)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        LifeOSCard {
            content()
        }
    }
}

@Composable
fun SettingsItem(item: SettingsItemData) {
    var checked by remember { mutableStateOf(item.initialValue) }
    
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (item.onClick != null) Modifier.clickable { item.onClick.invoke() } else Modifier
            ),
        headlineContent = {
            Column {
                Text(item.title, style = MaterialTheme.typography.bodyLarge)
                item.subtitle?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        trailingContent = {
            when (item.type) {
                SettingsItemType.TOGGLE -> Switch(
                    checked = checked,
                    onCheckedChange = { checked = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
                SettingsItemType.NAVIGATE -> Icon(
                    imageVector = Icons.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SettingsItemType.ACTION -> Text(
                    item.actionLabel ?: "", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary
                )
            }
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

data class SettingsItemData(
    val title: String,
    val subtitle: String? = null,
    val type: SettingsItemType = SettingsItemType.NAVIGATE,
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    val initialValue: Boolean = false,
    val actionLabel: String? = null,
    val onClick: (() -> Unit)? = null
)

enum class SettingsItemType {
    TOGGLE, NAVIGATE, ACTION
}

data class SettingsSectionData(
    val title: String,
    val items: List<SettingsItemData>
)

val settingsSections = SettingsSections(
    appearance = SettingsSectionData(
        title = "Appearance",
        items = listOf(
            SettingsItemData(
                title = "Dark Mode",
                subtitle = "Use dark theme throughout the app",
                type = SettingsItemType.TOGGLE,
                icon = Icons.Filled.DarkMode,
                initialValue = false
            ),
            SettingsItemData(
                title = "Theme Color",
                subtitle = "Choose accent color",
                type = SettingsItemType.NAVIGATE,
                icon = Icons.Filled.Palette
            ),
            SettingsItemData(
                title = "Font Size",
                subtitle = "Adjust text size",
                type = SettingsItemType.NAVIGATE,
                icon = Icons.Filled.TextFields
            )
        )
    ),
    notifications = SettingsSectionData(
        title = "Notifications",
        items = listOf(
            SettingsItemData(
                title = "Enable Notifications",
                subtitle = "Receive alerts and reminders",
                type = SettingsItemType.TOGGLE,
                icon = Icons.Filled.Notifications,
                initialValue = true
            ),
            SettingsItemData(
                title = "Focus Reminders",
                subtitle = "Get notified when it's time to focus",
                type = SettingsItemType.TOGGLE,
                icon = Icons.Filled.Schedule,
                initialValue = true
            ),
            SettingsItemData(
                title = "Health Alerts",
                subtitle = "Heart rate, sleep, and activity alerts",
                type = SettingsItemType.TOGGLE,
                icon = Icons.Filled.Favorite,
                initialValue = true
            ),
            SettingsItemData(
                title = "Safety Alerts",
                subtitle = "SOS and fall detection notifications",
                type = SettingsItemType.TOGGLE,
                icon = Icons.Filled.Warning,
                initialValue = true
            ),
            SettingsItemData(
                title = "Finance Alerts",
                subtitle = "Transaction and budget notifications",
                type = SettingsItemType.TOGGLE,
                icon = Icons.Filled.AccountBalanceWallet,
                initialValue = true
            )
        )
    ),
    privacy = SettingsSectionData(
        title = "Privacy & Security",
        items = listOf(
            SettingsItemData(
                title = "Biometric Lock",
                subtitle = "Use fingerprint/face to unlock app",
                type = SettingsItemType.TOGGLE,
                icon = Icons.Filled.Fingerprint,
                initialValue = false
            ),
            SettingsItemData(
                title = "Auto Lock",
                subtitle = "Lock app after 1 minute in background",
                type = SettingsItemType.TOGGLE,
                icon = Icons.Filled.Lock,
                initialValue = true
            ),
            SettingsItemData(
                title = "Data Encryption",
                subtitle = "All data is encrypted at rest",
                type = SettingsItemType.ACTION,
                icon = Icons.Filled.Security,
                actionLabel = "Verified"
            ),
            SettingsItemData(
                title = "Export Data",
                subtitle = "Download all your data",
                type = SettingsItemType.NAVIGATE,
                icon = Icons.Filled.CloudDownload
            ),
            SettingsItemData(
                title = "Delete Account",
                subtitle = "Permanently delete all data",
                type = SettingsItemType.NAVIGATE,
                icon = Icons.Filled.Delete
            )
        )
    ),
    data = SettingsSectionData(
        title = "Data & Sync",
        items = listOf(
            SettingsItemData(
                title = "Auto Sync",
                subtitle = "Sync data when connected to Wi-Fi",
                type = SettingsItemType.TOGGLE,
                icon = Icons.Filled.Sync,
                initialValue = true
            ),
            SettingsItemData(
                title = "Health Connect",
                subtitle = "Sync with Android Health Connect",
                type = SettingsItemType.NAVIGATE,
                icon = Icons.Filled.Favorite
            ),
            SettingsItemData(
                title = "Google Calendar",
                subtitle = "Sync with Google Calendar",
                type = SettingsItemType.NAVIGATE,
                icon = Icons.Filled.CalendarMonth
            ),
            SettingsItemData(
                title = "Backup to Drive",
                subtitle = "Automatic encrypted backups",
                type = SettingsItemType.TOGGLE,
                icon = Icons.Filled.Cloud,
                initialValue = false
            ),
            SettingsItemData(
                title = "Storage Usage",
                subtitle = "View app storage usage",
                type = SettingsItemType.NAVIGATE,
                icon = Icons.Filled.SdStorage
            )
        )
    ),
    about = SettingsSectionData(
        title = "About",
        items = listOf(
            SettingsItemData(
                title = "Version",
                subtitle = "1.0.0 (Build 1)",
                type = SettingsItemType.ACTION,
                icon = Icons.Filled.Info,
                actionLabel = "1.0.0"
            ),
            SettingsItemData(
                title = "Open Source Licenses",
                subtitle = "View third-party licenses",
                type = SettingsItemType.NAVIGATE,
                icon = Icons.Filled.Description
            ),
            SettingsItemData(
                title = "Privacy Policy",
                subtitle = "Read our privacy policy",
                type = SettingsItemType.NAVIGATE,
                icon = Icons.Filled.Gavel
            ),
            SettingsItemData(
                title = "Send Feedback",
                subtitle = "Report bugs or suggest features",
                type = SettingsItemType.NAVIGATE,
                icon = Icons.Filled.Feedback
            ),
            SettingsItemData(
                title = "Rate App",
                subtitle = "Rate LifeOS on Play Store",
                type = SettingsItemType.NAVIGATE,
                icon = Icons.Filled.Star
            )
        )
    )
)

data class SettingsSections(
    val appearance: SettingsSectionData,
    val notifications: SettingsSectionData,
    val privacy: SettingsSectionData,
    val data: SettingsSectionData,
    val about: SettingsSectionData
)
