package com.zc.phonoplayer.core.playback.mapper

import java.util.Locale

/**
 * A short codec name for a sample MIME type, as shown in the format chip on
 * Now Playing: "FLAC", "MP3", "AAC". Unknown types show their subtype in capitals.
 */
internal fun codecLabel(mimeType: String?): String? {
    val subtype = mimeType?.substringAfter('/', missingDelimiterValue = "")?.takeIf { it.isNotEmpty() } ?: return null
    return KnownCodecs[subtype] ?: subtype.uppercase(Locale.ROOT)
}

private val KnownCodecs = mapOf(
    "flac" to "FLAC",
    "mpeg" to "MP3",
    "mpeg-l2" to "MP2",
    "mp4a-latm" to "AAC",
    "opus" to "OPUS",
    "vorbis" to "VORBIS",
    "alac" to "ALAC",
    // The WAV extractor hands the decoder raw PCM.
    "raw" to "WAV",
    "ac3" to "AC3",
    "eac3" to "E-AC3",
    "3gpp" to "AMR",
    "amr-wb" to "AMR-WB",
)
