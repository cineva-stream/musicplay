/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.playback.engine

import androidx.media3.exoplayer.ExoPlayer
import com.cinevagroup.musicplay.audiodsp.CrossfadeTarget
import com.cinevagroup.musicplay.playback.MusicService

internal fun MusicService.prepareNext(target: CrossfadeTarget): ExoPlayer? {
    val success = playerEngineHolder.controller.prepareNext(target)
    return if (success) transitionDeck?.player as? ExoPlayer else null
}
