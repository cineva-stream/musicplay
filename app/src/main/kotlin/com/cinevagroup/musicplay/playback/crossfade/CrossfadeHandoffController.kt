/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

/*
 * Copyright (C) 2026 Cineva Group <https://github.com/Cineva Group> (MusicPlay)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.cinevagroup.musicplay.playback.crossfade

import com.cinevagroup.musicplay.playback.PlaybackConstants

import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import com.cinevagroup.musicplay.audiodsp.AutomixPlan
import com.cinevagroup.musicplay.audiodsp.CrossfadeTarget
import com.cinevagroup.musicplay.audiodsp.TransitionTier
import com.cinevagroup.musicplay.extensions.metadata
import com.cinevagroup.musicplay.playback.MusicService
import com.cinevagroup.musicplay.playback.engine.ExoDeckController
import com.cinevagroup.musicplay.playback.audio.applyEffectiveVolumeImmediately
import com.cinevagroup.musicplay.playback.audio.currentEffectivePlayerVolumeForMediaId
import com.cinevagroup.musicplay.playback.audio.updateAudiblePlaybackRecovery

internal suspend fun MusicService.finishCrossfade(
    target: CrossfadeTarget,
    incomingPlayer: ExoPlayer,
    plan: AutomixPlan? = crossfadeState.activeAutomixPlan,
) {
    val targetIndex = resolveCrossfadeTargetIndex(target)
    if (targetIndex == C.INDEX_UNSET) {
        cancelCrossfade(resetVolume = true, resetPauseAtEnd = true)
        return
    }

    var handoffCompleted = false
    try {
        crossfadeState.crossfadeHandoffInProgress = true
        incomingPlayer.volume = currentEffectivePlayerVolumeForMediaId(target.mediaId).coerceIn(0f, maxSafeGainFactor)
        val userPlaybackSpeed = localPlayer.playbackParameters.takeIf { it != PlaybackParameters.DEFAULT }

        playerEngineHolder.controller.completeHandoff()

        if (plan?.tier == TransitionTier.SMART_BEATMATCH) {
            localPlayer.playbackParameters = userPlaybackSpeed ?: PlaybackParameters.DEFAULT
        }

        val targetMetadata = incomingPlayer.currentMediaItem?.metadata
            ?: runCatching { player.getMediaItemAt(targetIndex).metadata }.getOrNull()
        if (targetMetadata != null) {
            currentMediaMetadata.value = targetMetadata
        }

        refreshPlaybackNotification()
        handoffCompleted = true
    } finally {
        if (!handoffCompleted) {
            crossfadeState.crossfadeHandoffInProgress = false
            crossfadeState.isCrossfading = false
            crossfadeState.crossfadeProgress = 0f
            crossfadeState.crossfadePlaybackRequested = false
            if (isControllerInitialized) {
                (playerEngineHolder.controller as? ExoDeckController)?.cancel(resetVolume = true, resetPauseAtEnd = true)
            }
        }
    }

    crossfadeState.isCrossfading = false
    crossfadeState.crossfadeHandoffInProgress = false
    crossfadeState.crossfadeProgress = 0f
    crossfadeState.crossfadeIncomingBaseVolume = 1f
    crossfadeState.crossfadePlaybackRequested = false
    crossfadeState.activeAutomixPlan = null
    applyEffectiveVolumeImmediately()
    updateAudiblePlaybackRecovery()
    scheduleCrossfade()
}

internal suspend fun MusicService.awaitPrimaryCrossfadeHandoffReady(incomingPlayer: ExoPlayer): Boolean {
    val deadlineMs = android.os.SystemClock.elapsedRealtime() + PlaybackConstants.CROSSFADE_HANDOFF_READY_TIMEOUT_MS
    while (currentCoroutineContext().isActive && android.os.SystemClock.elapsedRealtime() < deadlineMs) {
        if (player.playbackState == Player.STATE_READY && canHandoffWithoutRebuffer(incomingPlayer)) {
            return true
        }
        if (player.playbackState == Player.STATE_IDLE || player.playbackState == Player.STATE_ENDED) {
            return false
        }
        delay(25L)
    }
    return player.playbackState == Player.STATE_READY && canHandoffWithoutRebuffer(incomingPlayer)
}
