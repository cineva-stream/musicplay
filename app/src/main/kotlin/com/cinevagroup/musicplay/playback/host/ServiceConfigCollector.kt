/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:Suppress("DEPRECATION")

package com.cinevagroup.musicplay.playback.host

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.cinevagroup.musicplay.constants.AudioQuality
import com.cinevagroup.musicplay.constants.AudioQualityKey
import com.cinevagroup.musicplay.constants.MemoryCacheToggleKey
import com.cinevagroup.musicplay.constants.PlaybackSource
import com.cinevagroup.musicplay.constants.PlaybackSourceKey
import com.cinevagroup.musicplay.constants.PlayerStreamClient
import com.cinevagroup.musicplay.constants.PlayerStreamClientKey
import com.cinevagroup.musicplay.constants.SpotifySyncLikesKey
import com.cinevagroup.musicplay.constants.UseSpotifyHomeKey
import com.cinevagroup.musicplay.utils.StreamUrlCache
import com.cinevagroup.musicplay.constants.TogetherClientIdKey
import com.cinevagroup.musicplay.db.MusicDatabase
import com.cinevagroup.musicplay.db.entities.FormatEntity
import com.cinevagroup.musicplay.db.entities.Song
import com.cinevagroup.musicplay.extensions.toEnum
import com.cinevagroup.musicplay.models.MediaMetadata
import com.cinevagroup.musicplay.spotify.SpotifyPlaceholders
import com.cinevagroup.musicplay.utils.LikeSourceResolver
import com.cinevagroup.musicplay.utils.isLocalMediaId
import com.cinevagroup.musicplay.playback.EqSettings
import com.cinevagroup.musicplay.playback.resolvers.formatForSource
import com.cinevagroup.musicplay.together.ControlAction
import com.cinevagroup.musicplay.together.TogetherClient
import com.cinevagroup.musicplay.together.TogetherClock
import com.cinevagroup.musicplay.together.TogetherOnlineHost
import com.cinevagroup.musicplay.together.TogetherRole
import com.cinevagroup.musicplay.together.TogetherServer
import com.cinevagroup.musicplay.together.TogetherSessionState
import com.cinevagroup.musicplay.utils.enumPreference
import com.cinevagroup.musicplay.utils.getAsync
import com.cinevagroup.musicplay.utils.preference
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
internal class ServiceConfigCollector(
    private val context: Context,
    private val scope: CoroutineScope,
    private val database: MusicDatabase,
    private val dataStore: DataStore<Preferences>,
    private val actualPlaybackSources: StateFlow<Map<String, PlaybackSource>> = MutableStateFlow(emptyMap()),
) {
    val audioQuality by enumPreference(
        context,
        AudioQualityKey,
        AudioQuality.AUTO,
    )
    val preferredStreamClient by enumPreference(
        context,
        PlayerStreamClientKey,
        PlayerStreamClient.ANDROID_VR,
    )
    val enableMemoryCache by preference(
        context,
        MemoryCacheToggleKey,
        true,
    )

    init {
        scope.launch(Dispatchers.IO) {
            dataStore.data
                .map { it[AudioQualityKey] }
                .distinctUntilChanged()
                .drop(1)
                .collect {
                    StreamUrlCache.clearStreamUrls()
                }
        }
    }

    val currentMediaMetadata = MutableStateFlow<MediaMetadata?>(null)

    val currentSong: StateFlow<Song?> =
        currentMediaMetadata
            .flatMapLatest { mediaMetadata ->
                if (mediaMetadata == null) {
                    kotlinx.coroutines.flow.flowOf(null)
                } else {
                    val cleanSpotifyId = LikeSourceResolver.extractCleanSpotifyId(mediaMetadata.spotifyTrackId ?: mediaMetadata.id)
                    database.songByMetadata(
                        songId = mediaMetadata.id,
                        spotifyId = cleanSpotifyId,
                        isrc = mediaMetadata.isrc?.takeIf { it.isNotBlank() },
                    )
                }
            }.flowOn(Dispatchers.IO)
            .stateIn(scope, SharingStarted.Lazily, null)

    private val likeModeFlow: Flow<Pair<Boolean, Boolean>> =
        dataStore.data
            .map { prefs -> (prefs[UseSpotifyHomeKey] ?: false) to (prefs[SpotifySyncLikesKey] ?: false) }
            .distinctUntilChanged()

    val isCurrentSongLiked: StateFlow<Boolean> =
        combine(currentSong, currentMediaMetadata, likeModeFlow) { song, mediaMetadata, (useSpotifyHome, syncSpotifyLikes) ->
            val source = mediaMetadata?.let {
                LikeSourceResolver.resolve(
                    mediaId = it.id,
                    spotifyTrackId = it.spotifyTrackId,
                    isLocal = song?.song?.isLocal ?: it.id.isLocalMediaId(),
                )
            }
            song?.song?.effectiveLiked(useSpotifyHome, syncSpotifyLikes, source) == true
        }.distinctUntilChanged()
            .stateIn(scope, SharingStarted.Lazily, false)

    val currentFormat: Flow<FormatEntity?> =
        combine(
            currentMediaMetadata,
            dataStore.data.map { it[PlaybackSourceKey]?.toEnum(PlaybackSource.YT_MUSIC) ?: PlaybackSource.YT_MUSIC },
            actualPlaybackSources,
        ) { metadata, selectedSource, actualSources ->
            val id = metadata?.id
            if (id == null) {
                null
            } else {
                val effective = actualSources[id] ?: selectedSource
                id to effective
            }
        }.distinctUntilChanged().flatMapLatest { target ->
            if (target == null) {
                kotlinx.coroutines.flow.flowOf(null)
            } else {
                val rawId = target.first
                val resolvedId =
                    if (SpotifyPlaceholders.isPlaceholder(rawId)) {
                        val ytId = SpotifyPlaceholders.youtubeIdFor(rawId)
                        if (ytId != rawId) {
                            ytId
                        } else {
                            val cleanSpotifyId = LikeSourceResolver.extractCleanSpotifyId(rawId) ?: rawId
                            database.getSpotifyMatch(cleanSpotifyId)?.youtubeId
                                ?: database.getSpotifyMatch(rawId)?.youtubeId
                                ?: rawId
                        }
                    } else {
                        rawId
                    }
                database.formatForSource(resolvedId, target.second)
            }
        }.flowOn(Dispatchers.IO)

    val desiredEqSettings =
        MutableStateFlow(
            EqSettings(
                enabled = false,
                bandLevelsMb = emptyList(),
                outputGainEnabled = false,
                outputGainMb = 0,
                bassBoostEnabled = false,
                bassBoostStrength = 0,
                virtualizerEnabled = false,
                virtualizerStrength = 0,
            ),
        )

    val togetherSessionState =
        MutableStateFlow<TogetherSessionState>(
            TogetherSessionState.Idle,
        )
    var togetherServer: TogetherServer? = null
    var togetherOnlineHost: TogetherOnlineHost? = null
    var togetherClient: TogetherClient? = null
    var togetherBroadcastJob: Job? = null
    var togetherOnlineConnectJob: Job? = null
    var togetherClientEventsJob: Job? = null
    var togetherHeartbeatJob: Job? = null
    var togetherClock: TogetherClock? = null
    var togetherSelfParticipantId: String? = null
    var togetherAuthorityParticipantId: String? = null
    var togetherLastAppliedQueueHash: String? = null
    var togetherIsOnlineSession: Boolean = false

    @Volatile
    var togetherApplyingRemote: Boolean = false

    @Volatile
    var togetherSuppressEchoUntilElapsedMs: Long = 0L

    @Volatile
    var togetherLastAppliedRoomStateSentAtElapsedMs: Long = 0L

    @Volatile
    var togetherLastRemoteAppliedPlayWhenReady: Boolean? = null

    @Volatile
    var togetherLastRemoteAppliedIndex: Int = -1

    @Volatile
    var togetherLastSentControlAtElapsedMs: Long = 0L

    @Volatile
    var togetherLastSentControlAction: ControlAction? = null

    val togetherHostId: String = "host"

    fun isTogetherApplyingRemote(): Boolean = togetherApplyingRemote

    fun isTogetherHostSessionActive(): Boolean {
        val state = togetherSessionState.value
        return state is TogetherSessionState.Hosting ||
            state is TogetherSessionState.HostingOnline ||
            (
                state is TogetherSessionState.Joined &&
                    state.role is TogetherRole.Host
            )
    }

    fun isTogetherSessionIdle(): Boolean =
        togetherSessionState.value is TogetherSessionState.Idle

    fun resetTogetherSessionState() {
        togetherSessionState.value = TogetherSessionState.Idle
    }

    suspend fun getOrCreateTogetherClientId(): String {
        val existing = dataStore.getAsync(TogetherClientIdKey)?.trim().orEmpty()
        if (existing.isNotBlank()) return existing
        val generated = UUID.randomUUID().toString()
        dataStore.edit { prefs -> prefs[TogetherClientIdKey] = generated }
        return generated
    }
}
