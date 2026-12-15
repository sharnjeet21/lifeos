package com.lifeos.feature.habits.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.lifeos.feature.habits.ui.HabitScreen
import com.lifeos.feature.habits.ui.HabitViewModel

const val HABIT_ROUTE = "habit"
const val HABIT_DETAIL_ROUTE = "habit/detail"
const val HABIT_ADD_ROUTE = "habit/add"
const val HABIT_SUGGESTIONS_ROUTE = "habit/suggestions"

fun NavGraphBuilder.habitGraph(
    onNavigate: (String) -> Unit = {}
) {
    composable(HABIT_ROUTE) {
        HabitScreen(
            viewModel = hiltViewModel(),
            onNavigate = onNavigate
        )
    }

    composable(
        route = "$HABIT_DETAIL_ROUTE/{habitId}",
        arguments = listOf(navArgument("habitId") { type = androidx.navigation.NavType.StringType })
    ) {
        val habitId = it.arguments?.getString("habitId") ?: ""
        // HabitDetailScreen(habitId = habitId, viewModel = hiltViewModel(), onNavigate = onNavigate)
    }

    composable(HABIT_ADD_ROUTE) {
        // HabitEditScreen(viewModel = hiltViewModel(), onNavigate = onNavigate)
    }

    composable(HABIT_SUGGESTIONS_ROUTE) {
        // HabitSuggestionsScreen(viewModel = hiltViewModel(), onNavigate = onNavigate)
    }
}