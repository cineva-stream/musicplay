/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.audiodsp

import androidx.media3.common.Player

interface AudioDeck {
    val player: Player
    val djFilter: DjFilterAudioProcessor
    fun applyAutomation(progress: Float, plan: AutomixPlan)
    fun clearAutomation()
}
