/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.player.host

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.constants.FloatingToolbarBottomPadding
import com.cinevagroup.musicplay.constants.FloatingToolbarHeight
import com.cinevagroup.musicplay.constants.FloatingToolbarHorizontalPadding
import com.cinevagroup.musicplay.constants.MiniPlayerBottomSpacing
import com.cinevagroup.musicplay.constants.MiniPlayerHeight
import com.cinevagroup.musicplay.constants.MiniPlayerOnlyOffset
import com.cinevagroup.musicplay.constants.MiniPlayerWithNavBarOffset
import com.cinevagroup.musicplay.constants.NavigationBarMaxWidth

internal object PlayerDockGeometry {
    val miniPlayerHeight: Dp = MiniPlayerHeight

    fun collapsedHorizontalInset(
        availableWidth: Dp,
        useRail: Boolean,
    ): Dp {
        val centeredInset = (availableWidth - NavigationBarMaxWidth) / 2 + FloatingToolbarHorizontalPadding
        return maxOf(FloatingToolbarHorizontalPadding, centeredInset)
    }

    fun navigationBarBottomOffset(
        floatingToolbarBottomPadding: Dp,
        navigationBarHeight: Dp = FloatingToolbarHeight,
    ): Dp = floatingToolbarBottomPadding + navigationBarHeight

    fun sheetCollapsedOffset(
        safeBottomPadding: Dp,
        bottomBarHeight: Dp,
        floatingToolbarBottomPadding: Dp = safeBottomPadding + com.cinevagroup.musicplay.ui.settings.SettingsDimensions.FloatingBarBottomSpacing,
        pillHeight: Dp = FloatingToolbarHeight,
    ): Dp = floatingToolbarBottomPadding + pillHeight

    fun collapsedEndInset(
        startInset: Dp,
        availableWidth: Dp,
        pillHeight: Dp = FloatingToolbarHeight,
        isBarVisible: Boolean = true,
        isNavExpanded: Boolean = false,
        slotGap: Dp = PlayerDockDefaults.SlotGap,
    ): Dp {
        if (!isBarVisible) return startInset
        if (isNavExpanded) {
            val dockWidth = (availableWidth - startInset * 2).coerceAtLeast(pillHeight)
            return startInset + (dockWidth - pillHeight).coerceAtLeast(0.dp)
        }
        return startInset + pillHeight + slotGap
    }

    fun sheetCollapsedBound(
        bottomInset: Dp,
        shouldShowNav: Boolean,
        useRail: Boolean,
    ): Dp = bottomInset + if (shouldShowNav && !useRail) {
        MiniPlayerWithNavBarOffset
    } else {
        MiniPlayerOnlyOffset
    }

    fun reservedBottomSpace(
        bottomInset: Dp,
        floatingToolbarBottomPadding: Dp,
        shouldShowNavigationBar: Boolean,
        isMiniPlayerVisible: Boolean,
        useRail: Boolean,
    ): Dp {
        val navBottom = if (shouldShowNavigationBar && !useRail) {
            navigationBarBottomOffset(floatingToolbarBottomPadding)
        } else {
            bottomInset
        }
        val miniPlayerOffset = if (isMiniPlayerVisible) {
            MiniPlayerHeight + MiniPlayerBottomSpacing
        } else {
            0.dp
        }
        return navBottom + miniPlayerOffset
    }
}
