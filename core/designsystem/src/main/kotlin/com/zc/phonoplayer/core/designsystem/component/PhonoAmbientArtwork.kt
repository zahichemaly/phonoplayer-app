package com.zc.phonoplayer.core.designsystem.component

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Size
import com.zc.phonoplayer.core.designsystem.preview.PreviewArt

/**
 * The album's light thrown behind Now Playing and Queue: the cover, heavily
 * blurred and faint (42 % in dark, 26 % in light), fading into the background
 * at the bottom. Nothing shows when the song has no cover.
 *
 * The blur works on every Android version: the cover is loaded a few pixels
 * wide and stretched with smooth filtering, and Android 12+ softens it further.
 */
@Composable
public fun PhonoAmbientArtwork(
    artworkUri: String?,
    modifier: Modifier = Modifier,
) {
    val background = MaterialTheme.colorScheme.background
    val alpha = if (background.luminance() < HALF) DARK_ALPHA else LIGHT_ALPHA
    Box(modifier = modifier) {
        val imageModifier = Modifier
            .matchParentSize()
            .then(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    // Clipped to the box, so the fade at the bottom covers all of it.
                    Modifier.blur(BlurRadius, BlurredEdgeTreatment.Rectangle)
                } else {
                    Modifier
                },
            )
            .graphicsLayer { this.alpha = alpha }
        if (LocalInspectionMode.current) {
            artworkUri?.let(PreviewArt::forKey)?.let { art ->
                Image(
                    painter = art.painter,
                    contentDescription = null,
                    modifier = imageModifier,
                    contentScale = ContentScale.Crop,
                )
            }
        } else if (artworkUri != null) {
            val context = LocalPlatformContext.current
            val request = remember(context, artworkUri) {
                ImageRequest.Builder(context)
                    .data(artworkUri)
                    .size(Size(TINY_PX, TINY_PX))
                    .crossfade(true)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = null,
                modifier = imageModifier,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(FADE_FROM to Color.Transparent, 1f to background)),
        )
    }
}

private const val HALF = 0.5f
private const val DARK_ALPHA = 0.42f
private const val LIGHT_ALPHA = 0.26f

/** The cover's size in pixels before it's stretched: small enough to read as a blur. */
private const val TINY_PX = 24

/** Where the fade into the background starts, as a fraction of the height. */
private const val FADE_FROM = 0.45f
private val BlurRadius = 40.dp
