package com.zc.phonoplayer.core.playback.effect

import androidx.annotation.OptIn
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import com.zc.phonoplayer.dsp.GramophoneParams
import dagger.hilt.android.scopes.ServiceScoped
import javax.inject.Inject

/**
 * The audio effects in the playback service's player, one set per player.
 * They stay in the chain for the player's life; each one bypasses itself
 * when off.
 */
@OptIn(UnstableApi::class)
@ServiceScoped
internal class AudioEffects @Inject constructor() {
    /** Off until Settings can turn it on. */
    val gramophone: GramophoneAudioProcessor = GramophoneAudioProcessor().apply {
        params = GramophoneParams(enabled = false)
    }

    /** The processors in sink order. */
    val processors: List<AudioProcessor> = listOf(gramophone)
}
