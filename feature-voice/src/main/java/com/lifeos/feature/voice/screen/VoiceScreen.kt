package com.lifeos.feature.voice.screen

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.feature.voice.ui.VoiceScreen as VoiceUiScreen
import com.lifeos.feature.voice.ui.VoiceViewModel

/**
 * App-facing entry point for the Voice feature.
 *
 * The real implementation lives in the [com.lifeos.feature.voice.ui] package; this thin
 * wrapper preserves the historical [com.lifeos.feature.voice.screen.VoiceScreen] import
 * used by the app navigation while delegating to the canonical UI.
 */
@Composable
fun VoiceScreen(
    viewModel: VoiceViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    VoiceUiScreen(viewModel = viewModel, onNavigate = onNavigate)
}