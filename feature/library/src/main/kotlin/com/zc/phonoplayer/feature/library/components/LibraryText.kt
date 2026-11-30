package com.zc.phonoplayer.feature.library.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.zc.phonoplayer.feature.library.R
import kotlin.time.Duration

// Text shared by the library tabs.

@Composable
internal fun artistName(name: String?): String = name ?: stringResource(R.string.library_unknown_artist)

@Composable
internal fun albumTitle(title: String?): String = title ?: stringResource(R.string.library_unknown_album)

/** "artist · album" and the like; [second] is left out when it's `null`. */
@Composable
internal fun details(first: String, second: String?): String =
    if (second == null) first else stringResource(R.string.library_details, first, second)

@Composable
internal fun songCount(count: Int): String =
    pluralStringResource(R.plurals.library_song_count, count, count.toCountText())

@Composable
internal fun albumCount(count: Int): String =
    pluralStringResource(R.plurals.library_album_count, count, count.toCountText())

@Composable
internal fun artistCount(count: Int): String =
    pluralStringResource(R.plurals.library_artist_count, count, count.toCountText())

/** A total length in words: "41 min", "2 hr", "1 hr 12 min". */
@Composable
internal fun totalTime(duration: Duration): String {
    val (hours, minutes) = duration.toHoursAndMinutes()
    return when {
        hours == 0 -> pluralStringResource(R.plurals.library_minutes, minutes, minutes.toCountText())
        minutes == 0 -> pluralStringResource(R.plurals.library_hours, hours, hours.toCountText())
        else -> stringResource(R.string.library_hours_minutes, hours.toCountText(), minutes.toCountText())
    }
}
