/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */
package com.cinevagroup.musicplay.playback.engine

import com.cinevagroup.musicplay.playback.MusicService

import android.content.Context
import androidx.media3.common.MediaItem
import com.cinevagroup.musicplay.constants.PlaybackSource
import com.cinevagroup.musicplay.db.entities.FormatEntity
import com.cinevagroup.musicplay.models.MediaMetadata
import com.cinevagroup.musicplay.playback.crossfade.isSourceFullyCached
import com.cinevagroup.musicplay.playback.crossfade.isTrackFullyCached
import com.cinevagroup.musicplay.playback.crossfade.kickOffTrackAnalysis
import com.cinevagroup.musicplay.playback.resolvers.pinnedStreamFormat
import com.cinevagroup.musicplay.utils.dataStore
import com.cinevagroup.musicplay.utils.isLowDataModeActive

internal fun MusicService.getOrCreateStreamPrefetcher(): StreamPrefetcher {
    streamPrefetcher?.let { return it }
    val prefetcher = StreamPrefetcher(
        cacheSpec = PrefetchCacheSpec(
            downloadCache = downloadCache,
            extractorPlaybackUrlCache = playerEngineHolder.extractorPlaybackUrlCache,
            losslessUrlCache = playerEngineHolder.losslessUrlCache,
            remotePlaybackTrackingUrlCache = playerEngineHolder.remotePlaybackTrackingUrlCache,
            contentLengthCache = playerEngineHolder.contentLengthCache,
            audioNormalizationFactorCache = audioPolicyHolder.audioNormalizationFactorCache,
        ),
        dataSourceFactories = PrefetchDataSourceFactories(
            mediaOkHttpClient = playerEngineHolder.mediaOkHttpClient,
            extractorMediaOkHttpClient = playerEngineHolder.extractorMediaOkHttpClient,
        ),
        scope = scope,
        delegate = object : StreamPrefetcher.Delegate {
            override val context: Context get() = this@getOrCreateStreamPrefetcher
            override val isPlaying: Boolean get() = player.isPlaying
            override val nextMediaItemIndex: Int get() = player.nextMediaItemIndex
            override val mediaItemCount: Int get() = player.mediaItemCount
            override val repeatMode: Int get() = player.repeatMode
            override fun getMediaItemAt(index: Int): MediaItem? = player.getMediaItemAt(index)

            override val connectivityManager get() = this@getOrCreateStreamPrefetcher.connectivityManager
            override fun isLowDataModeActive() = this@getOrCreateStreamPrefetcher.isLowDataModeActive()
            override fun isTrackFullyCached(mediaId: String) = this@getOrCreateStreamPrefetcher.isTrackFullyCached(mediaId)
            override fun isSourceFullyCached(mediaId: String, source: PlaybackSource) = this@getOrCreateStreamPrefetcher.isSourceFullyCached(mediaId, source)
            override fun pinnedStreamFormat(mediaId: String) = this@getOrCreateStreamPrefetcher.pinnedStreamFormat(mediaId)

            override val isLowDataEnabled get() = this@getOrCreateStreamPrefetcher.isLowDataEnabled
            override val currentPlaybackSource get() = this@getOrCreateStreamPrefetcher.currentPlaybackSource
            override val preferredStreamClient get() = this@getOrCreateStreamPrefetcher.configCollector.preferredStreamClient
            override val audioQuality get() = this@getOrCreateStreamPrefetcher.configCollector.audioQuality
            override val enableMemoryCache get() = this@getOrCreateStreamPrefetcher.configCollector.enableMemoryCache

            override val database get() = this@getOrCreateStreamPrefetcher.database
            override val streamingExtractionManager get() = this@getOrCreateStreamPrefetcher.playerEngineHolder.streamingExtractionManager
            override val losslessStreamResolver get() = this@getOrCreateStreamPrefetcher.losslessStreamResolver.get()
            override val dataStore get() = this@getOrCreateStreamPrefetcher.dataStore

            override fun createTransientSong(metadata: MediaMetadata) =
                this@getOrCreateStreamPrefetcher.createTransientSongFromMedia(metadata)

            override fun calculateAudioNormalization(format: FormatEntity) =
                this@getOrCreateStreamPrefetcher.calculateAudioNormalizationFactor(format, normalizeAudio = true)

            override fun kickOffTrackAnalysis(mediaId: String, mediaItem: MediaItem?) {
                this@getOrCreateStreamPrefetcher.kickOffTrackAnalysis(mediaId, mediaItem)
            }
        },
    )
    streamPrefetcher = prefetcher
    return prefetcher
}

internal fun MusicService.cancelPrefetch() {
    streamPrefetcher?.cancelPrefetch()
}

internal fun MusicService.prefetchAround(currentIndex: Int = player.currentMediaItemIndex) {
    placeholderLookahead.onQueuePosition(currentIndex)
    getOrCreateStreamPrefetcher().prefetchAround(currentIndex)
}
