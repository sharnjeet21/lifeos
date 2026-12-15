package com.lifeos.feature.voice.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.lifeos.feature.voice.ui.VoiceScreen
import com.lifeos.feature.voice.ui.VoiceViewModel
import com.lifeos.feature.voice.ui.VoiceSettingsScreen

const val VOICE_ROUTE = "voice"
const val VOICE_SETTINGS_ROUTE = "voice/settings"

fun NavGraphBuilder.voiceGraph(
    onNavigate: (String) -> Unit = {}
) {
    composable(VOICE_ROUTE) {
        VoiceScreen(
            viewModel = hiltViewModel(),
            onNavigate = onNavigate
        )
    }

    composable(VOICE_SETTINGS_ROUTE) {
        VoiceSettingsScreen(viewModel = hiltViewModel())
    }
}