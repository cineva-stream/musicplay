/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.scaffold

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import com.cinevagroup.musicplay.constants.DisableBlurKey
import com.cinevagroup.musicplay.ui.component.glass.GlassState
import com.cinevagroup.musicplay.ui.component.glass.rememberGlassState
import com.cinevagroup.musicplay.utils.rememberPreference

@Immutable
internal data class ScaffoldGlassState(
    val glassState: GlassState,
    val effectiveGlassState: GlassState?,
)

@Composable
internal fun rememberScaffoldGlassState(blurNavBar: Boolean): ScaffoldGlassState {
    val (disableBlur) = rememberPreference(DisableBlurKey, false)
    val blurEnabled = blurNavBar && !disableBlur
    val glassState = rememberGlassState()

    return remember(glassState, blurEnabled) {
        ScaffoldGlassState(
            glassState = glassState,
            effectiveGlassState = if (blurEnabled) glassState else null,
        )
    }
}
