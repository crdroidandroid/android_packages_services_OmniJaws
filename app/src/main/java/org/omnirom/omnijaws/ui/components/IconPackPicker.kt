/*
 * SPDX-FileCopyrightText: crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */
package org.omnirom.omnijaws.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import org.omnirom.omnijaws.R
import org.omnirom.omnijaws.ui.IconPackItem

private val PREVIEW_ICON_SIZE = 36.dp
private val CARD_RADIUS = 20.dp
private val CARD_RADIUS_SELECTED = 32.dp
private const val MORE_PACKS_QUERY = "chronus icon pack"

@Composable
fun IconPackPreference(
    packs: List<IconPackItem>,
    selected: String,
    onSelect: (String) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    val title = stringResource(R.string.omnijaws_weather_icon_pack_title)
    val current = packs.firstOrNull { it.value == selected }

    ClickablePreference(
        title = title,
        summary = current?.label,
        icon = R.drawable.ic_palette,
        iconDrawable = current?.previews?.firstOrNull(),
        onClick = { showPicker = true }
    )

    if (showPicker) {
        IconPackPickerDialog(
            title = title,
            packs = packs,
            selected = selected,
            onSelect = {
                onSelect(it)
                showPicker = false
            },
            onDismiss = { showPicker = false }
        )
    }
}

@Composable
fun IconPackPickerDialog(
    title: String,
    packs: List<IconPackItem>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val initialIndex = remember(packs, selected) {
        packs.indexOfFirst { it.value == selected }.coerceAtLeast(0)
    }
    val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = initialIndex)
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.width(dialogWidth()),
        title = {
            Text(text = title, style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = gridState,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .heightIn(max = 480.dp)
                    .selectableGroup()
            ) {
                items(packs, key = { it.value }) { pack ->
                    IconPackCard(
                        pack = pack,
                        selected = pack.value == selected,
                        onClick = { onSelect(pack.value) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                openStoreSearch(context)
                onDismiss()
            }) {
                OmniJawsIcon(
                    id = R.drawable.ic_add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.omnijaws_weather_icon_pack_more))
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    )
}

private fun openStoreSearch(context: Context) {
    val query = Uri.encode(MORE_PACKS_QUERY)
    val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=$query&c=apps"))
    val web = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://play.google.com/store/search?q=$query&c=apps")
    )
    try {
        context.startActivity(market)
    } catch (e: ActivityNotFoundException) {
        try {
            context.startActivity(web)
        } catch (ignored: ActivityNotFoundException) {
        }
    }
}

@Composable
private fun IconPackCard(pack: IconPackItem, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val motion = spring<Dp>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
    val radius by animateDpAsState(
        targetValue = if (selected) CARD_RADIUS_SELECTED else CARD_RADIUS,
        animationSpec = motion,
        label = "iconPackRadius"
    )
    val container by animateColorAsState(
        targetValue = if (selected) colors.secondaryContainer else colors.surfaceContainer,
        label = "iconPackContainer"
    )
    val content = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant
    val shape = RoundedCornerShape(radius)

    Surface(
        shape = shape,
        color = container,
        border = if (selected) BorderStroke(2.dp, colors.primary) else null,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    ) {
        Box {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 16.dp)
            ) {
                // 2x2 preview of distinct conditions
                pack.previews.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { icon -> PreviewIcon(icon) }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = pack.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = content,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (selected) {
                OmniJawsIcon(
                    id = R.drawable.ic_check_circle,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun PreviewIcon(icon: Drawable?) {
    if (icon != null) {
        Image(
            painter = rememberDrawablePainter(icon),
            contentDescription = null,
            modifier = Modifier.size(PREVIEW_ICON_SIZE)
        )
    } else {
        Spacer(modifier = Modifier.size(PREVIEW_ICON_SIZE))
    }
}
