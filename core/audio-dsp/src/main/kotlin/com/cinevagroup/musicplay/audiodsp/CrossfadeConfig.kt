/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.audiodsp

data class CrossfadeConfig(
    val durationMs: Long = 0L,
    val automixEnabled: Boolean = false,
    val preset: String = "auto",
    val gapless: Boolean = true,
    val enabled: Boolean = true,
) {
    val durationSeconds: Float
        get() = durationMs / 1000f

    val automix: Boolean
        get() = automixEnabled

    val automixTransitionPreset: String
        get() = preset
}
