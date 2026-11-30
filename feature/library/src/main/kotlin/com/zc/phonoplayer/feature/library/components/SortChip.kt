package com.zc.phonoplayer.feature.library.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.component.PhonoChip
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.feature.library.R

/** The sort chip over Songs, with a menu of the sort orders. */
@Composable
internal fun SortChip(
    sortOrder: SortOrder,
    onSortOrderChange: (SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    SortMenuChip(
        selected = sortOrder,
        options = SortOrder.entries,
        label = { it.label() },
        onSelect = onSortOrderChange,
        modifier = modifier,
    )
}

/** The sort chip over Albums, with a menu of the album sort orders. */
@Composable
internal fun AlbumSortChip(
    sortOrder: AlbumSortOrder,
    onSortOrderChange: (AlbumSortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    SortMenuChip(
        selected = sortOrder,
        options = AlbumSortOrder.entries,
        label = { it.label() },
        onSelect = onSortOrderChange,
        modifier = modifier,
    )
}

/** The sort chip over Artists, with a menu of the artist sort orders. */
@Composable
internal fun ArtistSortChip(
    sortOrder: ArtistSortOrder,
    onSortOrderChange: (ArtistSortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    SortMenuChip(
        selected = sortOrder,
        options = ArtistSortOrder.entries,
        label = { it.label() },
        onSelect = onSortOrderChange,
        modifier = modifier,
    )
}

/** A chip showing the [selected] order that opens a menu of the [options], the selected one checked. */
@Composable
private fun <T> SortMenuChip(
    selected: T,
    options: List<T>,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = label(selected)
    val description = stringResource(R.string.library_sort_by, selectedLabel)
    Box(modifier = modifier) {
        PhonoChip(
            label = selectedLabel,
            onClick = { expanded = true },
            modifier = Modifier.semantics { contentDescription = description },
            icon = painterResource(PhonoIcons.Sort),
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                val isSelected = option == selected
                DropdownMenuItem(
                    text = { Text(label(option)) },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    },
                    modifier = Modifier.semantics { this.selected = isSelected },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                painter = painterResource(PhonoIcons.Check),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

@Composable
private fun SortOrder.label(): String = stringResource(
    when (this) {
        SortOrder.Title -> R.string.library_sort_title
        SortOrder.Artist -> R.string.library_sort_artist
        SortOrder.RecentlyAdded -> R.string.library_sort_recently_added
    },
)

@Composable
private fun AlbumSortOrder.label(): String = stringResource(
    when (this) {
        AlbumSortOrder.Title -> R.string.library_sort_title
        AlbumSortOrder.Artist -> R.string.library_sort_artist
        AlbumSortOrder.Year -> R.string.library_sort_year
        AlbumSortOrder.RecentlyAdded -> R.string.library_sort_recently_added
    },
)

@Composable
private fun ArtistSortOrder.label(): String = stringResource(
    when (this) {
        ArtistSortOrder.Name -> R.string.library_sort_title
        ArtistSortOrder.RecentlyAdded -> R.string.library_sort_recently_added
        ArtistSortOrder.MostSongs -> R.string.library_sort_most_songs
    },
)
