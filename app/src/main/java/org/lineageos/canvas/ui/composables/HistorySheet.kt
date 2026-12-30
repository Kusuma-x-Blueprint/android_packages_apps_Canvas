/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.canvas.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixNormal
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.lineageos.canvas.R
import org.lineageos.canvas.models.Action
import org.lineageos.canvas.models.EditMode
import org.lineageos.canvas.models.HistoryList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorySheet(
    history: HistoryList.Snapshot<Action>,
    onGoTo: (Int) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val count = history.allElements.size + 1
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = history.currentIndex + 1,
    )

    ModalBottomSheet(onDismissRequest = onDismissRequest) {
        Text(
            text = stringResource(R.string.history),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        )

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item {
                HistoryItem(
                    index = 0,
                    count = count,
                    icon = Icons.Filled.Image,
                    title = stringResource(R.string.history_original),
                    detail = null,
                    isCurrent = history.currentIndex == -1,
                    isReverted = false,
                    onClick = { onGoTo(-1) },
                )
            }

            itemsIndexed(history.allElements) { index, action ->
                HistoryItem(
                    index = index + 1,
                    count = count,
                    icon = action.icon,
                    title = stringResource(action.titleResId),
                    detail = action.detail(),
                    isCurrent = index == history.currentIndex,
                    isReverted = index > history.currentIndex,
                    onClick = { onGoTo(index) },
                )
            }
        }
    }
}

@Composable
private fun HistoryItem(
    index: Int,
    count: Int,
    icon: ImageVector,
    title: String,
    detail: String?,
    isCurrent: Boolean,
    isReverted: Boolean,
    onClick: () -> Unit,
) {
    val shape = when {
        isCurrent -> RoundedCornerShape(24.dp)
        count == 1 -> RoundedCornerShape(16.dp)
        index == 0 -> RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = 4.dp,
            bottomEnd = 4.dp,
        )
        index == count - 1 -> RoundedCornerShape(
            topStart = 4.dp,
            topEnd = 4.dp,
            bottomStart = 16.dp,
            bottomEnd = 16.dp,
        )
        else -> RoundedCornerShape(4.dp)
    }

    val containerColor = if (isCurrent) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = when {
        isCurrent -> MaterialTheme.colorScheme.onSecondaryContainer
        isReverted -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        shape = shape,
        color = containerColor,
    ) {
        ListItem(
            headlineContent = { Text(title) },
            leadingContent = { Icon(imageVector = icon, contentDescription = null) },
            supportingContent = detail?.let { { Text(it) } },
            colors = ListItemDefaults.colors(
                containerColor = Color.Transparent,
                headlineColor = contentColor,
                leadingIconColor = contentColor,
                supportingColor = contentColor,
            ),
        )
    }
}

private val Action.editMode: EditMode?
    get() = when (this) {
        is Action.Adjustment.Brightness -> EditMode.BRIGHTNESS
        is Action.Adjustment.Contrast -> EditMode.CONTRAST
        is Action.Adjustment.Saturation -> EditMode.SATURATION
        is Action.Adjustment.Warmth -> EditMode.WARMTH
        is Action.Adjustment.Tint -> EditMode.TINT
        is Action.Adjustment.Grey -> EditMode.FILTERS
        is Action.Adjustment.Sepia -> EditMode.FILTERS
        is Action.Adjustment.Preset -> EditMode.FILTERS
        is Action.Transformation.Crop -> EditMode.CROP
        is Action.Transformation.Rotation -> EditMode.ROTATION
        is Action.Transformation.Mirror -> EditMode.ROTATION
        is Action.Drawing.Marker -> EditMode.MARKER
        is Action.Drawing.Highlighter -> EditMode.HIGHLIGHTER
        is Action.Drawing.Text -> EditMode.TEXT
        is Action.Drawing.Eraser -> null
    }

private val Action.icon: ImageVector
    @Composable
    get() = editMode?.icon ?: Icons.Filled.AutoFixNormal

private val Action.titleResId: Int
    get() = when (this) {
        is Action.Adjustment.Grey -> R.string.filter_grey
        is Action.Adjustment.Sepia -> R.string.filter_sepia
        is Action.Adjustment.Preset -> preset.titleResId
        is Action.Drawing.Eraser -> R.string.history_eraser
        else -> editMode?.titleResId ?: error("No title for $this")
    }

@Composable
private fun Action.detail(): String? = when (this) {
    is Action.Adjustment.Brightness -> stringResource(R.string.adjustment_percent, value * 100)
    is Action.Adjustment.Contrast -> stringResource(R.string.adjustment_percent, value * 100)
    is Action.Adjustment.Saturation -> stringResource(R.string.adjustment_percent, value * 100)
    is Action.Adjustment.Warmth -> stringResource(R.string.adjustment_percent, value * 100)
    is Action.Adjustment.Tint -> stringResource(R.string.adjustment_percent, value * 100)
    is Action.Adjustment.Grey -> stringResource(
        R.string.adjustment_percent, (1f - saturation) * 100
    )

    is Action.Adjustment.Sepia -> stringResource(R.string.adjustment_percent, amount * 100)
    is Action.Adjustment.Preset -> stringResource(R.string.adjustment_percent, amount * 100)
    is Action.Transformation.Crop -> stringResource(
        R.string.history_crop_size, rect.width, rect.height
    )

    is Action.Transformation.Rotation -> stringResource(
        R.string.history_rotation_degrees, rotation.degrees.toInt()
    )

    is Action.Transformation.Mirror -> stringResource(
        when {
            horizontal && vertical -> R.string.history_mirror_both
            horizontal -> R.string.history_mirror_horizontal
            vertical -> R.string.history_mirror_vertical
            else -> R.string.history_mirror
        }
    )

    is Action.Drawing.Text -> text
    is Action.Drawing.Marker,
    is Action.Drawing.Highlighter,
    is Action.Drawing.Eraser -> null
}
