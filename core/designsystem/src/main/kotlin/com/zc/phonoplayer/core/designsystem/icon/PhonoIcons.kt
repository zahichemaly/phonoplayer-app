package com.zc.phonoplayer.core.designsystem.icon

import androidx.annotation.DrawableRes
import com.zc.phonoplayer.core.designsystem.R

/**
 * Phonoplayer's icons, as vector drawable resources on a 24 dp grid: rounded
 * 2 dp strokes and rounded fills, drawn from the approved canvas glyphs.
 *
 * Use with `Icon(painterResource(PhonoIcons.Play), contentDescription)`.
 * They are resource IDs rather than painters so non-Compose code, such as the
 * media notification, can use them too.
 */
public object PhonoIcons {
    // Navigation
    @DrawableRes public val Home: Int = R.drawable.phono_ic_home
    @DrawableRes public val Songs: Int = R.drawable.phono_ic_songs
    @DrawableRes public val Albums: Int = R.drawable.phono_ic_albums
    @DrawableRes public val Artists: Int = R.drawable.phono_ic_artists
    @DrawableRes public val Playlists: Int = R.drawable.phono_ic_playlists

    // Top bars and actions
    @DrawableRes public val Search: Int = R.drawable.phono_ic_search
    @DrawableRes public val Settings: Int = R.drawable.phono_ic_settings
    @DrawableRes public val Back: Int = R.drawable.phono_ic_back
    @DrawableRes public val ChevronDown: Int = R.drawable.phono_ic_chevron_down
    @DrawableRes public val ChevronEnd: Int = R.drawable.phono_ic_chevron_end
    @DrawableRes public val More: Int = R.drawable.phono_ic_more
    @DrawableRes public val Sort: Int = R.drawable.phono_ic_sort
    @DrawableRes public val Plus: Int = R.drawable.phono_ic_plus
    @DrawableRes public val Close: Int = R.drawable.phono_ic_close
    @DrawableRes public val DragHandle: Int = R.drawable.phono_ic_drag_handle
    @DrawableRes public val Check: Int = R.drawable.phono_ic_check
    @DrawableRes public val Lock: Int = R.drawable.phono_ic_lock

    // Playback
    @DrawableRes public val Play: Int = R.drawable.phono_ic_play
    @DrawableRes public val Pause: Int = R.drawable.phono_ic_pause
    @DrawableRes public val Next: Int = R.drawable.phono_ic_next
    @DrawableRes public val Previous: Int = R.drawable.phono_ic_previous
    @DrawableRes public val Shuffle: Int = R.drawable.phono_ic_shuffle
    @DrawableRes public val Repeat: Int = R.drawable.phono_ic_repeat
    @DrawableRes public val RepeatOne: Int = R.drawable.phono_ic_repeat_one
    @DrawableRes public val Queue: Int = R.drawable.phono_ic_queue
    @DrawableRes public val Sleep: Int = R.drawable.phono_ic_sleep
    @DrawableRes public val Output: Int = R.drawable.phono_ic_output

    // Library
    @DrawableRes public val Heart: Int = R.drawable.phono_ic_heart
    @DrawableRes public val HeartFilled: Int = R.drawable.phono_ic_heart_filled
}
