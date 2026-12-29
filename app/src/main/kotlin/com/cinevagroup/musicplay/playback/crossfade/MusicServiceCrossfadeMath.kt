/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.playback.crossfade

import com.cinevagroup.musicplay.playback.MusicService

import androidx.media3.common.MediaItem
import com.cinevagroup.musicplay.extensions.metadata

@Deprecated("Use com.cinevagroup.musicplay.audiodsp.effectiveCrossfadeDuration directly")
internal fun MusicService.effectiveCrossfadeDuration(duration: Long): Long? =
    com.cinevagroup.musicplay.audiodsp.effectiveCrossfadeDuration(duration, crossfadeState.crossfadeDurationMs)

@Deprecated("Use com.cinevagroup.musicplay.audiodsp.isGaplessAlbumTransition directly")
internal fun MusicService.isGaplessAlbumTransition(
    currentItem: MediaItem,
    targetItem: MediaItem,
): Boolean {
    val currentAlbum =
        currentItem.metadata
            ?.album
            ?.id
            ?.takeIf { it.isNotBlank() }
            ?: currentItem.metadata
                ?.album
                ?.title
                ?.takeIf { it.isNotBlank() }
            ?: currentItem.mediaMetadata.albumTitle
                ?.toString()
                ?.takeIf { it.isNotBlank() }
    val targetAlbum =
        targetItem.metadata
            ?.album
            ?.id
            ?.takeIf { it.isNotBlank() }
            ?: targetItem.metadata
                ?.album
                ?.title
                ?.takeIf { it.isNotBlank() }
            ?: targetItem.mediaMetadata.albumTitle
                ?.toString()
                ?.takeIf { it.isNotBlank() }
    return com.cinevagroup.musicplay.audiodsp.isGaplessAlbumTransition(currentAlbum, targetAlbum)
}

@Deprecated("Use com.cinevagroup.musicplay.audiodsp.requiredStartBufferMs directly")
internal fun MusicService.requiredCrossfadeStartBufferMs(durationMs: Long): Long =
    com.cinevagroup.musicplay.audiodsp.requiredStartBufferMs(crossfadeState.crossfadeDurationMs)
