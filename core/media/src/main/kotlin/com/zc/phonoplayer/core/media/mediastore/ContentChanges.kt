package com.zc.phonoplayer.core.media.mediastore

import android.content.ContentResolver
import android.database.ContentObserver
import android.net.Uri
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Emits once the observer is registered, then whenever [uri] or anything under
 * it changes. Emitting after registering means no change can slip in between
 * a first query and the start of observation.
 */
internal fun ContentResolver.changes(uri: Uri): Flow<Unit> = callbackFlow {
    val observer = object : ContentObserver(null) {
        override fun onChange(selfChange: Boolean) {
            trySend(Unit)
        }
    }
    registerContentObserver(uri, true, observer)
    trySend(Unit)
    awaitClose { unregisterContentObserver(observer) }
}
