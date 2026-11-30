package com.zc.phonoplayer.feature.welcome

/** Where the request for access to audio files stands. */
internal enum class WelcomeUiState {
    /** Not refused yet: "Allow access to music" shows the system dialog. */
    CanRequest,

    /** Refused once. The system can ask again, and the screen says why access is needed. */
    Denied,

    /**
     * Refused for good ("Don't ask again", or refused twice): the system won't
     * show its dialog again, so the screen links to the app's settings.
     */
    PermanentlyDenied,
}
