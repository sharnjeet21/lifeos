package com.lifeos.app.screen

import android.os.Bundle
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmergencyShare
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.lifeos.app.navigation.AppNavHost
import com.lifeos.feature.backup.screen.BackupScreen
import com.lifeos.feature.calendar.screen.CalendarScreen
import com.lifeos.feature.habits.screen.HabitsScreen
import com.lifeos.feature.home.screen.HomeScreen
import com.lifeos.feature.learning.screen.LearningScreen
import com.lifeos.feature.meditation.screen.MeditationScreen
import com.lifeos.feature.nutrition.screen.NutritionScreen
import com.lifeos.feature.social.screen.SocialScreen
import com.lifeos.feature.travel.screen.TravelScreen
import com.lifeos.feature.voice.screen.VoiceScreen
import dagger.hilt.android.AndroidEntryPoint

// @AndroidEntryPoint removed - not valid on @Composable functions
@Composable
fun AppScreen() {
    val navController = rememberNavController()
    var selectedTab by remember { mutableStateOf(0) }

    val tabs = remember {
        listOf(
            TabItem("Home", Icons.Filled.Home, "home"),
            TabItem("Dashboard", Icons.Filled.Favorite, "dashboard"),
            TabItem("Calendar", Icons.Filled.CalendarMonth, "calendar"),
            TabItem("Habits", Icons.Filled.LocalFireDepartment, "habits"),
            TabItem("Finance", Icons.Filled.AccountBalanceWallet, "finance"),
            TabItem("AI", Icons.Filled.Psychology, "ai"),
            TabItem("Safety", Icons.Filled.EmergencyShare, "safety"),
            TabItem("Settings", Icons.Filled.Settings, "backup"),
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
                        label = { Text(text = tab.label, fontSize = 10.sp) },
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            navController.navigate(tab.route) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        alwaysShowLabel = true
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            AppNavHost(navController)
        }
    }
}

data class TabItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: String
)