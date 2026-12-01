package com.zc.phonoplayer.core.data.library

/**
 * Folders where apps keep their own files rather than the user's music:
 * `Android/media/` (where WhatsApp, Telegram and others keep voice notes and
 * audio messages from Android 11) and `Android/data/`, plus the folders
 * WhatsApp and Telegram used at the top of storage before that. Android tags
 * the audio in them as music, so "Only show music" leaves it out by folder.
 */
private val AppFolderPrefixes = listOf(
    "android/media/",
    "android/data/",
    "whatsapp/",
    "whatsapp business/",
    "telegram/",
)

/** Whether a song's [folder] (from the top of its storage volume) belongs to an app. */
internal fun isAppFolder(folder: String): Boolean {
    val path = folder.lowercase()
    return AppFolderPrefixes.any(path::startsWith)
}
