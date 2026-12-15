package com.lifeos.feature.meditation.screen

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.feature.meditation.ui.MeditationScreen as MeditationScreenUi
import com.lifeos.feature.meditation.ui.MeditationViewModel

/**
 * Meditation feature entry point.
 *
 * The full implementation lives in the `ui` package (see [com.lifeos.feature.meditation.ui.MeditationScreen]).
 * This wrapper preserves the historical `screen` package API so existing navigation call sites keep working.
 */
@Composable
fun MeditationScreen(
    viewModel: MeditationViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    MeditationScreenUi(
        viewModel = viewModel,
        onNavigate = onNavigate
    )
}