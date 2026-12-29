/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.utils

import com.cinevagroup.musicplay.constants.LikeSource
import com.cinevagroup.musicplay.playback.queues.Queue
import com.cinevagroup.musicplay.spotify.SpotifyLikedSongsQueue
import com.cinevagroup.musicplay.spotify.SpotifyPlaylistQueue
import com.cinevagroup.musicplay.spotify.SpotifyTracksQueue
import com.cinevagroup.musicplay.spotify.models.SpotifyTrack

object LikeSourceResolver {

    fun extractCleanSpotifyId(rawId: String?): String? {
        if (rawId.isNullOrBlank()) return null
        return rawId
            .removePrefix("spotify:track:")
            .removePrefix("spotify:")
            .trim()
            .takeIf { it.isNotBlank() }
    }

    fun isValidSpotifyId(id: String): Boolean =
        id.length == 22 && id.all(Char::isLetterOrDigit)

    fun isSpotifyId(id: String?, isLocal: Boolean = false): Boolean {
        if (id.isNullOrBlank()) return false
        if (isLocal || id.isLocalMediaId()) return false
        if (id.startsWith("spotify:")) return true
        return isValidSpotifyId(id)
    }

    fun resolve(
        mediaId: String?,
        spotifyTrackId: String? = null,
        queue: Queue? = null,
        isLocal: Boolean = false,
    ): LikeSource {
        if (!spotifyTrackId.isNullOrBlank()) {
            return LikeSource.SPOTIFY
        }
        if (isSpotifyId(mediaId, isLocal)) {
            return LikeSource.SPOTIFY
        }
        if (queue is SpotifyLikedSongsQueue || queue is SpotifyPlaylistQueue || queue is SpotifyTracksQueue) {
            return LikeSource.SPOTIFY
        }
        return LikeSource.YTM
    }
}

fun Set<String>.isTrackLiked(track: SpotifyTrack): Boolean {
    val cleanId = LikeSourceResolver.extractCleanSpotifyId(track.id)
    if (cleanId != null) {
        if (cleanId in this) return true
        if ("spotify:$cleanId" in this) return true
        if ("spotify:track:$cleanId" in this) return true
    }
    if (track.id.isNotBlank() && track.id in this) return true
    val isrc = track.externalIds?.isrc?.trim()
    return !isrc.isNullOrBlank() && isrc in this
}
