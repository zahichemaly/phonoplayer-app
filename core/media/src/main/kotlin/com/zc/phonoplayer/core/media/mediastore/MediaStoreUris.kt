package com.zc.phonoplayer.core.media.mediastore

/** Content URIs built from MediaStore IDs. `content://media/external/...` covers every storage volume. */
internal object MediaStoreUris {
    /** Playable audio, by song ID. */
    const val AUDIO = "content://media/external/audio/media"

    /** Album covers, by album ID. MediaProvider serves a thumbnail of the embedded cover. */
    const val ALBUM_ART = "content://media/external/audio/albumart"
}
