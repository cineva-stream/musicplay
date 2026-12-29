/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.utils.resolver.fetcher

import android.net.ConnectivityManager
import com.cinevagroup.musicplay.cipher.CipherTrace
import com.cinevagroup.musicplay.constants.AudioQuality
import com.cinevagroup.musicplay.innertube.PlaybackAuthState
import com.cinevagroup.musicplay.innertube.YouTube
import com.cinevagroup.musicplay.innertube.models.YouTubeClient.Companion.VISIONOS
import com.cinevagroup.musicplay.innertube.models.response.PlayerResponse
import com.cinevagroup.musicplay.utils.PlaybackErrorMapper
import com.cinevagroup.musicplay.utils.StreamUrlCache
import com.cinevagroup.musicplay.utils.YTPlayerUtils.PlaybackData
import com.cinevagroup.musicplay.utils.getPlaybackPlayerResponseOrNull
import com.cinevagroup.musicplay.utils.resolver.PlaybackClientSelector
import com.cinevagroup.musicplay.utils.resolver.PlaybackFormatSelector
import com.cinevagroup.musicplay.utils.resolver.PinnedStreamFormat
import com.cinevagroup.musicplay.utils.resolver.PlaybackStreamUrlDecipher
import timber.log.Timber

internal object VisionOsFastPathResolver {
    private const val TAG = "VisionOsFastPathResolver"

    suspend fun tryVisionOsFastPath(
        videoId: String,
        playlistId: String?,
        audioQuality: AudioQuality,
        connectivityManager: ConnectivityManager,
        networkMetered: Boolean?,
        pinnedFormat: PinnedStreamFormat?,
        signatureTimestamp: Int?,
        authState: PlaybackAuthState,
        canUseLoggedInPlayback: Boolean,
        fetchAttemptId: Long,
        fetchStartNanos: Long,
        preferMp4: Boolean = false,
    ): PlaybackData? {
        val fastPathStartNanos = com.cinevagroup.musicplay.playback.PlaybackTiming.nowNanos()
        com.cinevagroup.musicplay.playback.PlaybackTiming.log(
            "FAST_PATH_START",
            attemptId = fetchAttemptId,
            mediaId = videoId,
            startNanos = fastPathStartNanos,
            extra = "status=START client=VISIONOS",
        )

        var fallbackReason = "unknown"
        try {
            val response =
                YouTube
                    .player(
                        videoId = videoId,
                        playlistId = playlistId,
                        client = VISIONOS,
                        signatureTimestamp = signatureTimestamp,
                        setLogin = canUseLoggedInPlayback,
                        authState = authState,
                    ).getPlaybackPlayerResponseOrNull(videoId, authState)

            if (response == null) {
                fallbackReason = "null_response"
            } else if (response.playabilityStatus.status != "OK") {
                val reason = response.playabilityStatus.reason.orEmpty()
                fallbackReason = when {
                    PlaybackErrorMapper.isBotDetectionError(reason) -> "bot_detection"
                    PlaybackErrorMapper.isLoginRecoveryError(reason) -> "login_recovery"
                    else -> "status_${response.playabilityStatus.status}"
                }
            } else if ((response.videoDetails?.lengthSeconds?.toLongOrNull() ?: 0L) <= 0L) {
                fallbackReason = "invalid_duration"
            } else {
                val expectedDurationMs = (response.videoDetails?.lengthSeconds?.toLongOrNull() ?: 0L) * 1000L
                val isMetered = networkMetered ?: connectivityManager.isActiveNetworkMetered
                val candidates =
                    PlaybackFormatSelector.selectAudioFormatCandidates(
                        response,
                        audioQuality,
                        isMetered,
                        pinnedFormat,
                        preferMp4 = preferMp4,
                    )

                if (candidates.isEmpty()) {
                    fallbackReason = "no_audio_candidates"
                } else {
                    var selectedFormat: PlayerResponse.StreamingData.Format? = null
                    var selectedUrl: String? = null

                    for (candidate in candidates) {
                        if (PlaybackFormatSelector.isLikelyPreview(candidate, expectedDurationMs)) continue
                        if (PlaybackFormatSelector.shouldSkipCipheredWebCandidate(VISIONOS, candidate, authState)) continue

                        val cached = StreamUrlCache.getValidCachedStreamUrl(videoId, authState.fingerprint)
                        val candidateUrl =
                            if (cached != null && cached.itag == candidate.itag) {
                                cached.url
                            } else {
                                PlaybackStreamUrlDecipher.findUrlOrNull(candidate, videoId, VISIONOS, authState)
                            } ?: continue

                        selectedFormat = candidate
                        selectedUrl = candidateUrl
                        break
                    }

                    if (selectedFormat == null || selectedUrl == null) {
                        fallbackReason = "no_playable_url"
                    } else {
                        val streamExpiresInSeconds =
                            StreamUrlCache.resolveExpireSeconds(
                                apiExpire = response.streamingData?.expiresInSeconds,
                                streamUrl = selectedUrl,
                            )

                        StreamUrlCache.putCachedStreamUrl(
                            mediaId = videoId,
                            url = selectedUrl,
                            itag = selectedFormat.itag,
                            expiresInSeconds = streamExpiresInSeconds,
                            authFingerprint = authState.fingerprint,
                        )

                        val formatType = when {
                            selectedFormat.url != null -> "DIRECT"
                            selectedFormat.signatureCipher != null -> "SIGNATURE_CIPHER"
                            else -> "OTHER"
                        }
                        CipherTrace.log("VISIONOS_SUCCESS", "itag=${selectedFormat.itag} format=$formatType")

                        com.cinevagroup.musicplay.playback.PlaybackTiming.log(
                            "FAST_PATH_SUCCESS",
                            attemptId = fetchAttemptId,
                            mediaId = videoId,
                            startNanos = fastPathStartNanos,
                            extra = "status=OK itag=${selectedFormat.itag}",
                        )
                        com.cinevagroup.musicplay.playback.PlaybackTiming.log(
                            "FAST_PATH_TOTAL",
                            attemptId = fetchAttemptId,
                            mediaId = videoId,
                            startNanos = fastPathStartNanos,
                            extra = "status=SUCCESS",
                        )
                        com.cinevagroup.musicplay.playback.PlaybackTiming.log(
                            "FINAL_CLIENT_USED",
                            attemptId = fetchAttemptId,
                            mediaId = videoId,
                            startNanos = fetchStartNanos,
                            extra = "client=${PlaybackClientSelector.describeClient(VISIONOS)} itag=${selectedFormat.itag}",
                        )

                        return PlaybackData(
                            response.playerConfig?.audioConfig,
                            response.videoDetails,
                            response.playbackTracking,
                            selectedFormat,
                            selectedUrl,
                            streamExpiresInSeconds,
                            authState.fingerprint,
                        )
                    }
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            Timber.tag(TAG).w(e, "VISIONOS fast path encountered unexpected error for %s", videoId)
            fallbackReason = "exception_${e.javaClass.simpleName}"
        }

        com.cinevagroup.musicplay.playback.PlaybackTiming.log(
            "FAST_PATH_FALLBACK",
            attemptId = fetchAttemptId,
            mediaId = videoId,
            startNanos = fastPathStartNanos,
            extra = "status=FALLBACK reason=$fallbackReason",
        )
        com.cinevagroup.musicplay.playback.PlaybackTiming.log(
            "FAST_PATH_TOTAL",
            attemptId = fetchAttemptId,
            mediaId = videoId,
            startNanos = fastPathStartNanos,
            extra = "status=FALLBACK",
        )
        return null
    }
}
