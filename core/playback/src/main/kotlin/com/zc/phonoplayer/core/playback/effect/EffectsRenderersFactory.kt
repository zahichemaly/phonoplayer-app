package com.zc.phonoplayer.core.playback.effect

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink

/**
 * Builds ExoPlayer's audio sink with [processors] in its processing chain, in
 * order. The player doesn't know which effects they are. Float output stays
 * off, so the processors get 16-bit PCM.
 */
@OptIn(UnstableApi::class)
public class EffectsRenderersFactory(
    context: Context,
    private val processors: List<AudioProcessor>,
) : DefaultRenderersFactory(context) {

    override fun buildAudioSink(
        context: Context,
        enableFloatOutput: Boolean,
        enableAudioTrackPlaybackParams: Boolean,
    ): AudioSink =
        DefaultAudioSink.Builder(context)
            .setAudioProcessors(processors.toTypedArray())
            .build()
}
