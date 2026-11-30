package com.zc.phonoplayer.feature.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.component.PhonoDisc
import com.zc.phonoplayer.core.designsystem.component.PhonoDiscStyle
import com.zc.phonoplayer.core.designsystem.component.rememberArtworkPainter
import com.zc.phonoplayer.core.model.Artist

/**
 * An artist's newest cover, as a Stack when they have more than one album,
 * up to 160 dp wide and as wide as the card, with the name and
 * "N albums · N songs" centered below.
 */
@Composable
internal fun ArtistCard(
    artist: Artist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LibraryItem(onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(CaptionGap),
        ) {
            // A Stack's 5:4 box; a single picture disc is as tall as the Stack's front disc.
            Box(
                modifier = Modifier
                    .widthIn(max = ArtworkWidth)
                    .fillMaxWidth()
                    .aspectRatio(STACK_ASPECT_RATIO),
                contentAlignment = Alignment.Center,
            ) {
                val isStack = artist.albumCount > 1
                PhonoDisc(
                    art = rememberArtworkPainter(artist.artworkUri),
                    contentDescription = null,
                    modifier = if (isStack) Modifier.fillMaxSize() else Modifier.fillMaxHeight(),
                    style = if (isStack) PhonoDiscStyle.Stack else PhonoDiscStyle.PictureDisc,
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = artistName(artist.name),
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = details(albumCount(artist.albumCount), songCount(artist.songCount)),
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

/** A Stack with a 128 dp front disc. */
private val ArtworkWidth = 160.dp
private val CaptionGap = 10.dp
private const val STACK_ASPECT_RATIO = 1.25f
