/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.playback.service

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.cinevagroup.musicplay.utils.dataStore
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.cache.Cache
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import com.cinevagroup.musicplay.MainActivity
import com.cinevagroup.musicplay.constants.AutoSkipNextOnErrorKey
import com.cinevagroup.musicplay.constants.LosslessOnlyModeKey
import com.cinevagroup.musicplay.constants.MaxSongCacheSizeKey
import com.cinevagroup.musicplay.constants.PlaybackSource
import com.cinevagroup.musicplay.constants.SongCacheQuality
import com.cinevagroup.musicplay.constants.SongCacheQualityKey
import com.cinevagroup.musicplay.extensions.SilentHandler
import com.cinevagroup.musicplay.extensions.toEnum
import com.cinevagroup.musicplay.constants.PlayerStreamClient
import com.cinevagroup.musicplay.extensions.directorySizeBytes
import com.cinevagroup.musicplay.extensions.findNextMediaItemById
import com.cinevagroup.musicplay.innertube.YouTube
import com.cinevagroup.musicplay.playback.MusicService
import com.cinevagroup.musicplay.playback.PlaybackConstants
import com.cinevagroup.musicplay.playback.crossfade.cancelCrossfade
import com.cinevagroup.musicplay.playback.crossfade.isTrackFullyCached
import com.cinevagroup.musicplay.playback.engine.LEGACY_FLAC_CACHE_KEY_PREFIX
import com.cinevagroup.musicplay.playback.engine.STREAM_V2_FLAC_PREFIX
import com.cinevagroup.musicplay.playback.engine.extractMediaIdFromCacheKey
import com.cinevagroup.musicplay.playback.engine.flacCacheKey
import com.cinevagroup.musicplay.playback.engine.flacStreamCacheKey
import com.cinevagroup.musicplay.playback.engine.shouldBypassYouTubeResolver
import com.cinevagroup.musicplay.playback.engine.streamCacheKey
import com.cinevagroup.musicplay.playback.engine.validateLegacyCacheKeyAcrossCaches
import com.cinevagroup.musicplay.playback.engine.ytStreamCacheKey
import com.cinevagroup.musicplay.playback.recovery.PlaybackRecoveryEngine
import com.cinevagroup.musicplay.playback.resolvers.resolvePlaybackSourcePlan
import com.cinevagroup.musicplay.playback.resolvers.formatForSource
import com.cinevagroup.musicplay.playback.resolvers.getOrResolveContentLength
import com.cinevagroup.musicplay.playback.resolvers.isKeyFullyCached
import com.cinevagroup.musicplay.playback.resolvers.persistPlaybackFormat
import com.cinevagroup.musicplay.playback.resolvers.probeCompletedDownloadCache
import com.cinevagroup.musicplay.playback.resolvers.probeDiskCacheShortCircuit
import com.cinevagroup.musicplay.playback.resolvers.probeOppositeSourceDiskCache
import com.cinevagroup.musicplay.playback.resolvers.resolveArchiveTuneExtractorDataSpec
import com.cinevagroup.musicplay.playback.resolvers.resolveFlacPlaybackDataSpec
import com.cinevagroup.musicplay.playback.resolvers.resolveFromMemoryUrlPolicy
import com.cinevagroup.musicplay.playback.resolvers.resolveYtPlaybackResponse
import com.cinevagroup.musicplay.playback.resolvers.shouldBypassFlac
import com.cinevagroup.musicplay.spotify.SpotifyPlaceholders
import com.cinevagroup.musicplay.storage.StorageFolderKind
import com.cinevagroup.musicplay.storage.StorageLocationRepository
import com.cinevagroup.musicplay.utils.AuthScopedCacheValue
import com.cinevagroup.musicplay.utils.StreamUrlCache
import com.cinevagroup.musicplay.utils.get
import timber.log.Timber
import java.io.IOException
import java.io.InterruptedIOException

internal fun MusicService.resolvePlaybackDataSpec(
    dataSpec: DataSpec,
    allowCacheShortCircuit: Boolean,
    preferMp4: Boolean = false,
): DataSpec {
    if (dataSpec.uri.shouldBypassYouTubeResolver()) return dataSpec
    val mediaId = extractMediaIdFromCacheKey(dataSpec.key ?: return dataSpec)
    val startTime = android.os.SystemClock.elapsedRealtime()
    val currentSource = currentPlaybackSource

    val downloadHit = probeCompletedDownloadCache(
        dataSpec = dataSpec,
        mediaId = mediaId,
        currentSource = currentSource,
        allowCacheShortCircuit = allowCacheShortCircuit,
    )
    if (downloadHit != null) {
        Timber.tag("PlaybackTiming").i(
            "[$mediaId] DOWNLOAD CACHE HIT! Short-circuit in ${android.os.SystemClock.elapsedRealtime() - startTime}ms"
        )
        return downloadHit
    }

    if (SpotifyPlaceholders.isPlaceholder(mediaId)) {
        val youtubeId =
            try {
                SpotifyPlaceholders.resolveBlocking(mediaId, database, force = true)?.id
            } catch (e: InterruptedException) {
                throw InterruptedIOException("Placeholder match cancelled").apply { initCause(e) }
            } catch (e: CancellationException) {
                throw InterruptedIOException("Placeholder match cancelled").apply { initCause(e) }
            } catch (e: IOException) {
                if (isNetworkConnected.value) {
                    SpotifyPlaceholders.markUnmatched(mediaId)
                }
                throw PlaybackException(
                    "Network error resolving $mediaId",
                    e,
                    PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                )
            } ?: run {
                SpotifyPlaceholders.markUnmatched(mediaId)
                throw PlaybackException(
                    "No YouTube match for $mediaId",
                    null,
                    PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND,
                )
            }
        return resolvePlaybackDataSpec(
            dataSpec = dataSpec.buildUpon().setUri(youtubeId).setKey(youtubeId).build(),
            allowCacheShortCircuit = allowCacheShortCircuit,
            preferMp4 = preferMp4,
        )
    }

    Timber.tag("PlaybackTiming").i("[$mediaId] START resolvePlaybackDataSpec (allowCache=$allowCacheShortCircuit)")

    val authFingerprint = YouTube.currentPlaybackAuthState().fingerprint

    val memProbeStart = android.os.SystemClock.elapsedRealtime()
    val memoryUrl =
        if (preferMp4) {
            null
        } else {
            resolveFromMemoryUrlPolicy(
                dataSpec = dataSpec,
                mediaId = mediaId,
                authFingerprint = authFingerprint,
                effectiveSource = currentSource,
                knownContentLength = null,
                storedFormat = null,
            )
        }
    val memProbeDuration = android.os.SystemClock.elapsedRealtime() - memProbeStart

    if (memoryUrl != null) {
        val actual = when {
            memoryUrl.key?.startsWith(STREAM_V2_FLAC_PREFIX) == true || memoryUrl.key?.startsWith(LEGACY_FLAC_CACHE_KEY_PREFIX) == true -> PlaybackSource.FLAC
            else -> PlaybackSource.YT_MUSIC
        }
        setActualPlaybackSource(mediaId, actual)
        Timber.tag("PlaybackTiming").i(
            "[$mediaId] MEMORY URL HIT! Resolved in ${memProbeDuration}ms (Total: ${android.os.SystemClock.elapsedRealtime() - startTime}ms)"
        )
        return memoryUrl
    } else {
        Timber.tag("PlaybackTiming").d("[$mediaId] MEMORY URL MISS (checked in ${memProbeDuration}ms)")
    }

    val cacheProbeStart = android.os.SystemClock.elapsedRealtime()
    val diskShortCircuit = probeDiskCacheShortCircuit(
        dataSpec = dataSpec,
        mediaId = mediaId,
        currentSource = currentSource,
        storedFormat = null,
        allowCacheShortCircuit = allowCacheShortCircuit,
    )
    val cacheProbeDuration = android.os.SystemClock.elapsedRealtime() - cacheProbeStart

    if (diskShortCircuit != null) {
        val actual = when {
            diskShortCircuit.key?.startsWith(STREAM_V2_FLAC_PREFIX) == true || diskShortCircuit.key?.startsWith(LEGACY_FLAC_CACHE_KEY_PREFIX) == true -> PlaybackSource.FLAC
            else -> PlaybackSource.YT_MUSIC
        }
        setActualPlaybackSource(mediaId, actual)
        Timber.tag("PlaybackTiming").i(
            "[$mediaId] DISK CACHE HIT! Short-circuit in ${cacheProbeDuration}ms (Total: ${android.os.SystemClock.elapsedRealtime() - startTime}ms)"
        )
        return diskShortCircuit
    } else {
        Timber.tag("PlaybackTiming").d("[$mediaId] DISK CACHE MISS (checked in ${cacheProbeDuration}ms)")
    }

    if (configCollector.preferredStreamClient == PlayerStreamClient.ARCHIVETUNE_EXTRACTOR) {
        setActualPlaybackSource(mediaId, PlaybackSource.YT_MUSIC)
        val res = resolveArchiveTuneExtractorDataSpec(dataSpec = dataSpec, mediaId = mediaId)
        Timber.tag("PlaybackTiming").i("[$mediaId] EXTRACTOR RESOLVE in ${android.os.SystemClock.elapsedRealtime() - startTime}ms")
        return res
    }

    val isMeteredConnection = connectivityManager.isActiveNetworkMetered
    val lowDataEnabled = isLowDataEnabled
    val shouldBypassFlac = shouldBypassFlac(lowData = lowDataEnabled, metered = isMeteredConnection)
    val maxSongCacheSize = dataStore.get(MaxSongCacheSizeKey, 1024)
    val songCacheQuality =
        dataStore.get(SongCacheQualityKey, SongCacheQuality.SAME_AS_STREAMING.name)
            .toEnum(SongCacheQuality.SAME_AS_STREAMING)
    val isFlacFullyCached =
        if (currentSource == PlaybackSource.YT_MUSIC) {
            false
        } else {
            isKeyFullyCached(flacStreamCacheKey(mediaId), mediaId) ||
                (validateLegacyCacheKeyAcrossCaches(downloadCache, playerCache, flacCacheKey(mediaId), PlaybackSource.FLAC) &&
                    isKeyFullyCached(flacCacheKey(mediaId), mediaId))
        }
    val sourcePlan =
        resolvePlaybackSourcePlan(
            currentSource = currentSource,
            shouldBypassFlac = shouldBypassFlac,
            isFlacFullyCached = isFlacFullyCached,
            maxSongCacheSize = maxSongCacheSize,
            lowDataEnabled = lowDataEnabled,
            songCacheQuality = songCacheQuality,
        )
    val effectiveSource = sourcePlan.effectiveSource
    val cacheFlacOverride = sourcePlan.flacQualityOverride
    val cacheYtOverride = sourcePlan.ytQualityOverride

    if (!audioPolicyHolder.audioNormalizationFactorCache.containsKey(mediaId)) {
        scope.launch(Dispatchers.IO) {
            database.formatForSource(mediaId, effectiveSource).firstOrNull()?.let {
                audioPolicyHolder.audioNormalizationFactorCache[mediaId] = calculateAudioNormalizationFactor(it, normalizeAudio = true)
            }
        }
    }

    val primaryVersionedKey = streamCacheKey(mediaId, effectiveSource)
    val knownContentLength = getOrResolveContentLength(targetKey = primaryVersionedKey, mediaId = mediaId, storedFormat = null)

    if (effectiveSource == PlaybackSource.FLAC) {
        val flacStart = android.os.SystemClock.elapsedRealtime()
        val flacDataSpec = resolveFlacPlaybackDataSpec(
            dataSpec = dataSpec,
            mediaId = mediaId,
            shouldBypassFlac = shouldBypassFlac,
            currentSource = effectiveSource,
            lowDataEnabled = lowDataEnabled,
            isMeteredConnection = isMeteredConnection,
            qualityOverride = cacheFlacOverride,
        )
        if (flacDataSpec != null) {
            setActualPlaybackSource(mediaId, PlaybackSource.FLAC)
            Timber.tag("PlaybackTiming").i(
                "[$mediaId] FLAC HIT! Resolved in ${android.os.SystemClock.elapsedRealtime() - flacStart}ms (Total: ${android.os.SystemClock.elapsedRealtime() - startTime}ms)"
            )
            return flacDataSpec
        }
    }

    if (effectiveSource == PlaybackSource.FLAC && dataStore.get(LosslessOnlyModeKey, false)) {
        throw IOException("Lossless stream unavailable (FLAC-only mode)")
    }

    setActualPlaybackSource(mediaId, PlaybackSource.YT_MUSIC)

    val ytResolveStart = android.os.SystemClock.elapsedRealtime()
    val playbackData = try {
        resolveYtPlaybackResponse(
            mediaId = mediaId,
            shouldBypassFlac = shouldBypassFlac,
            isMeteredConnection = isMeteredConnection,
            qualityOverride = cacheYtOverride,
            preferMp4 = preferMp4,
        )
    } catch (e: Throwable) {
        if (e is CancellationException) throw e
        val fallbackDataSpec = probeOppositeSourceDiskCache(
            dataSpec = dataSpec,
            mediaId = mediaId,
            currentSource = currentSource,
        )
        if (fallbackDataSpec != null) {
            Timber.tag(PlaybackConstants.TAG).w(
                e,
                "[$mediaId] YT resolve failed; falling back to fully cached opposite source (${fallbackDataSpec.key})",
            )
            return fallbackDataSpec
        }
        throw e
    }
    Timber.tag("PlaybackTiming").i(
        "[$mediaId] YT RESOLVE COMPLETED in ${android.os.SystemClock.elapsedRealtime() - ytResolveStart}ms (Total: ${android.os.SystemClock.elapsedRealtime() - startTime}ms)"
    )

    val networkCacheKey = "${mediaId}_${PlaybackSource.YT_MUSIC.name}"
    val persisted = persistPlaybackFormat(
        dataSpec = dataSpec,
        mediaId = mediaId,
        networkCacheKey = networkCacheKey,
        knownContentLength = knownContentLength,
        playbackData = playbackData,
    )
    val totalTime = android.os.SystemClock.elapsedRealtime() - startTime
    Timber.tag("PlaybackTiming").i("[$mediaId] FULL RESOLVE COMPLETED in ${totalTime}ms")
    return persisted
}

internal fun MusicService.createPlaybackRecoveryEngine(): PlaybackRecoveryEngine =
    PlaybackRecoveryEngine(
        scope = scope,
        playerActions = object : PlaybackRecoveryEngine.PlayerActions {
            override val currentMediaItem: MediaItem? get() = player.currentMediaItem
            override val currentMediaItemIndex: Int get() = player.currentMediaItemIndex
            override val currentPosition: Long get() = player.currentPosition
            override val playWhenReady: Boolean get() = player.playWhenReady
            override val playbackState: Int get() = player.playbackState
            override val isPlaying: Boolean get() = player.isPlaying
            override val playbackSuppressionReason: Int get() = player.playbackSuppressionReason
            override val nextMediaItemIndex: Int get() = player.nextMediaItemIndex
            override fun findNextMediaItemById(mediaId: String): MediaItem? = player.findNextMediaItemById(mediaId)
            override fun prepare() = player.prepare()
            override fun play() = player.play()
            override fun pause() = player.pause()
            override fun stop() = player.stop()
            override fun seekTo(mediaItemIndex: Int, positionMs: Long) = player.seekTo(mediaItemIndex, positionMs)
            override fun seekTo(positionMs: Long) = player.seekTo(positionMs)
            override fun evictMediaConnectionPools() = this@createPlaybackRecoveryEngine.evictMediaConnectionPools()
            override val isCrossfading: Boolean get() = this@createPlaybackRecoveryEngine.crossfadeState.isCrossfading
            override fun cancelCrossfade(resetVolume: Boolean, resetPauseAtEnd: Boolean) =
                this@createPlaybackRecoveryEngine.cancelCrossfade(resetVolume, resetPauseAtEnd)
            override fun registerRetryAttempt(mediaId: String): Boolean =
                playbackStreamRecoveryTracker.registerRetryAttempt(mediaId)
            override fun shouldAutoSkipOnError(): Boolean =
                dataStore.get(AutoSkipNextOnErrorKey, false)
            override fun showToast(messageResId: Int) {
                val service = this@createPlaybackRecoveryEngine
                scope.launch(Dispatchers.Main + SilentHandler) {
                    Toast.makeText(service, service.getString(messageResId), Toast.LENGTH_SHORT).show()
                }
            }
        },
        cacheOps = object : PlaybackRecoveryEngine.CacheOps {
            override val playerCache: Cache get() = this@createPlaybackRecoveryEngine.playerCache
            override val downloadCache: Cache get() = this@createPlaybackRecoveryEngine.downloadCache
            override fun isTrackFullyCached(mediaId: String): Boolean = this@createPlaybackRecoveryEngine.isTrackFullyCached(mediaId)
            override fun invalidatePlaybackUrlCache(mediaId: String) = this@createPlaybackRecoveryEngine.invalidatePlaybackUrlCache(mediaId)
            override fun invalidateLosslessUrlCache(mediaId: String) = this@createPlaybackRecoveryEngine.invalidateLosslessUrlCache(mediaId)
            override fun handleStreamFailureRecovery(mediaId: String) {
                val source = actualPlaybackSources.value[mediaId] ?: currentPlaybackSource
                when (source) {
                    PlaybackSource.FLAC -> {
                        invalidateLosslessUrlCache(mediaId)
                        val v2Key = flacStreamCacheKey(mediaId)
                        val legacyKey = flacCacheKey(mediaId)
                        runCatching { playerCache.removeResource(v2Key) }
                        runCatching { playerCache.removeResource(legacyKey) }
                        runCatching { downloadCache.removeResource(v2Key) }
                        runCatching { downloadCache.removeResource(legacyKey) }
                    }
                    PlaybackSource.YT_MUSIC -> {
                        invalidatePlaybackUrlCache(mediaId)
                        removeExtractorPlaybackUrl(mediaId)
                        val v2Key = ytStreamCacheKey(mediaId)
                        runCatching { playerCache.removeResource(v2Key) }
                        val hasKnownLength = runCatching {
                            downloadCache.getContentMetadata(v2Key).get(androidx.media3.datasource.cache.ContentMetadata.KEY_CONTENT_LENGTH, -1L) > 0L
                        }.getOrDefault(false)
                        if (hasKnownLength && !isKeyFullyCached(v2Key, mediaId)) {
                            runCatching { downloadCache.removeResource(v2Key) }
                        }
                    }
                }
            }
            override fun removeExtractorPlaybackUrl(mediaId: String) {
                playerEngineHolder.extractorPlaybackUrlCache.remove(mediaId)
            }
            override fun getCachedFailedPlaybackUrl(mediaId: String, failedUrl: String): AuthScopedCacheValue? {
                return StreamUrlCache.getCachedStreamUrl(mediaId)?.takeIf { it.url == failedUrl }?.toAuthScopedCacheValue()
            }
            override fun getCachedExtractorFailedPlaybackUrl(mediaId: String, failedUrl: String): AuthScopedCacheValue? {
                return playerEngineHolder.extractorPlaybackUrlCache[mediaId]?.takeIf { it.url == failedUrl }
            }
            override fun getPlayerCacheDirectorySizeBytes(): Long {
                val cacheDir = StorageLocationRepository.cacheDirectory(this@createPlaybackRecoveryEngine, StorageFolderKind.SONG_CACHE)
                return cacheDir.directorySizeBytes()
            }
        },
        networkState = { isNetworkConnected.value },
        loginPrompt = object : PlaybackRecoveryEngine.LoginPrompt {
            override fun isAppInForeground(): Boolean = this@createPlaybackRecoveryEngine.isAppInForeground()
            override fun openLogin(mediaId: String, targetUrl: String) {
                val deepLink = "archivetune://login?url=${Uri.encode(targetUrl)}".toUri()
                val intent =
                    Intent(Intent.ACTION_VIEW, deepLink, this@createPlaybackRecoveryEngine, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    }
                runCatching {
                    startActivity(intent)
                }.onFailure {
                    Timber.e(it, "Failed to open login recovery for %s", mediaId)
                }
            }
        },
        databaseProvider = { database },
    )
