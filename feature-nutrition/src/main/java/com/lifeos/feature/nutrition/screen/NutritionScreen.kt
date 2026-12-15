package com.lifeos.feature.nutrition.screen

import androidx.compose.runtime.Composable
import com.lifeos.feature.nutrition.ui.NutritionScreen as UiNutritionScreen

/**
 * Public entry point for the nutrition feature screen.
 *
 * Delegates to the implementation in the ``ui`` package. Kept as a separate
 * composable so the app's navigation graph (which imports ``screen.NutritionScreen``
 * and calls it with no arguments) continues to compile.
 */
@Composable
fun NutritionScreen() {
    UiNutritionScreen()
}
