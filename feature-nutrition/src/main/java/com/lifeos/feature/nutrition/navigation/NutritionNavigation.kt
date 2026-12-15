package com.lifeos.feature.nutrition.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.composable
import androidx.navigation.NavGraphBuilder
import com.lifeos.feature.nutrition.ui.NutritionScreen
import com.lifeos.feature.nutrition.ui.NutritionViewModel

const val NUTRITION_ROUTE = "nutrition"
const val NUTRITION_SEARCH_ROUTE = "nutrition/search"
const val NUTRITION_SCAN_BARCODE_ROUTE = "nutrition/scan/barcode"
const val NUTRITION_SCAN_CAMERA_ROUTE = "nutrition/scan/camera"
const val NUTRITION_RECIPES_ROUTE = "nutrition/recipes"
const val NUTRITION_GOALS_ROUTE = "nutrition/goals"
const val NUTRITION_INSIGHTS_ROUTE = "nutrition/insights"

fun NavGraphBuilder.nutritionGraph(
    onNavigate: (String) -> Unit = {}
) {
    composable(NUTRITION_ROUTE) {
        NutritionScreen(
            viewModel = hiltViewModel(),
            onNavigate = onNavigate
        )
    }

    composable(
        route = "$NUTRITION_SEARCH_ROUTE/{mealType}",
        arguments = listOf(androidx.navigation.navArgument("mealType") { type = androidx.navigation.NavType.StringType })
    ) {
        // FoodSearchScreen(mealType = getString("mealType") ?: "", viewModel = hiltViewModel())
    }

    composable(NUTRITION_SCAN_BARCODE_ROUTE) {
        // BarcodeScannerScreen(viewModel = hiltViewModel())
    }

    composable(NUTRITION_SCAN_CAMERA_ROUTE) {
        // CameraFoodScannerScreen(viewModel = hiltViewModel())
    }

    composable(NUTRITION_RECIPES_ROUTE) {
        // RecipesScreen(viewModel = hiltViewModel())
    }

    composable(NUTRITION_GOALS_ROUTE) {
        // NutritionGoalsScreen(viewModel = hiltViewModel())
    }

    composable(NUTRITION_INSIGHTS_ROUTE) {
        // InsightsScreen(viewModel = hiltViewModel())
    }
}