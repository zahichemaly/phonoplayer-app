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

    /** From Android 10. Older versions work the folder out from the file's path. */
    private val hasRelativePath = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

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
        add(folderColumn)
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
        val folder = getColumnIndexOrThrow(folderColumn)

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
                        folder = getString(folder).let { if (hasRelativePath) it.orEmpty() else folderOf(it) },
                    ),
                )
            }
        }
    }

    @Suppress("DEPRECATION") // DATA is the only way to the folder before Android 10.
    private val folderColumn: String
        get() = if (hasRelativePath) AudioColumns.RELATIVE_PATH else AudioColumns.DATA
}

/** A storage volume's root in a file path: the shared storage of a user, or a memory card. */
private val VolumeRoot = Regex("^/storage/(?:emulated/\\d+|[^/]+)/")

/**
 * The folder of the file at [path], from the top of its storage volume, as
 * `RELATIVE_PATH` gives it from Android 10: "/storage/emulated/0/Music/a.mp3"
 * is "Music/". Empty for a file at the top of a volume or outside one.
 */
internal fun folderOf(path: String?): String {
    val root = path?.let(VolumeRoot::find) ?: return ""
    return path.substring(root.range.last + 1).substringBeforeLast('/', missingDelimiterValue = "")
        .let { if (it.isEmpty()) "" else "$it/" }
}
