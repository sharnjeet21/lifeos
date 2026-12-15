package com.lifeos.feature.meditation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.composable
import androidx.navigation.NavGraphBuilder
import com.lifeos.feature.meditation.ui.MeditationScreen
import com.lifeos.feature.meditation.ui.MeditationViewModel

const val MEDITATION_ROUTE = "meditation"
const val MEDITATION_SESSION_ROUTE = "meditation/session"
const val MEDITATION_PROGRAM_ROUTE = "meditation/program"
const val MEDITATION_BREATHING_ROUTE = "meditation/breathing"
const val MEDITATION_SETTINGS_ROUTE = "meditation/settings"
const val MEDITATION_STATS_ROUTE = "meditation/stats"

fun NavGraphBuilder.meditationGraph(
    onNavigate: (String) -> Unit = {}
) {
    composable(MEDITATION_ROUTE) {
        MeditationScreen(
            viewModel = hiltViewModel(),
            onNavigate = onNavigate
        )
    }

    composable(
        route = "$MEDITATION_SESSION_ROUTE/{sessionId}",
        arguments = listOf(androidx.navigation.navArgument("sessionId") { type = androidx.navigation.NavType.StringType })
    ) {
        // SessionDetailScreen(sessionId = getString("sessionId") ?: "")
    }

    composable(
        route = "$MEDITATION_PROGRAM_ROUTE/{programId}",
        arguments = listOf(androidx.navigation.navArgument("programId") { type = androidx.navigation.NavType.StringType })
    ) {
        // ProgramScreen(programId = getString("programId") ?: "")
    }

    composable(MEDITATION_BREATHING_ROUTE) {
        // BreathingExercisesScreen(viewModel = hiltViewModel())
    }

    composable(MEDITATION_SETTINGS_ROUTE) {
        // SettingsScreen()
    }

    composable(MEDITATION_STATS_ROUTE) {
        // StatsScreen(viewModel = hiltViewModel())
    }
}