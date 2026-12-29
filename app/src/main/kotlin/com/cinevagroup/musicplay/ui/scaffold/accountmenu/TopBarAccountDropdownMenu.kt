/*
 * MusicPlay (2026) | Original work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.scaffold.accountmenu

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.component.MusicPlayPopupMenu
import com.cinevagroup.musicplay.ui.component.glass.GlassState
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions

@Composable
internal fun TopBarAccountDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    glassState: GlassState? = null,
    blurRadius: Float = SettingsDimensions.BlurRadiusDefault,
    blurNavBar: Boolean = true,
    pureBlack: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    MusicPlayPopupMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        glassState = glassState,
        blurRadius = blurRadius,
        blurNavBar = blurNavBar,
        pureBlack = pureBlack,
        paneTitle = stringResource(R.string.more_options),
        content = content,
    )
}
