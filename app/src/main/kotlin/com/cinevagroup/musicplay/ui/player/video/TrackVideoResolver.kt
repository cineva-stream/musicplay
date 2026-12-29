/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.player.video

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.cinevagroup.musicplay.constants.AutoPlayVideoModeKey
import com.cinevagroup.musicplay.constants.YouTubeVideoEnabledKey
import com.cinevagroup.musicplay.playback.video.MusicVideoResolver
import com.cinevagroup.musicplay.playback.video.ResolvedMusicVideoCounterpart
import com.cinevagroup.musicplay.playback.video.VideoStreams
import com.cinevagroup.musicplay.playback.video.YouTubeVideoModeState
import com.cinevagroup.musicplay.playback.video.resolveYouTubeVideoStreams
import com.cinevagroup.musicplay.spotify.SpotifyPlaceholders
import com.cinevagroup.musicplay.ui.state.PlayerUiState
import com.cinevagroup.musicplay.utils.rememberPreference
import timber.log.Timber

private const val TRACK_SWITCH_DEBOUNCE_MS = 500L
private val videoLookupMutex = Mutex()

@Immutable
data class TrackVideoKey(
    val trackUrl: String = "",
    val title: String = "",
    val artist: String = "",
    val durationMs: Long = 0L,
)

@Immutable
internal data class ResolvedTrackVideo(
    val omv: ResolvedMusicVideoCounterpart? = null,
    val streams: VideoStreams? = null,
    val isEnabled: Boolean = false,
) {
    val hasCandidate: Boolean get() = isEnabled && omv != null && streams != null
}

internal val LocalResolvedTrackVideo = staticCompositionLocalOf<ResolvedTrackVideo?> { null }

@Composable
internal fun rememberResolvedTrackVideo(
    state: PlayerUiState,
    forceTrackEnabled: Boolean = false,
): ResolvedTrackVideo = rememberResolvedTrackVideo(
    key = TrackVideoKey(
        trackUrl = state.trackUrl,
        title = state.title,
        artist = state.artist,
        durationMs = state.durationMs,
    ),
    forceTrackEnabled = forceTrackEnabled,
)

@Composable
internal fun rememberResolvedTrackVideo(
    key: TrackVideoKey,
    forceTrackEnabled: Boolean = false,
): ResolvedTrackVideo {
    val (youtubeVideoEnabled) = rememberPreference(YouTubeVideoEnabledKey, defaultValue = true)
    val (autoPlayVideoMode) = rememberPreference(AutoPlayVideoModeKey, defaultValue = true)

    val isTrackVideoEnabled = forceTrackEnabled || YouTubeVideoModeState.isVideoEnabledForTrack(key.trackUrl, autoPlayVideoMode)

    var resolvedOmv by remember(key.trackUrl) { mutableStateOf<ResolvedMusicVideoCounterpart?>(null) }
    var resolvedStreams by remember(key.trackUrl) { mutableStateOf<VideoStreams?>(null) }

    LaunchedEffect(key.trackUrl, youtubeVideoEnabled) {
        resolvedOmv = null
        resolvedStreams = null
        if (!youtubeVideoEnabled || key.trackUrl.isBlank()) {
            return@LaunchedEffect
        }
        delay(TRACK_SWITCH_DEBOUNCE_MS)
        val videoLookupId = SpotifyPlaceholders.youtubeIdFor(key.trackUrl)
        if (videoLookupId.isBlank() || videoLookupId.startsWith("spotify:")) {
            return@LaunchedEffect
        }
        val durationSec = (key.durationMs / 1000L).toInt().takeIf { it > 0 }
        val artists = key.artist.split(',', '&').map { it.trim() }.filter { it.isNotBlank() }
        Timber.tag("MusicPlayVideo").d("resolveOmv start track=${key.trackUrl} lookup=$videoLookupId")
        val counterpart = videoLookupMutex.withLock {
            MusicVideoResolver.resolveMusicVideo(
                songId = videoLookupId,
                title = key.title,
                artists = artists,
                durationSec = durationSec,
            )
        }
        Timber.tag("MusicPlayVideo").d("resolveOmv done track=${key.trackUrl} target=${counterpart?.targetVideoId}")
        YouTubeVideoModeState.setOmvAvailable(key.trackUrl, counterpart != null)
        resolvedOmv = counterpart
    }

    LaunchedEffect(resolvedOmv, youtubeVideoEnabled, isTrackVideoEnabled) {
        val targetId = resolvedOmv?.targetVideoId
        if (!youtubeVideoEnabled || !isTrackVideoEnabled || targetId == null) {
            resolvedStreams = null
            return@LaunchedEffect
        }
        val cached = resolvedStreams
        if (cached != null && cached.videoId == targetId && !cached.isExpired) {
            Timber.tag("MusicPlayVideo").d("resolveStreams cacheHit id=$targetId")
            return@LaunchedEffect
        }
        Timber.tag("MusicPlayVideo").d("resolveStreams start id=$targetId")
        val result = videoLookupMutex.withLock { resolveYouTubeVideoStreams(targetId) }
        result.onSuccess {
            Timber.tag("MusicPlayVideo").d("resolveStreams ok id=$targetId tracks=${it.tracks.size}")
        }.onFailure { err ->
            Timber.tag("MusicPlayVideo").w(err, "resolveStreams failed id=$targetId")
        }
        resolvedStreams = result.getOrNull()
    }

    return ResolvedTrackVideo(
        omv = resolvedOmv,
        streams = resolvedStreams,
        isEnabled = youtubeVideoEnabled && isTrackVideoEnabled,
    )
}
