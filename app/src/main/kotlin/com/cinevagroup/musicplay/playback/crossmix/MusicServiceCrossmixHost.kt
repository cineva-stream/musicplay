// MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License

package com.cinevagroup.musicplay.playback.crossmix

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import com.cinevagroup.musicplay.audiodsp.DjFilterAudioProcessor
import com.cinevagroup.musicplay.cast.CastScreenState
import com.cinevagroup.musicplay.constants.CrossmixAlwaysMixKey
import com.cinevagroup.musicplay.constants.CrossmixLength
import com.cinevagroup.musicplay.constants.CrossmixLengthKey
import com.cinevagroup.musicplay.constants.CrossmixStuntsKey
import com.cinevagroup.musicplay.constants.CrossmixStyleAuto
import com.cinevagroup.musicplay.constants.CrossmixStyleKey
import com.cinevagroup.musicplay.constants.CrossmixTempoKey
import com.cinevagroup.musicplay.constants.CrossmixTempoMatch
import com.cinevagroup.musicplay.constants.TransitionMode
import com.cinevagroup.musicplay.constants.TransitionModeKey
import com.cinevagroup.musicplay.db.entities.LyricsEntity
import com.cinevagroup.musicplay.extensions.collect
import com.cinevagroup.musicplay.extensions.currentMetadata
import com.cinevagroup.musicplay.extensions.metadata
import com.cinevagroup.musicplay.extensions.setOffloadEnabled
import com.cinevagroup.musicplay.playback.cancelCrossfade
import com.cinevagroup.musicplay.playback.MusicService
import com.cinevagroup.musicplay.playback.PlaybackConstants
import com.cinevagroup.musicplay.playback.TransitionMarker
import com.cinevagroup.musicplay.playback.audio.applyEffectiveVolumeImmediately
import com.cinevagroup.musicplay.playback.audio.isPlayerInitialized
import com.cinevagroup.musicplay.playback.audio.playbackAudioAttributes
import com.cinevagroup.musicplay.playback.audio.reconcileAudioEffectSession
import com.cinevagroup.musicplay.playback.crossfade.kickOffTrackAnalysis
import com.cinevagroup.musicplay.playback.crossfade.kickOffUpcomingTrackAnalysis
import com.cinevagroup.musicplay.playback.crossfade.scheduleCrossfade
import com.cinevagroup.musicplay.playback.engine.ExoDeckController
import com.cinevagroup.musicplay.playback.engine.SafeTrackSelectionFactory
import com.cinevagroup.musicplay.playback.engine.createMediaSourceFactory
import com.cinevagroup.musicplay.utils.dataStore
import timber.log.Timber

@OptIn(UnstableApi::class)
internal class MusicServiceCrossmixHost(
    private val service: MusicService,
) : CrossmixDirector.Host {
    override val currentPlayer: ExoPlayer get() = service.localPlayer

    internal fun updateTransitionMarker(marker: TransitionMarker?) {
        val blocked = when (service.transitionMode) {
            TransitionMode.OFF -> true
            TransitionMode.CROSSMIX -> isCrossmixLogicallyBlocked() || service.crossfadeState.isCrossfading
            TransitionMode.CROSSFADE, TransitionMode.AUTOMIX -> !service.crossfadeState.crossfadeEnabled
        }
        service._transitionMarker.value = if (blocked) null else marker?.takeIf { it.mediaId.isNotBlank() && it.positionMs > 0L }
    }

    internal fun isCrossmixLogicallyBlocked(): Boolean =
        !service.isPlayerInitialized() ||
            service.player.repeatMode == Player.REPEAT_MODE_ONE ||
            (service.castPlaybackRepository.screenState.value as? CastScreenState.Success)?.uiState?.isConnected == true ||
            service.sleepTimer.pauseWhenSongEnd.value

    internal fun createPlayerListener(
        onActiveMediaIdChanged: (String?) -> Unit = {},
    ): Player.Listener =
        object : Player.Listener {
            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int,
            ) {
                if (reason == Player.DISCONTINUITY_REASON_SEEK) {
                    if (service.isCrossmixDirectorInitialized && service.transitionMode == TransitionMode.CROSSMIX) {
                        service.crossmixDirector.onUserSeek()
                    }
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                onActiveMediaIdChanged(mediaItem?.mediaId)
                if (service.isCrossmixDirectorInitialized && service.transitionMode == TransitionMode.CROSSMIX) {
                    service.crossmixDirector.onItemChanged()
                    service.crossmixDirector.schedule()
                }
            }

            override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
                if (service.isCrossmixDirectorInitialized && service.transitionMode == TransitionMode.CROSSMIX) {
                    service.crossmixDirector.onPlaybackParametersChanged()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (service.isCrossmixDirectorInitialized && service.transitionMode == TransitionMode.CROSSMIX) {
                    service.crossmixDirector.schedule()
                }
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (service.isCrossmixDirectorInitialized && service.transitionMode == TransitionMode.CROSSMIX) {
                    service.crossmixDirector.schedule()
                }
            }
        }

    internal fun observeTransitionSettings() {
        service.dataStore.data.map { prefs ->
            val mode = prefs[TransitionModeKey]?.let { runCatching { TransitionMode.valueOf(it) }.getOrNull() } ?: TransitionMode.OFF
            val length = prefs[CrossmixLengthKey]?.let { runCatching { CrossmixLength.valueOf(it) }.getOrNull() } ?: CrossmixLength.MEDIUM
            val tempo = prefs[CrossmixTempoKey]?.let { runCatching { CrossmixTempoMatch.valueOf(it) }.getOrNull() } ?: CrossmixTempoMatch.FULL
            val styleRaw = prefs[CrossmixStyleKey]
            val style = if (styleRaw == null || styleRaw == CrossmixStyleAuto) null else runCatching { CrossmixStyle.valueOf(styleRaw) }.getOrNull()
            val stunts = prefs[CrossmixStuntsKey] ?: true
            val alwaysMix = prefs[CrossmixAlwaysMixKey] ?: true
            mode to CrossmixSettings(length, tempo, style, stunts, alwaysMix)
        }.distinctUntilChanged()
            .collect(service.scope) { (mode, settings) ->
                service.transitionMode = mode
                service.crossmixSettings = settings
                updateTransitionMarker(null)
                when (mode) {
                    TransitionMode.CROSSMIX -> {
                        service.crossfadeState.crossfadeEnabled = false
                        service.crossfadeState.automixEnabled = false
                        service.cancelCrossfade(resetVolume = true, resetPauseAtEnd = true)
                        service.crossmixDirector.onSettingsChanged()
                    }
                    TransitionMode.CROSSFADE, TransitionMode.AUTOMIX -> {
                        service.crossmixDirector.release()
                        service._crossmixStatus.value = null
                        service.crossfadeState.crossfadeEnabled = true
                        service.crossfadeState.automixEnabled = (mode == TransitionMode.AUTOMIX)
                        service.scheduleCrossfade()
                    }
                    TransitionMode.OFF -> {
                        service.crossmixDirector.release()
                        service._crossmixStatus.value = null
                        service.crossfadeState.crossfadeEnabled = false
                        service.crossfadeState.automixEnabled = false
                        service.cancelCrossfade(resetVolume = true, resetPauseAtEnd = true)
                    }
                }
            }
    }

    override fun processorFor(player: Player): CrossmixTransitionAudioProcessor? =
        service.playerEngineHolder.crossmixProcessorFor(player)

    override fun createIncoming(index: Int, positionMs: Long, parameters: PlaybackParameters): ExoPlayer {
        val incomingDjFilter = DjFilterAudioProcessor()
        val incomingCrossmixProcessor = CrossmixTransitionAudioProcessor()
        val incomingInspector = service.createDeckStreamInspector()
        val incoming = ExoPlayer
            .Builder(service.applicationContext)
            .setMediaSourceFactory(service.createMediaSourceFactory())
            .setRenderersFactory(service.createRenderersFactory(incomingDjFilter, incomingCrossmixProcessor, incomingInspector))
            .setLoadControl(service.createPrimaryLoadControl())
            .setTrackSelector(DefaultTrackSelector(service, SafeTrackSelectionFactory()))
            .setHandleAudioBecomingNoisy(false)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .setAudioAttributes(playbackAudioAttributes(), false)
            .setSeekBackIncrementMs(5000)
            .setSeekForwardIncrementMs(5000)
            .build()
            .apply {
                setOffloadEnabled(false)
            }
        service.registerStreamInspector(incoming, incomingInspector)
        service.playerEngineHolder.djFilterByPlayer[incoming] = incomingDjFilter
        service.crossmixProcessorByPlayer[incoming] = incomingCrossmixProcessor

        val queueItems = (0 until service.player.mediaItemCount).mapNotNull {
            runCatching { service.player.getMediaItemAt(it) }.getOrNull()
        }
        incoming.setMediaItems(queueItems, index.coerceIn(0, (queueItems.size - 1).coerceAtLeast(0)), positionMs)
        incoming.repeatMode = service.localPlayer.repeatMode
        incoming.shuffleModeEnabled = service.localPlayer.shuffleModeEnabled
        runCatching { incoming.setShuffleOrder(service.localPlayer.shuffleOrder) }
        incoming.playbackParameters = parameters
        incoming.volume = service.localPlayer.volume
        incoming.playWhenReady = false
        val activeSessionId = service.localPlayer.audioSessionId
        val previousSessionId = incoming.audioSessionId
        if (activeSessionId != C.AUDIO_SESSION_ID_UNSET && activeSessionId != 0) {
            incoming.setAudioSessionId(activeSessionId)
        }
        Timber.tag(PlaybackConstants.TAG).i(
            "Crossmix createIncoming audioSessionId: %d -> %d (result=%d)",
            previousSessionId,
            activeSessionId,
            incoming.audioSessionId,
        )
        return incoming
    }

    override fun promote(incoming: ExoPlayer, outgoing: ExoPlayer) {
        outgoing.pauseAtEndOfMediaItems = true

        service.transferAudioEffects(incoming)
        incoming.repeatMode = outgoing.repeatMode
        incoming.shuffleModeEnabled = outgoing.shuffleModeEnabled
        runCatching { incoming.setShuffleOrder(outgoing.shuffleOrder) }

        service.localPlayer = incoming
        service.reconcileAudioEffectSession()
        service.publishStreamTelemetry(incoming)
        service.playerEngineHolder.dualForwardingPlayer.attachPlayer(incoming)

        val exoDeckController = service.playerEngineHolder.controller as? ExoDeckController
        if (exoDeckController != null) {
            val filter = service.djFilterFor(incoming) ?: DjFilterAudioProcessor()
            exoDeckController.promoteDeck(incoming, filter)
        }

        service.applyEffectiveVolumeImmediately()

        incoming.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (!service.crossmixDirector.isTransitioning || service.crossmixDirector.isOutgoingReleased(outgoing)) {
                    incoming.removeListener(this)
                    return
                }
                if (isPlaying) {
                    val finished = outgoing.playbackState == Player.STATE_ENDED ||
                        (outgoing.duration > 0 && outgoing.currentPosition >= outgoing.duration - 250)
                    if (!finished && !outgoing.playWhenReady) outgoing.play()
                } else {
                    if (outgoing.playWhenReady) outgoing.pause()
                }
            }
        })

        service.currentMediaMetadata.value = incoming.currentMetadata
        if (service.transitionMode == TransitionMode.CROSSMIX) {
            service.kickOffTrackAnalysis(incoming.currentMediaItem)
            service.kickOffUpcomingTrackAnalysis(incoming.currentMediaItemIndex)
        }
    }

    override fun release(outgoing: ExoPlayer) {
        service.unregisterStreamInspector(outgoing)
        runCatching {
            outgoing.stop()
            outgoing.clearMediaItems()
            outgoing.release()
        }
        service.crossmixProcessorByPlayer.remove(outgoing)
        service.playerEngineHolder.djFilterByPlayer.remove(outgoing)
    }

    override fun discard(incoming: ExoPlayer) {
        runCatching {
            incoming.stop()
            incoming.clearMediaItems()
            incoming.release()
        }
        service.crossmixProcessorByPlayer.remove(incoming)
        service.playerEngineHolder.djFilterByPlayer.remove(incoming)
    }

    override fun crossmixBlocker(): String? = when {
        service.transitionMode != TransitionMode.CROSSMIX -> "Crossfade is set to ${service.transitionMode.name.lowercase()}, not Crossmix"
        service.crossfadeState.isCrossfading -> "A plain crossfade is running"
        service.player.repeatMode == Player.REPEAT_MODE_ONE -> "Repeat one plays the song straight round"
        (service.castPlaybackRepository.screenState.value as? CastScreenState.Success)?.uiState?.isConnected == true -> "Casting: Crossmix waits until you're back"
        service.sleepTimer.pauseWhenSongEnd.value -> "The sleep timer stops after this song"
        else -> null
    }

    override fun nextIndex(): Int =
        if (service.player.repeatMode == Player.REPEAT_MODE_ONE) service.player.currentMediaItemIndex else service.player.nextMediaItemIndex

    override suspend fun lyrics(item: MediaItem): String? = withContext(Dispatchers.IO) {
        val stored = runCatching { service.database.lyrics(item.mediaId).first()?.lyrics }.getOrNull()
        if (stored != null) return@withContext stored.takeUnless { it == LyricsEntity.LYRICS_NOT_FOUND }
        val metadata = item.metadata ?: return@withContext null
        val lyrics = withTimeoutOrNull(1_500L) {
            runCatching { service.lyricsHelper.getLyrics(metadata) }.getOrNull()
        } ?: return@withContext null
        lyrics.takeUnless { it == LyricsEntity.LYRICS_NOT_FOUND }
    }

    override fun baseParameters(): PlaybackParameters = service.player.playbackParameters

    override fun onMixingChanged(mixing: Boolean) {
        service.crossmixMixing.value = mixing
    }

    override fun onStatus(status: String) {
        service._crossmixStatus.value = status
    }

    override fun albumOf(index: Int): String? {
        if (!service.crossfadeState.crossfadeGapless || index !in 0 until service.player.mediaItemCount) return null
        return service.player.getMediaItemAt(index).mediaMetadata.albumTitle?.toString()?.takeIf { it.isNotBlank() }
    }

    override fun settings(): CrossmixSettings = service.crossmixSettings

    override fun learnedStartLatencyMs(): Double? = null

    override fun onStartLatencyLearned(ms: Double) {}

    override fun kickOffAnalysis(item: MediaItem) {
        service.kickOffTrackAnalysis(item)
    }

    override fun onPlannedMarkerChanged(marker: TransitionMarker?) {
        updateTransitionMarker(marker)
    }

    override fun fallbackDurationMs(): Long =
        if (service.crossfadeState.crossfadeDurationMs > 0L) service.crossfadeState.crossfadeDurationMs else 5_000L
}
