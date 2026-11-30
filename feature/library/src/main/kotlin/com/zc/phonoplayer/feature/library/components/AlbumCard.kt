package com.zc.phonoplayer.feature.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.component.PhonoDisc
import com.zc.phonoplayer.core.designsystem.component.rememberArtworkPainter
import com.zc.phonoplayer.core.model.Album

/**
 * An album as a picture disc, up to 156 dp and as wide as the card, with the
 * title and [caption] centered below. The album of the song in the player
 * ([isCurrent]) gets a brass ring around its disc, which turns while
 * [isPlaying]. The ring reaches 6 dp outside the disc.
 */
@Composable
internal fun AlbumCard(
    album: Album,
    caption: String?,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LibraryItem(onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(CaptionGap),
        ) {
            val ringColor = MaterialTheme.colorScheme.primary
            val ring = if (isCurrent) {
                Modifier.drawBehind {
                    // A 2 dp ring whose outer edge is 6 dp outside the disc.
                    val stroke = RingWidth.toPx()
                    drawCircle(
                        color = ringColor,
                        radius = size.minDimension / 2 + RingGap.toPx() - stroke / 2,
                        style = Stroke(stroke),
                    )
                }
            } else {
                Modifier
            }
            PhonoDisc(
                art = rememberArtworkPainter(album.artworkUri),
                contentDescription = null,
                modifier = Modifier
                    .widthIn(max = MaxDiscSize)
                    .fillMaxWidth()
                    .then(ring),
                spinning = isPlaying,
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = albumTitle(album.title),
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (caption != null) {
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** How far the current album's ring reaches outside its disc. */
internal val AlbumRingReach = 6.dp

private val MaxDiscSize = 156.dp
private val CaptionGap = 10.dp
private val RingWidth = 2.dp
private val RingGap = AlbumRingReach
