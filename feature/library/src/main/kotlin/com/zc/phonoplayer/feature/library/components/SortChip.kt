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
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.feature.library.R

/** The sort chip over Songs and Albums, with a menu of the sort orders. */
@Composable
internal fun SortChip(
    sortOrder: SortOrder,
    onSortOrderChange: (SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val label = sortOrder.label()
    val description = stringResource(R.string.library_sort_by, label)
    Box(modifier = modifier) {
        PhonoChip(
            label = label,
            onClick = { expanded = true },
            modifier = Modifier.semantics { contentDescription = description },
            icon = painterResource(PhonoIcons.Sort),
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            SortOrder.entries.forEach { order ->
                val isSelected = order == sortOrder
                DropdownMenuItem(
                    text = { Text(order.label()) },
                    onClick = {
                        expanded = false
                        onSortOrderChange(order)
                    },
                    modifier = Modifier.semantics { selected = isSelected },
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
