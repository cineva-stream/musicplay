/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.utils

import android.content.Context
import androidx.compose.runtime.Composable
import com.cinevagroup.musicplay.constants.EnableLosslessKey
import com.cinevagroup.musicplay.constants.EnableMonochromeKey
import com.cinevagroup.musicplay.constants.EnableQobuzKey
import com.cinevagroup.musicplay.constants.PlaybackSource
import com.cinevagroup.musicplay.constants.PlaybackSourceKey
import com.cinevagroup.musicplay.constants.QobuzAppIdKey
import com.cinevagroup.musicplay.constants.QobuzAppSecretKey
import com.cinevagroup.musicplay.constants.QobuzConnectedEmailKey
import com.cinevagroup.musicplay.constants.QobuzUserAuthTokenKey
import com.cinevagroup.musicplay.extensions.toEnum

@Composable
fun rememberCanDownloadFlac(): Boolean {
    val (enableLossless) = rememberPreference(EnableLosslessKey, false)
    val (playbackSource) = rememberEnumPreference(PlaybackSourceKey, PlaybackSource.YT_MUSIC)
    val (enableMonochrome) = rememberPreference(EnableMonochromeKey, true)
    val (enableQobuz) = rememberPreference(EnableQobuzKey, true)
    val (qobuzAppId) = rememberPreference(QobuzAppIdKey, "")
    val (qobuzAppSecret) = rememberPreference(QobuzAppSecretKey, "")
    val (qobuzUserAuthToken) = rememberPreference(QobuzUserAuthTokenKey, "")
    val (qobuzConnectedEmail) = rememberPreference(QobuzConnectedEmailKey, "")

    return isLosslessEnabled(enableLossless, playbackSource) &&
        hasConfiguredLosslessBackend(
            enableMonochrome = enableMonochrome,
            enableQobuz = enableQobuz,
            qobuzAppId = qobuzAppId,
            qobuzAppSecret = qobuzAppSecret,
            qobuzUserAuthToken = qobuzUserAuthToken,
            qobuzConnectedEmail = qobuzConnectedEmail,
        )
}

fun hasConfiguredLosslessBackend(
    enableMonochrome: Boolean,
    enableQobuz: Boolean,
    qobuzAppId: String,
    qobuzAppSecret: String,
    qobuzUserAuthToken: String,
    qobuzConnectedEmail: String,
): Boolean {
    val hasManualTriple =
        qobuzAppId.isNotBlank() &&
            qobuzAppSecret.isNotBlank() &&
            qobuzUserAuthToken.isNotBlank()
    val hasQobuz = enableQobuz && (hasManualTriple || qobuzConnectedEmail.isNotBlank())
    return enableMonochrome || hasQobuz
}

fun isLosslessEnabled(
    enableLossless: Boolean,
    playbackSource: PlaybackSource,
): Boolean = enableLossless || playbackSource == PlaybackSource.FLAC

suspend fun Context.isLosslessEnabled(): Boolean {
    val enableLossless = dataStore.getAsync(EnableLosslessKey, false)
    val playbackSource =
        dataStore
            .getAsync(PlaybackSourceKey, PlaybackSource.YT_MUSIC.name)
            .toEnum(PlaybackSource.YT_MUSIC)
    if (!isLosslessEnabled(enableLossless, playbackSource)) return false

    val enableMonochrome = dataStore.getAsync(EnableMonochromeKey, true)
    val enableQobuz = dataStore.getAsync(EnableQobuzKey, true)
    val qobuzAppId = dataStore.getAsync(QobuzAppIdKey, "")
    val qobuzAppSecret = dataStore.getAsync(QobuzAppSecretKey, "")
    val qobuzUserAuthToken = dataStore.getAsync(QobuzUserAuthTokenKey, "")
    val qobuzConnectedEmail = dataStore.getAsync(QobuzConnectedEmailKey, "")
    return hasConfiguredLosslessBackend(
        enableMonochrome = enableMonochrome,
        enableQobuz = enableQobuz,
        qobuzAppId = qobuzAppId,
        qobuzAppSecret = qobuzAppSecret,
        qobuzUserAuthToken = qobuzUserAuthToken,
        qobuzConnectedEmail = qobuzConnectedEmail,
    )
}
