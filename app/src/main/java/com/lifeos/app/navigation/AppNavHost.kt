package com.lifeos.app.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.lifeos.app.screen.DashboardScreen
import com.lifeos.feature.calendar.screen.CalendarScreen
import com.lifeos.feature.focus.screen.FocusScreen
import com.lifeos.feature.finance.screen.FinanceScreen
import com.lifeos.feature.health.screen.HealthScreen
import com.lifeos.feature.home.screen.HomeScreen
import com.lifeos.feature.safety.screen.SafetyScreen
import com.lifeos.feature.ai.screen.AIChatScreen
import com.lifeos.feature.ai.screen.NotificationSummaryScreen
import com.lifeos.feature.backup.screen.BackupScreen
import com.lifeos.feature.habits.screen.HabitsScreen
import com.lifeos.feature.learning.screen.LearningScreen
import com.lifeos.feature.meditation.screen.MeditationScreen
import com.lifeos.feature.nutrition.screen.NutritionScreen
import com.lifeos.feature.social.screen.SocialScreen
import com.lifeos.feature.travel.screen.TravelScreen
import com.lifeos.feature.voice.screen.VoiceScreen

/**
 * Minimal placeholder shown for detail routes whose screens are not built yet,
 * so navigating to them renders a centered "Coming soon" message instead of a blank screen.
 */
@Composable
private fun DetailPlaceholder(title: String, id: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Coming soon",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$title (id: $id)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AppNavHost(navController: NavHostController, startDestination: String = "dashboard") {
    val enterTransition: EnterTransition = fadeIn(animationSpec = tween(300)) +
        slideInHorizontally(animationSpec = tween(300), initialOffsetX = { it })
    val exitTransition: ExitTransition = fadeOut(animationSpec = tween(300)) +
        slideOutHorizontally(animationSpec = tween(300), targetOffsetX = { -it })
    val popEnterTransition: EnterTransition = fadeIn(animationSpec = tween(300)) +
        slideInHorizontally(animationSpec = tween(300), initialOffsetX = { -it })
    val popExitTransition: ExitTransition = fadeOut(animationSpec = tween(300)) +
        slideOutHorizontally(animationSpec = tween(300), targetOffsetX = { it })

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { enterTransition },
        exitTransition = { exitTransition },
        popEnterTransition = { popEnterTransition },
        popExitTransition = { popExitTransition }
    ) {
        // Dashboard hub
        composable("dashboard") { DashboardScreen(onNavigate = { navController.navigate(it) }) }
        composable("dashboard/{route}") {
            DashboardScreen(onNavigate = { route ->
                navController.navigate(route)
            })
        }

        // Core features
        composable("home") { HomeScreen() }
        composable("safety") { SafetyScreen() }
        composable("ai") { AIChatScreen() }
        composable("calendar") { CalendarScreen() }
        composable("health") { HealthScreen() }
        composable("habits") { HabitsScreen() }
        composable("nutrition") { NutritionScreen() }
        composable("meditation") { MeditationScreen() }
        composable("learning") { LearningScreen() }
        composable("social") { SocialScreen() }
        composable("travel") { TravelScreen() }
        composable("finance") { FinanceScreen() }
        composable("focus") { FocusScreen() }
        composable("home_automation") { HomeScreen() }
        composable("backup") { BackupScreen() }
        composable("voice") { VoiceScreen() }
        composable("notification_summary") { NotificationSummaryScreen(navController::popBackStack) }

        // Detail routes with arguments
        composable(
            route = "calendar/event/{eventId}",
            arguments = listOf(navArgument("eventId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getString("eventId") ?: ""
            // CalendarEventDetailScreen(eventId = eventId)
            DetailPlaceholder(title = "Event detail", id = eventId)
        }

        composable(
            route = "habits/detail/{habitId}",
            arguments = listOf(navArgument("habitId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getString("habitId") ?: ""
            // HabitDetailScreen(habitId = habitId)
            DetailPlaceholder(title = "Habit detail", id = habitId)
        }

        composable(
            route = "nutrition/food/{foodId}",
            arguments = listOf(navArgument("foodId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val foodId = backStackEntry.arguments?.getString("foodId") ?: ""
            // FoodDetailScreen(foodId = foodId)
            DetailPlaceholder(title = "Food detail", id = foodId)
        }

        composable(
            route = "travel/trip/{tripId}",
            arguments = listOf(navArgument("tripId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getString("tripId") ?: ""
            // TripDetailScreen(tripId = tripId)
            DetailPlaceholder(title = "Trip detail", id = tripId)
        }

        composable(
            route = "social/contact/{contactId}",
            arguments = listOf(navArgument("contactId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getString("contactId") ?: ""
            // ContactDetailScreen(contactId = contactId)
            DetailPlaceholder(title = "Contact detail", id = contactId)
        }

        composable(
            route = "learning/deck/{deckId}",
            arguments = listOf(navArgument("deckId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val deckId = backStackEntry.arguments?.getString("deckId") ?: ""
            // DeckDetailScreen(deckId = deckId)
            DetailPlaceholder(title = "Deck detail", id = deckId)
        }

        composable(
            route = "home/device/{deviceId}",
            arguments = listOf(navArgument("deviceId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getString("deviceId") ?: ""
            // DeviceDetailScreen(deviceId = deviceId)
            DetailPlaceholder(title = "Device detail", id = deviceId)
        }

        composable(
            route = "backup/config/{configId}",
            arguments = listOf(navArgument("configId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val configId = backStackEntry.arguments?.getString("configId") ?: ""
            // BackupConfigDetailScreen(configId = configId)
            DetailPlaceholder(title = "Backup config detail", id = configId)
        }
    }
}

// Navigation extensions
fun NavController.navigateToCalendar() = navigate("calendar")
fun NavController.navigateToHealth() = navigate("health")
fun NavController.navigateToSafety() = navigate("safety")
fun NavController.navigateToAI() = navigate("ai")
fun NavController.navigateToDashboard() = navigate("dashboard")
fun NavController.navigateToHabits() = navigate("habits")
fun NavController.navigateToNutrition() = navigate("nutrition")
fun NavController.navigateToMeditation() = navigate("meditation")
fun NavController.navigateToLearning() = navigate("learning")
fun NavController.navigateToSocial() = navigate("social")
fun NavController.navigateToTravel() = navigate("travel")
fun NavController.navigateToHome() = navigate("home_automation")
fun NavController.navigateToBackup() = navigate("backup")
fun NavController.navigateToVoice() = navigate("voice")

fun NavController.navigateToEventDetail(eventId: String) = navigate("calendar/event/$eventId")
fun NavController.navigateToHabitDetail(habitId: String) = navigate("habits/detail/$habitId")
fun NavController.navigateToFoodDetail(foodId: String) = navigate("nutrition/food/$foodId")
fun NavController.navigateToTripDetail(tripId: String) = navigate("travel/trip/$tripId")
fun NavController.navigateToContactDetail(contactId: String) = navigate("social/contact/$contactId")
fun NavController.navigateToDeckDetail(deckId: String) = navigate("learning/deck/$deckId")
fun NavController.navigateToDeviceDetail(deviceId: String) = navigate("home/device/$deviceId")
fun NavController.navigateToBackupConfig(configId: String) = navigate("backup/config/$configId")