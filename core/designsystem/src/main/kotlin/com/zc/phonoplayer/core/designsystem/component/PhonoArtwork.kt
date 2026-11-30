package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalInspectionMode
import coil3.compose.AsyncImagePainter
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.zc.phonoplayer.core.designsystem.preview.PreviewArt

/**
 * Loads album art for a [PhonoDisc] from its content URI, with Coil.
 *
 * While the image loads, the painter draws nothing, so the disc shows bare
 * vinyl until the cover fades in. Returns `null` when there's no cover: no
 * URI, or a file without an embedded picture (MediaProvider then serves an
 * empty stream that doesn't decode). [PhonoDisc] draws `null` as a Record with
 * a blank brass label.
 *
 * In previews it returns sample art chosen by the URI, so screens preview
 * with covers.
 */
@Composable
public fun rememberArtworkPainter(artworkUri: String?): Painter? = when {
    LocalInspectionMode.current -> artworkUri?.let(PreviewArt::forKey)?.painter
    artworkUri == null -> null
    else -> rememberCoverPainter(artworkUri)
}

@Composable
private fun rememberCoverPainter(artworkUri: String): Painter? {
    val context = LocalPlatformContext.current
    val request = remember(context, artworkUri) {
        ImageRequest.Builder(context)
            .data(artworkUri)
            .crossfade(true)
            .build()
    }
    val painter = rememberAsyncImagePainter(request)
    val state by painter.state.collectAsState()
    return if (state is AsyncImagePainter.State.Error) null else painter
}
