/*
 * SPDX-FileCopyrightText: crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */
package org.omnirom.omnijaws.widget

import org.omnirom.omnijaws.Config
import org.omnirom.omnijaws.icon.IconProvider
import org.omnirom.omnijaws.ui.IconPackItem

data class WidgetConfigureUiState(
    val iconPack: String = Config.DEFAULT_ICON_PACK,
    val iconPacks: List<IconPackItem> = emptyList(),
    val colorTheme: String = WidgetConfig.COLOR_THEME_DEFAULT.toString(),
    val bgTransparency: String = WidgetConfig.BG_TRANS_DEFAULT.toString(),
    val iconTheme: String = IconProvider.WIDGET_ICON_THEME_DEFAULT.toString(),
    /** Whether the active icon pack supports light/dark theming (mirrors IconPack.supportsThemes). */
    val showIconTheme: Boolean = false,
    val showSubLocality: Boolean = WidgetConfig.SHOW_SUB_LOCALITY_DEFAULT,
    /** Only the weather widget shows a sub-locality; the pebble widget shares this screen. */
    val supportsSubLocality: Boolean = false
)
