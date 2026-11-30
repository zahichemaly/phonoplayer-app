package com.zc.phonoplayer.feature.player.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.zc.phonoplayer.core.playback.AudioFormat
import com.zc.phonoplayer.core.playback.QueueSource
import com.zc.phonoplayer.feature.player.R

// Text shared by Now Playing and Queue.

@Composable
internal fun artistName(name: String?): String = name ?: stringResource(R.string.player_unknown_artist)

@Composable
internal fun albumTitle(title: String?): String = title ?: stringResource(R.string.player_unknown_album)

/** Where the queue came from, as a name: the album's title, the artist's name, or "Songs". */
@Composable
internal fun sourceName(source: QueueSource): String = when (source) {
    is QueueSource.Album -> albumTitle(source.title)
    is QueueSource.Artist -> artistName(source.name)
    QueueSource.AllSongs -> stringResource(R.string.player_source_songs)
}

/** The format chip's text, "FLAC · 44.1 KHZ" (capitals, as printed), or `null` when nothing is known. */
@Composable
internal fun formatLabel(format: AudioFormat?): String? {
    val codec = format?.codec
    val rate = format?.sampleRateHz?.toKilohertz()
    val label = when {
        codec != null && rate != null -> stringResource(R.string.player_format, codec, rate)
        codec != null -> codec
        rate != null -> stringResource(R.string.player_sample_rate, rate)
        else -> null
    }
    return label?.uppercase()
}
