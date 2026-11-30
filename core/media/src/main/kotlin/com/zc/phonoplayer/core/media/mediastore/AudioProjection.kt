package com.zc.phonoplayer.core.media.mediastore

import android.database.Cursor
import android.os.Build
import android.provider.MediaStore.Audio.AudioColumns
import android.provider.MediaStore.Audio.Media
import com.zc.phonoplayer.core.media.model.MediaStoreAudioRow

/** The `MediaStore.Audio.Media` columns read for each song, and how to read them from a cursor. */
internal object AudioProjection {

    /** A public column from Android 11. Older versions fall back to the songs' artists. */
    private val hasAlbumArtist = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

    val columns: Array<String> = buildList {
        add(Media._ID)
        add(Media.TITLE)
        add(Media.DISPLAY_NAME)
        add(AudioColumns.ARTIST_ID)
        add(AudioColumns.ARTIST)
        add(AudioColumns.ALBUM_ID)
        add(AudioColumns.ALBUM)
        add(AudioColumns.DURATION)
        add(AudioColumns.TRACK)
        add(AudioColumns.YEAR)
        add(Media.DATE_ADDED)
        if (hasAlbumArtist) add(AudioColumns.ALBUM_ARTIST)
    }.toTypedArray()

    /** Reads every row of a cursor queried with [columns]. */
    fun readRows(cursor: Cursor): List<MediaStoreAudioRow> = with(cursor) {
        val id = getColumnIndexOrThrow(Media._ID)
        val title = getColumnIndexOrThrow(Media.TITLE)
        val displayName = getColumnIndexOrThrow(Media.DISPLAY_NAME)
        val artistId = getColumnIndexOrThrow(AudioColumns.ARTIST_ID)
        val artist = getColumnIndexOrThrow(AudioColumns.ARTIST)
        val albumId = getColumnIndexOrThrow(AudioColumns.ALBUM_ID)
        val album = getColumnIndexOrThrow(AudioColumns.ALBUM)
        val duration = getColumnIndexOrThrow(AudioColumns.DURATION)
        val track = getColumnIndexOrThrow(AudioColumns.TRACK)
        val year = getColumnIndexOrThrow(AudioColumns.YEAR)
        val dateAdded = getColumnIndexOrThrow(Media.DATE_ADDED)
        val albumArtist = if (hasAlbumArtist) getColumnIndexOrThrow(AudioColumns.ALBUM_ARTIST) else -1

        buildList(count) {
            while (moveToNext()) {
                add(
                    MediaStoreAudioRow(
                        id = getLong(id),
                        title = getString(title),
                        displayName = getString(displayName),
                        artistId = getLong(artistId),
                        artist = getString(artist),
                        albumId = getLong(albumId),
                        album = getString(album),
                        albumArtist = if (albumArtist >= 0) getString(albumArtist) else null,
                        durationMs = getLong(duration),
                        track = getInt(track),
                        year = getInt(year),
                        dateAddedSeconds = getLong(dateAdded),
                    ),
                )
            }
        }
    }
}
