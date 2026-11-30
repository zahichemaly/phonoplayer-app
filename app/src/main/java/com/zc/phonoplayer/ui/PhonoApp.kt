package com.zc.phonoplayer.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zc.phonoplayer.feature.welcome.WelcomeRoute

/** The app: Welcome until it may read audio files, then the tabs. */
@Composable
internal fun PhonoApp(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.onResume()
        onPauseOrDispose {}
    }
    Crossfade(targetState = uiState, modifier = modifier.fillMaxSize(), label = "appContent") { state ->
        when (state) {
            MainUiState.NeedsAudioAccess -> WelcomeRoute()
            MainUiState.Ready -> PhonoShell()
        }
    }
}
