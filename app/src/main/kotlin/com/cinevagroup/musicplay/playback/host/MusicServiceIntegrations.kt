/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.playback.host

import com.cinevagroup.musicplay.playback.discord.*
import com.cinevagroup.musicplay.playback.history.*

import com.cinevagroup.musicplay.playback.MusicService
import com.cinevagroup.musicplay.utils.dataStore

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.content.getSystemService
import androidx.media3.common.Player.REPEAT_MODE_OFF
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.analytics.PlaybackStatsListener
import androidx.media3.session.MediaNotification
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.cinevagroup.musicplay.BuildConfig
import com.cinevagroup.musicplay.cast.CastMediaItemResolver
import com.cinevagroup.musicplay.cast.CastPlaybackRepositoryLocator
import com.cinevagroup.musicplay.constants.AudioOffload
import com.cinevagroup.musicplay.constants.DiscordTokenKey
import com.cinevagroup.musicplay.constants.EnableDiscordRPCKey
import com.cinevagroup.musicplay.constants.ListenBrainzEnabledKey
import com.cinevagroup.musicplay.constants.ListenBrainzTokenKey
import com.cinevagroup.musicplay.constants.SkipSilenceKey
import com.cinevagroup.musicplay.extensions.currentMetadata
import com.cinevagroup.musicplay.models.MediaMetadata
import com.cinevagroup.musicplay.playback.audio.applyEqSettingsToEffects
import com.cinevagroup.musicplay.playback.audio.playbackAudioAttributes
import com.cinevagroup.musicplay.playback.audio.setupAudioFocusRequest
import com.cinevagroup.musicplay.playback.crossmix.CrossmixDirector
import com.cinevagroup.musicplay.playback.discord.DiscordHoldController
import com.cinevagroup.musicplay.playback.discord.DiscordPresenceApplier
import com.cinevagroup.musicplay.playback.discord.DiscordSyncOrchestrator
import com.cinevagroup.musicplay.playback.discord.DiscordSyncRequest
import com.cinevagroup.musicplay.playback.PlaybackTiming
import com.cinevagroup.musicplay.playback.engine.createMediaSourceFactory
import com.cinevagroup.musicplay.playback.engine.resolveMediaItemForCast
import com.cinevagroup.musicplay.playback.history.PlaybackHistoryStore
import com.cinevagroup.musicplay.playback.history.PlaybackHistoryTracker
import com.cinevagroup.musicplay.playback.history.remotePlaybackTrackingUrl as storeRemotePlaybackTrackingUrl
import com.cinevagroup.musicplay.playback.listeners.createMusicServicePlayerListeners
import com.cinevagroup.musicplay.playback.queue.moveInShuffleOrderInternal
import com.cinevagroup.musicplay.playback.queue.queueManager
import com.cinevagroup.musicplay.ui.screens.settings.DiscordPresenceManager
import com.cinevagroup.musicplay.ui.screens.settings.ListenBrainzManager
import com.cinevagroup.musicplay.utils.NetworkConnectivityObserver
import com.cinevagroup.musicplay.utils.get
import timber.log.Timber

internal fun MusicService.startDiscordSyncWorker() = discordSyncOrchestrator.startDiscordSyncWorker()
internal fun MusicService.requestDiscordSync(reason: String, force: Boolean = false) =
    discordSyncOrchestrator.requestDiscordSync(reason, force)
internal fun MusicService.forceDiscordSync(reason: String) = discordSyncOrchestrator.forceDiscordSync(reason)
internal fun MusicService.ensureDiscordSyncFresh(epoch: Long) = discordSyncOrchestrator.ensureDiscordSyncFresh(epoch)

internal fun MusicService.updateActiveDiscordHoldState(nextHoldState: ActiveHoldState?) =
    discordHoldController.updateActiveDiscordHoldState(nextHoldState)
internal fun MusicService.reconcileDiscordHoldTimeoutJob(previousHoldState: ActiveHoldState?, nextHoldState: ActiveHoldState?) =
    discordHoldController.reconcileDiscordHoldTimeoutJob(previousHoldState, nextHoldState)
internal fun MusicService.clearDiscordHoldState() = discordHoldController.clearDiscordHoldState()
internal fun MusicService.markLastAppliedVisiblePresence(visibleDecision: DiscordPresenceDecision.Visible) =
    discordHoldController.markLastAppliedVisiblePresence(visibleDecision)

internal suspend fun MusicService.addPendingDiscordRefreshWaiter(waiter: CompletableDeferred<Boolean>) =
    discordSyncOrchestrator.addPendingDiscordRefreshWaiter(waiter)
internal suspend fun MusicService.takePendingDiscordRefreshWaiters(): List<CompletableDeferred<Boolean>> =
    discordSyncOrchestrator.takePendingDiscordRefreshWaiters()
internal suspend fun MusicService.requeueDiscordRefreshWaiters(waiters: List<CompletableDeferred<Boolean>>) =
    discordSyncOrchestrator.requeueDiscordRefreshWaiters(waiters)
internal fun MusicService.completeDiscordRefreshWaiters(waiters: List<CompletableDeferred<Boolean>>, result: Boolean) =
    discordSyncOrchestrator.completeDiscordRefreshWaiters(waiters, result)
internal suspend fun MusicService.refreshDiscordNow(): Boolean = discordSyncOrchestrator.refreshDiscordNow()
internal suspend fun MusicService.syncDiscordStateInternal(request: DiscordSyncRequest) =
    discordSyncOrchestrator.syncDiscordStateInternal(request)

internal suspend fun MusicService.applyDiscordPresenceDecision(
    request: DiscordSyncRequest,
    resolution: DiscordPresenceResolution,
    token: String,
    song: com.cinevagroup.musicplay.db.entities.Song?,
): Boolean = DiscordPresenceApplier(this).applyDiscordPresenceDecision(request, resolution, token, song)

internal suspend fun MusicService.buildDiscordPresenceSnapshot(
    song: com.cinevagroup.musicplay.db.entities.Song?,
    isPaused: Boolean,
): DiscordPresenceSnapshot? = DiscordPresenceApplier(this).buildDiscordPresenceSnapshot(song, isPaused)

internal fun MusicService.historyThresholdMs(): Long = PlaybackHistoryTracker(this).historyThresholdMs()
internal fun MusicService.currentHistoryPlayedMs(nowElapsedMs: Long = SystemClock.elapsedRealtime()): Long =
    PlaybackHistoryTracker(this).currentHistoryPlayedMs(nowElapsedMs)
internal fun MusicService.flushCurrentHistoryPlayedTime(nowElapsedMs: Long = SystemClock.elapsedRealtime()) =
    PlaybackHistoryTracker(this).flushCurrentHistoryPlayedTime(nowElapsedMs)

internal fun MusicService.updatePendingHistoryFinalization(
    mediaId: String,
    sessionToken: Long,
    result: ImmediateHistoryResult,
) = PlaybackHistoryStore(this).updatePendingHistoryFinalization(mediaId, sessionToken, result)
internal fun MusicService.enqueueCurrentHistorySessionForFinalization() =
    PlaybackHistoryStore(this).enqueueCurrentHistorySessionForFinalization()
internal fun MusicService.popPendingHistoryFinalization(mediaId: String): PendingHistoryFinalization? =
    PlaybackHistoryStore(this).popPendingHistoryFinalization(mediaId)

internal fun MusicService.beginHistorySession(mediaId: String?, forceNew: Boolean = false) =
    PlaybackHistoryTracker(this).beginHistorySession(mediaId, forceNew)
internal fun MusicService.updateHistoryTrackingPlaybackState() = PlaybackHistoryTracker(this).updateHistoryTrackingPlaybackState()
internal fun MusicService.syncHistoryThresholdJob() = PlaybackHistoryTracker(this).syncHistoryThresholdJob()
internal fun MusicService.maybeRecordCurrentPlaybackHistory() =
    PlaybackHistoryStore(this, PlaybackHistoryTracker(this)).maybeRecordCurrentPlaybackHistory()

internal suspend fun MusicService.insertPlaybackHistoryEvent(
    mediaId: String,
    playTimeMs: Long,
    mediaMetadata: MediaMetadata?,
): Long? = PlaybackHistoryStore(this).insertPlaybackHistoryEvent(mediaId, playTimeMs, mediaMetadata)

internal suspend fun MusicService.registerRemotePlaybackHistory(mediaId: String): Boolean =
    PlaybackHistoryStore(this).registerRemotePlaybackHistory(mediaId)

internal fun com.cinevagroup.musicplay.innertube.models.response.PlayerResponse.PlaybackTracking.remotePlaybackTrackingUrl(): String? =
    storeRemotePlaybackTrackingUrl()

internal fun MusicService.notifyScrobbleManagerOnStart() =
    scrobbleManager?.onSongStart(player.currentMetadata, duration = player.duration)
internal fun MusicService.notifyScrobbleManagerOnStop() = scrobbleManager?.onSongStop()
internal fun MusicService.updateScrobbleManagerState(isPlaying: Boolean) =
    scrobbleManager?.onPlayerStateChanged(isPlaying, player.currentMetadata, duration = player.duration)

internal fun MusicService.ensurePresenceManagerInternal() {
    if (DiscordPresenceManager.isRunning() && lastPresenceToken != null) return

    scope.launch {
        if (!dataStore.get(EnableDiscordRPCKey, true)) {
            if (DiscordPresenceManager.isRunning()) {
                Timber.tag("MusicService").d("Discord RPC disabled → stopping presence manager")
                try {
                    DiscordPresenceManager.stop()
                } catch (_: Exception) {
                }
                lastPresenceToken = null
            }
            return@launch
        }

        val key: String = dataStore.get(DiscordTokenKey, "")
        if (key.isNullOrBlank()) {
            if (DiscordPresenceManager.isRunning()) {
                Timber.tag("MusicService").d("No Discord OAuth session -> stopping presence manager")
                try {
                    DiscordPresenceManager.stop()
                } catch (_: Exception) {
                }
                lastPresenceToken = null
            }
            return@launch
        }

        if (DiscordPresenceManager.isRunning() && lastPresenceToken == key) {
            return@launch
        }

        try {
            DiscordPresenceManager.stop()
            DiscordPresenceManager.start(
                context = this@ensurePresenceManagerInternal,
                token = key,
            )
            DiscordPresenceManager.setOnTransportInvalidated { reason ->
                Timber.tag(com.cinevagroup.musicplay.playback.discord.DiscordConstants.DISCORD_SYNC_TAG).w(
                    "transport invalidated reason=%s; requesting forced sync",
                    reason,
                )
                requestDiscordSync(
                    reason = "transport_invalidated:$reason",
                    force = true,
                )
            }
            Timber.tag("MusicService").d("Presence manager started")
            lastPresenceToken = key
            requestDiscordSync(
                reason = "presence_manager_started",
                force = true,
            )
        } catch (ex: Exception) {
            Timber.tag("MusicService").e(ex, "Failed to start presence manager")
        }
    }
}

internal suspend fun MusicService.handlePresenceAndListenBrainzInternal(
    mediaId: String?,
    mediaMetadata: MediaMetadata?,
    durationMs: Long,
    positionMs: Long,
    reason: String,
) {
    listenBrainzJob?.cancel()
    listenBrainzJob = scope.launch(Dispatchers.IO) {
        try {
            delay(500L)
            val song = if (mediaId != null) database.song(mediaId).first() else null
            val finalSong =
                resolvePresenceSong(
                    dbSong = song,
                    mediaMetadata = mediaMetadata,
                    durationMs = durationMs,
                ) ?: return@launch

            val lbEnabled = dataStore.get(ListenBrainzEnabledKey, false)
            val lbToken = dataStore.get(ListenBrainzTokenKey, "")
            if (lbEnabled && !lbToken.isNullOrBlank()) {
                ListenBrainzManager.submitPlayingNow(this@handlePresenceAndListenBrainzInternal, lbToken, finalSong, positionMs)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.tag("MusicService").v(e, "ListenBrainz playing_now submit failed for $reason")
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
internal fun MusicService.initializePlaybackCore(timingStartNanos: Long) {
    val localInspector = createDeckStreamInspector()
    playerListeners = createMusicServicePlayerListeners()
    val localDjFilter =
        playerEngineHolder.initializeLocalPlayer(
            context = this,
            mediaSourceFactory = createMediaSourceFactory(),
            renderersFactoryProvider = { djFilter, crossmixProcessor ->
                createRenderersFactory(djFilter, crossmixProcessor, localInspector)
            },
            loadControl = createPrimaryLoadControl(),
            audioAttributes = playbackAudioAttributes(),
            analyticsListener = PlaybackStatsListener(false, playerListeners),
            audioEffectPlayerListener = playerListeners.audioEffectPlayerListener,
        )
    registerStreamInspector(localPlayer, localInspector)
    if (BuildConfig.DEBUG) {
        PlaybackTiming.log("PLAYER_CREATED", startNanos = timingStartNanos)
    }
    castPlaybackRepository = CastPlaybackRepositoryLocator.get(this)
    val basePlayer =
        castPlaybackRepository
            .createPlayer(
                context = this,
                localPlayer = localPlayer,
                mediaItemResolver = CastMediaItemResolver(::resolveMediaItemForCast),
            )
    player =
        playerEngineHolder
            .attachDeckController(
                service = this,
                basePlayer = basePlayer,
                localDjFilter = localDjFilter,
            ).apply {
                addListener(playerListeners)
                sleepTimer = AdvancedSleepTimer(scope, this)
                addListener(sleepTimer)
                addListener(
                    crossmixHost.createPlayerListener(
                        onActiveMediaIdChanged = { mediaId ->
                            if (isMediaLibrarySessionCallbackInitialized) {
                                mediaLibrarySessionCallback.downloadUtil.activePlayingMediaId = mediaId
                            }
                        },
                    ),
                )
            }
    playerInitialized.value = true
}

@androidx.annotation.OptIn(UnstableApi::class)
internal fun MusicService.initializePlaybackIntegrations() {
    crossmixDirector = CrossmixDirector(scope = scope, host = crossmixHost)
    crossmixHost.observeTransitionSettings()
    queueManager
    widgetUpdater =
        MusicServiceWidgetUpdater(
            service = this,
            player = player,
            scope = scope,
            loadWidgetInsights = loadWidgetInsightsUseCase,
        )

    sponsorBlockPlaybackController.attach(
        player = player,
        scope = scope,
        playbackSourceProvider = { mediaId ->
            actualPlaybackSources.value[mediaId] ?: currentPlaybackSource
        },
        isTransitionActive = {
            crossfadeState.isCrossfading || crossfadeState.crossfadeHandoffInProgress || (isControllerInitialized && playerEngineHolder.controller.transitionDeck != null)
        },
    )

    audioPolicyHolder.audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        audioPolicyHolder.audioManager.setAllowedCapturePolicy(AudioAttributes.ALLOW_CAPTURE_BY_ALL)
    }
    wakeLock =
        (getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "ArchiveTune:Playback")
            .also { it.setReferenceCounted(false) }
    setupAudioFocusRequest()
}

@androidx.annotation.OptIn(UnstableApi::class)
internal fun MusicService.initializeMediaSessionAndConnectivity(
    setNotificationProvider: (MediaNotification.Provider) -> Unit,
) {
    mediaLibrarySessionCallback.apply {
        toggleLike = ::toggleLike
        toggleStartRadio = ::toggleStartRadio
        toggleLibrary = ::toggleLibrary
        moveInShuffleOrder = ::moveInShuffleOrderInternal
    }
    serviceSessionHolder.buildMediaLibrarySession(
        service = this,
        player = player,
        callback = mediaLibrarySessionCallback,
        scope = scope,
    )
    setNotificationProvider(
        serviceSessionHolder.createNotificationProvider(this),
    )

    player.repeatMode = REPEAT_MODE_OFF

    serviceSessionHolder.initSessionTokenAndController(this, MusicService::class.java)

    connectivityManager = getSystemService()!!
    connectivityObserver = NetworkConnectivityObserver(this)

    serviceLifecycle.registerBecomingNoisyReceiver()

    scope.launch {
        equalizerService.isActiveFlow.collect {
            val offloadEnabled = dataStore.get(AudioOffload, false)
            val skipSilenceEnabled = dataStore.get(SkipSilenceKey, false)
            updateAudioOffload(offloadEnabled && !skipSilenceEnabled)
            applyEqSettingsToEffects(desiredEqSettings.value)
        }
    }
}
