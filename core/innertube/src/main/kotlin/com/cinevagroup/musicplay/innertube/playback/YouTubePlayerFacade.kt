/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.innertube.playback

import io.ktor.client.statement.HttpResponse
import com.cinevagroup.musicplay.innertube.models.BrowseEndpoint
import com.cinevagroup.musicplay.innertube.models.MediaInfo
import com.cinevagroup.musicplay.innertube.models.ServerQueue
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.innertube.models.WatchEndpoint
import com.cinevagroup.musicplay.innertube.models.YouTubeClient
import com.cinevagroup.musicplay.innertube.models.response.PlayerResponse
import com.cinevagroup.musicplay.innertube.network.AuthSessionStore
import com.cinevagroup.musicplay.innertube.network.PlaybackAuthState
import com.cinevagroup.musicplay.innertube.pages.NextResult
import com.cinevagroup.musicplay.innertube.pages.RelatedPage

interface YouTubePlayerFacade {
    suspend fun player(
        videoId: String,
        playlistId: String? = null,
        client: YouTubeClient,
        signatureTimestamp: Int? = null,
        poToken: String? = null,
        setLogin: Boolean = true,
        authState: PlaybackAuthState = AuthSessionStore.currentPlaybackAuthState(),
    ): Result<PlayerResponse>

    suspend fun registerPlayback(
        playlistId: String? = null,
        playbackTracking: String,
        cpn: String = PlayerTrackingOps.newCpn(),
        authState: PlaybackAuthState = AuthSessionStore.currentPlaybackAuthState(),
    ): Result<String>

    suspend fun pingAtr(
        atrUrl: String,
        cpn: String,
        authState: PlaybackAuthState = AuthSessionStore.currentPlaybackAuthState(),
    ): Result<HttpResponse>

    suspend fun pingWatchtime(
        watchtimeUrl: String,
        cpn: String,
        seconds: Long,
        final: Boolean = false,
        authState: PlaybackAuthState = AuthSessionStore.currentPlaybackAuthState(),
    ): Result<HttpResponse>

    suspend fun next(
        endpoint: WatchEndpoint,
        continuation: String? = null,
        followAutomixPreview: Boolean = true,
    ): Result<NextResult>

    suspend fun serverQueue(): Result<ServerQueue?>

    suspend fun lyrics(endpoint: BrowseEndpoint): Result<String?>

    suspend fun related(endpoint: BrowseEndpoint): Result<RelatedPage>

    suspend fun queue(
        videoIds: List<String>? = null,
        playlistId: String? = null,
    ): Result<List<SongItem>>

    suspend fun transcript(videoId: String): Result<String>

    suspend fun visitorData(): Result<String>

    suspend fun getMediaInfo(videoId: String): Result<MediaInfo>
}
