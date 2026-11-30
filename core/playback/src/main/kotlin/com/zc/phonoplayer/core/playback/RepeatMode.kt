package com.zc.phonoplayer.core.playback

/** What happens when a song ends. */
public enum class RepeatMode {
    /** Play on, and stop after the last song. */
    Off,

    /** Play on, and start the queue again after the last song. */
    All,

    /** Play the current song again. */
    One,
}
