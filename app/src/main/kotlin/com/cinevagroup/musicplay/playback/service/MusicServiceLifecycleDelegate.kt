// MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License

@file:Suppress("DEPRECATION")

package com.cinevagroup.musicplay.playback.service

import android.app.ActivityManager
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Context.RECEIVER_EXPORTED
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.Cache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.cinevagroup.musicplay.audiodsp.CrossfadeConfig
import com.cinevagroup.musicplay.constants.PlaybackSource
import com.cinevagroup.musicplay.db.MusicDatabase
import com.cinevagroup.musicplay.db.entities.FormatEntity
import com.cinevagroup.musicplay.db.entities.Song
import com.cinevagroup.musicplay.extensions.currentMetadata
import com.cinevagroup.musicplay.lyrics.LyricsHelper
import com.cinevagroup.musicplay.lyrics.LyricsPreloadManager
import com.cinevagroup.musicplay.models.MediaMetadata
import com.cinevagroup.musicplay.models.PersistPlayerState
import com.cinevagroup.musicplay.models.PersistQueue
import com.cinevagroup.musicplay.playback.EqSettings
import com.cinevagroup.musicplay.playback.MusicService
import com.cinevagroup.musicplay.playback.audio.abandonAudioFocus
import com.cinevagroup.musicplay.playback.audio.applyEqSettingsToEffects
import com.cinevagroup.musicplay.playback.audio.calculateEffectivePlayerVolume
import com.cinevagroup.musicplay.playback.audio.currentAudioOutputDeviceSignature
import com.cinevagroup.musicplay.playback.audio.handleDeviceMuteStateChanged
import com.cinevagroup.musicplay.playback.audio.isTogetherGuestSession
import com.cinevagroup.musicplay.playback.audio.readEqSettingsFromPrefs
import com.cinevagroup.musicplay.playback.audio.releaseAudioEffects
import com.cinevagroup.musicplay.playback.audio.resolveAudioNormalizationFactor as resolveAudioNormFactor
import com.cinevagroup.musicplay.playback.audio.unregisterMuteRecoveryObserver
import com.cinevagroup.musicplay.playback.audio.updateEffectiveVolume
import com.cinevagroup.musicplay.playback.cancelCrossfade
import com.cinevagroup.musicplay.playback.crossfade.registerCacheListenerForKey
import com.cinevagroup.musicplay.playback.crossfade.unregisterAllCacheListeners
import com.cinevagroup.musicplay.playback.discord.PausedPresenceGate
import com.cinevagroup.musicplay.playback.engine.cancelPrefetch
import com.cinevagroup.musicplay.playback.host.ensurePresenceManagerInternal
import com.cinevagroup.musicplay.playback.host.requestDiscordSync
import com.cinevagroup.musicplay.playback.queue.QueuePersistenceStore
import com.cinevagroup.musicplay.playback.queue.clearPersistedQueueFiles
import com.cinevagroup.musicplay.playback.queue.readPersistentObject
import com.cinevagroup.musicplay.playback.queue.restorePersistentPlayerState
import com.cinevagroup.musicplay.playback.queue.restorePersistentQueue
import com.cinevagroup.musicplay.playback.queue.saveQueueToDisk
import com.cinevagroup.musicplay.playback.recovery.PlaybackRecoveryEngine
import com.cinevagroup.musicplay.playback.scheduleCrossfade
import com.cinevagroup.musicplay.playback.together.stopTogetherInternal
import com.cinevagroup.musicplay.together.TogetherSessionState
import com.cinevagroup.musicplay.utils.NetworkConnectivityObserver
import com.cinevagroup.musicplay.utils.ScrobbleManager
import com.cinevagroup.musicplay.utils.dataStore
import com.cinevagroup.musicplay.utils.reportException

@UnstableApi
internal class MusicServiceLifecycleDelegate(
    private val service: MusicService,
) : MusicServiceLifecycle.Delegate {
    override val dataStore: DataStore<Preferences> get() = (service as Context).dataStore
    override val player: Player get() = service.player
    override val localPlayer: ExoPlayer get() = service.localPlayer
    override val secondaryCrossfadePlayer: ExoPlayer? get() = service.secondaryCrossfadePlayer
    override val serviceBinder: IBinder get() = service.binder
    override val mediaLibrarySession: MediaLibrarySession get() = service.mediaSession

    override val playerVolume: MutableStateFlow<Float> get() = service.playerVolume
    override val normalizeFactor: MutableStateFlow<Float> get() = service.normalizeFactor
    override val audioFocusVolumeFactor: MutableStateFlow<Float> get() = service.audioFocusVolumeFactor

    override fun computeEffectivePlayerVolume(volume: Float, factor: Float, focus: Float): Float =
        service.calculateEffectivePlayerVolume(volume, factor, focus)

    override fun applyEffectiveVolume(volume: Float) = service.updateEffectiveVolume(volume)

    override fun updateAudioOffload(enabled: Boolean) = service.updateAudioOffload(enabled)

    override val currentSong: StateFlow<Song?> get() = service.currentSong
    override val isCurrentSongLiked: StateFlow<Boolean> get() = service.isCurrentSongLiked
    override val currentMediaMetadata: MutableStateFlow<MediaMetadata?> get() = service.currentMediaMetadata
    override val currentFormat: Flow<FormatEntity?> get() = service.currentFormat

    override fun updateNotification() {
        service.serviceSessionHolder.updateNotification(
            context = service,
            player = service.player,
            mediaMetadata = service.currentMediaMetadata.value ?: service.player.currentMetadata,
            hasMetadata = service.currentMediaMetadata.value != null || service.player.currentMediaItem != null,
            isLiked = service.isCurrentSongLiked.value,
        )
    }

    override fun updateCurrentMediaMetadata(metadata: MediaMetadata?) {
        service.currentMediaMetadata.value = metadata
    }

    override fun dispatchDiscordSync(reason: String, force: Boolean) =
        service.requestDiscordSync(reason = reason, force = force)

    override fun ensurePresenceManager() = service.ensurePresenceManagerInternal()

    override fun isAppInForeground(): Boolean {
        val activityManager = service.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val appProcesses = activityManager.runningAppProcesses ?: return false
        return appProcesses.any { processInfo ->
            processInfo.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND &&
                processInfo.processName == service.packageName
        }
    }

    override fun handleMediaNotificationDismissedWhilePausedInBackground() {
        service.pausedPresenceGate = PausedPresenceGate.HiddenByNotificationDismiss
        service.requestDiscordSync(reason = "notification_dismissed_while_paused_background", force = true)
    }

    override val database: MusicDatabase get() = service.database
    override val lyricsHelper: LyricsHelper get() = service.lyricsHelper

    override fun initLyricsPreloadManager() {
        service.lyricsPreloadManager = LyricsPreloadManager(
            context = service,
            database = service.database,
            networkConnectivity = service.connectivityObserver,
            lyricsHelper = service.lyricsHelper,
        )
    }

    override val desiredEqSettings: MutableStateFlow<EqSettings> get() = service.desiredEqSettings

    override fun parseEqSettings(prefs: Preferences): EqSettings = service.readEqSettingsFromPrefs(prefs)

    override fun applyEqSettings(settings: EqSettings) = service.applyEqSettingsToEffects(settings)

    override fun resolveAudioNormalizationFactor(
        mediaId: String?,
        format: FormatEntity?,
        normalizeAudio: Boolean,
    ): Float = resolveAudioNormFactor(mediaId, format, normalizeAudio)

    override var audioNormalizationEnabled: Boolean
        get() = service.audioNormalizationEnabled
        set(value) { service.audioNormalizationEnabled = value }

    override var currentPlaybackSource: PlaybackSource
        get() = service.currentPlaybackSource
        set(value) { service.currentPlaybackSource = value }

    override var isLowDataEnabled: Boolean
        get() = service.isLowDataEnabled
        set(value) { service.isLowDataEnabled = value }

    override var pauseOnDeviceMuteEnabled: Boolean
        get() = service.pauseOnDeviceMuteEnabled
        set(value) { service.pauseOnDeviceMuteEnabled = value }

    override var wasAutoPausedByDeviceMute: Boolean
        get() = service.wasAutoPausedByDeviceMute
        set(value) { service.wasAutoPausedByDeviceMute = value }

    override var deviceMutePlaybackRecoveryVolumePercent: Int
        get() = service.deviceMutePlaybackRecoveryVolumePercent
        set(value) { service.deviceMutePlaybackRecoveryVolumePercent = value }

    override fun onDeviceMuteChanged() = service.handleDeviceMuteStateChanged(playbackRequestedWhileMuted = false)

    override fun removeMuteRecoveryObserver() = service.unregisterMuteRecoveryObserver()

    override var crossfadeConfig: CrossfadeConfig
        get() = service.crossfadeState.crossfadeConfig
        set(value) { service.crossfadeState.crossfadeConfig = value }

    override var crossfadeEnabled: Boolean
        get() = service.crossfadeState.crossfadeEnabled
        set(value) { service.crossfadeState.crossfadeEnabled = value }

    override var crossfadeDurationMs: Long
        get() = service.crossfadeState.crossfadeDurationMs
        set(value) { service.crossfadeState.crossfadeDurationMs = value }

    override var crossfadeGapless: Boolean
        get() = service.crossfadeState.crossfadeGapless
        set(value) { service.crossfadeState.crossfadeGapless = value }

    override var automixEnabled: Boolean
        get() = service.crossfadeState.automixEnabled
        set(value) { service.crossfadeState.automixEnabled = value }

    override var automixTransitionPreset: String
        get() = service.crossfadeState.automixTransitionPreset
        set(value) { service.crossfadeState.automixTransitionPreset = value }

    override val togetherSessionState: StateFlow<TogetherSessionState> get() = service.togetherSessionState

    override fun schedulePlayerCrossfade() = service.scheduleCrossfade()

    override fun cancelPlayerCrossfade(resetVolume: Boolean, resetPauseAtEnd: Boolean) =
        service.cancelCrossfade(resetVolume = resetVolume, resetPauseAtEnd = resetPauseAtEnd)

    override val downloadCache: Cache get() = service.downloadCache

    override fun registerCacheListener(key: String) = service.registerCacheListenerForKey(key)

    override suspend fun performTrimPlayerCache(limitBytes: Long) =
        service.playbackRecoveryEngine.trimPlayerCacheToBytes(limitBytes)

    override var scrobbleManager: ScrobbleManager?
        get() = service.scrobbleManager
        set(value) { service.scrobbleManager = value }

    override fun createScrobbleManager(
        minSongDuration: Int,
        scrobbleDelayPercent: Float,
        scrobbleDelaySeconds: Int,
    ): ScrobbleManager = ScrobbleManager(
        service.ioScope,
        minSongDuration = minSongDuration,
        scrobbleDelayPercent = scrobbleDelayPercent,
        scrobbleDelaySeconds = scrobbleDelaySeconds,
    )

    override val playerInitialized: StateFlow<Boolean> get() = service.playerInitialized
    override val queueRestoreCompleted: MutableStateFlow<Boolean> get() = service.queueRestoreCompleted

    override var isRestoringPersistentState: Boolean
        get() = service.isRestoringPersistentState
        set(value) { service.isRestoringPersistentState = value }

    override suspend fun restorePersistentState() {
        val persistedQueue = service.readPersistentObject<PersistQueue>(QueuePersistenceStore.PERSISTENT_QUEUE_FILE)
        val persistedPlayerState =
            service.readPersistentObject<PersistPlayerState>(QueuePersistenceStore.PERSISTENT_PLAYER_STATE_FILE)
        if (persistedQueue != null || persistedPlayerState != null) service.isRestoringPersistentState = true
        var restoredQueue = false
        try {
            persistedQueue?.let { queue -> service.restorePersistentQueue(queue); restoredQueue = true }
            persistedPlayerState?.let { playerState -> service.restorePersistentPlayerState(playerState, restoredQueue) }
        } finally {
            service.isRestoringPersistentState = false
        }
    }

    override fun cancelRestoredQueueHydration() = service.cancelRestoredQueueHydration()

    override fun clearQueuePersistenceFiles() = service.clearPersistedQueueFiles()

    override fun triggerServerQueueSyncOnStartup() =
        service.serverQueueSyncCoordinator.scheduleSyncIfIdle(reason = "startup", forceCheck = true)

    override suspend fun saveQueueToStorage() = service.saveQueueToDisk(immediate = true)

    override fun captureQueueSaveAction(): (suspend () -> Unit)? = service.queuePersistenceStore.captureSaveAction()

    override fun startForegroundPlaybackService(): Boolean =
        service.serviceSessionHolder.startForegroundPlaybackService(service)

    override fun stopForegroundService() = service.serviceSessionHolder.stopForegroundService(service)

    override fun stopSelfService() = service.stopSelf()

    override fun pauseAllPlayersAndStopSelfService() = service.pauseAllPlayersAndStopSelf()

    override fun startSelfService() {
        runCatching { service.startService(Intent(service, MusicService::class.java)) }.onFailure { reportException(it) }
    }

    override fun registerBluetoothReceiver(receiver: BroadcastReceiver) {
        val filter = IntentFilter(BluetoothDevice.ACTION_ACL_CONNECTED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            service.registerReceiver(receiver, filter, RECEIVER_EXPORTED)
        } else {
            service.registerReceiver(receiver, filter)
        }
    }

    override fun unregisterBluetoothReceiver(receiver: BroadcastReceiver) {
        runCatching { service.unregisterReceiver(receiver) }
    }

    override fun registerBecomingNoisyReceiver(receiver: BroadcastReceiver) {
        ContextCompat.registerReceiver(
            service,
            receiver,
            IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }

    override fun unregisterBecomingNoisyReceiver(receiver: BroadcastReceiver) {
        runCatching { service.unregisterReceiver(receiver) }
    }

    override fun hasBluetoothConnectPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            service.checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

    override fun acquireWakeLock() {
        runCatching { service.wakeLock?.acquire() }
    }

    override fun releaseWakeLock() {
        runCatching { service.wakeLock?.release() }
    }

    override fun isWakeLockHeld(): Boolean = service.wakeLock?.isHeld == true

    override fun registerAudioDeviceCallback() =
        service.audioPolicyHolder.registerAudioDeviceCallback(service.mainLooper, service.currentAudioOutputDeviceSignature())

    override fun unregisterAudioDeviceCallback() = service.audioPolicyHolder.unregisterAudioDeviceCallback()

    override val connectivityObserver: NetworkConnectivityObserver get() = service.connectivityObserver
    override val connectivityManager: ConnectivityManager get() = service.connectivityManager
    override val playbackRecoveryEngine: PlaybackRecoveryEngine get() = service.playbackRecoveryEngine
    override val isNetworkConnected: MutableStateFlow<Boolean> get() = service.isNetworkConnected

    override fun cancelStreamPrefetch() = service.cancelPrefetch()

    override fun setDiscordServiceStopping(stopping: Boolean) {
        service.discordServiceStopping = stopping
    }

    override fun cancelEffectiveVolumeRamp() = service.audioPolicyHolder.cancelEffectiveVolumeRamp()

    override fun cancelAudioRouteRecovery() = service.audioPolicyHolder.cancelAudioRouteRecovery()

    override suspend fun stopTogether() = service.stopTogetherInternal()

    override fun abandonPlaybackAudioFocus() = service.abandonAudioFocus()

    override fun releaseServiceAudioEffects() = service.releaseAudioEffects()

    override fun releaseReserveAndTransitionDecks() = service.playerEngineHolder.releaseReserveAndTransitionDecks()

    override fun removeDjFilterFromLocalPlayer() = service.playerEngineHolder.removeDjFilterFromLocalPlayer()

    override fun removePlayerListeners() {
        service.localPlayer.removeListener(service.playerListeners.audioEffectPlayerListener)
        service.player.removeListener(service.playerListeners)
        service.player.removeListener(service.sleepTimer)
    }

    override fun releasePlayer() = service.playerEngineHolder.releasePlayer()

    override fun releaseAllCacheListeners() = service.unregisterAllCacheListeners()

    override fun cancelScopeJob() = service.scopeJob.cancel()

    override fun isTogetherHostSessionActive(): Boolean = service.configCollector.isTogetherHostSessionActive()

    override fun isTogetherSessionIdle(): Boolean = service.configCollector.isTogetherSessionIdle()

    override fun resetTogetherSessionState() = service.configCollector.resetTogetherSessionState()

    override fun isTogetherGuestSessionActive(): Boolean = service.isTogetherGuestSession()

    override fun stopAndClearPlaybackSession(clearPersistentState: Boolean) =
        service.stopAndClearPlayback(clearPersistentState)
}
