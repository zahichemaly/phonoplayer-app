package com.zc.phonoplayer.ui

/** Which part of the app is on screen. */
internal enum class MainUiState {
    /** The app can't read audio files yet: Welcome asks for access. */
    NeedsAudioAccess,

    /** The library is readable: the tabs. */
    Ready,
    ;

    companion object {
        fun from(audioAccessGranted: Boolean): MainUiState = if (audioAccessGranted) Ready else NeedsAudioAccess
    }
}
