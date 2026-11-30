package com.zc.phonoplayer.core.playback.queue

import android.os.Bundle
import androidx.media3.session.SessionCommand

/**
 * Session commands beyond Media3's player commands, sent by the app's own
 * controller and handled by the service.
 */
internal object QueueCommands {
    /**
     * Moves a song within what's left to play, in play order (the shuffled
     * order while shuffle is on). Controllers can't edit ExoPlayer's shuffle
     * order themselves.
     */
    val MoveUpNext: SessionCommand = SessionCommand("com.zc.phonoplayer.MOVE_UP_NEXT", Bundle.EMPTY)

    const val ARG_FROM: String = "from"
    const val ARG_TO: String = "to"
}
