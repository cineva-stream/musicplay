/*
 * MusicPlay (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.cinevagroup.musicplay

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.compositionLocalOf

val LocalPlayerAwareWindowInsets =
    compositionLocalOf<WindowInsets> { error("No WindowInsets provided") }
