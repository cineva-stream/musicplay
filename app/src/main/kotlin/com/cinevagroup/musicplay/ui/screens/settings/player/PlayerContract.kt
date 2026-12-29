/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.settings.player

import androidx.compose.runtime.Immutable
import com.cinevagroup.musicplay.constants.AudioNormalizationKey
import com.cinevagroup.musicplay.constants.AudioQuality
import com.cinevagroup.musicplay.constants.AudioQualityKey
import com.cinevagroup.musicplay.constants.AutoSkipNextOnErrorKey
import com.cinevagroup.musicplay.constants.AutoStartOnBluetoothKey
import com.cinevagroup.musicplay.constants.AutomixEnabledKey
import com.cinevagroup.musicplay.constants.AutomixTransitionDuration
import com.cinevagroup.musicplay.constants.AutomixTransitionDurationKey
import com.cinevagroup.musicplay.constants.CrossfadeDurationKey
import com.cinevagroup.musicplay.constants.CrossfadeEnabledKey
import com.cinevagroup.musicplay.constants.CrossfadeGaplessKey
import com.cinevagroup.musicplay.constants.DownloadLocationUriKey
import com.cinevagroup.musicplay.constants.EnableLosslessKey
import com.cinevagroup.musicplay.constants.FlacDownloadQualityKey
import com.cinevagroup.musicplay.constants.FlacQuality
import com.cinevagroup.musicplay.constants.FlacStreamingQualityKey
import com.cinevagroup.musicplay.constants.LosslessOnlyModeKey
import com.cinevagroup.musicplay.constants.LowDataModeKey
import com.cinevagroup.musicplay.constants.MemoryCacheToggleKey
import com.cinevagroup.musicplay.constants.PauseOnDeviceMuteKey
import com.cinevagroup.musicplay.constants.PlaybackSource
import com.cinevagroup.musicplay.constants.PlaybackSourceKey
import com.cinevagroup.musicplay.constants.QobuzAppIdKey
import com.cinevagroup.musicplay.constants.QobuzAppSecretKey
import com.cinevagroup.musicplay.constants.QobuzConnectedEmailKey
import com.cinevagroup.musicplay.constants.QobuzUserAuthTokenKey
import com.cinevagroup.musicplay.constants.AutoPlayVideoModeKey
import com.cinevagroup.musicplay.constants.SkipSilenceKey
import com.cinevagroup.musicplay.constants.StopMusicOnTaskClearKey
import com.cinevagroup.musicplay.constants.TransitionMode
import com.cinevagroup.musicplay.constants.VideoKeepScreenOnKey
import com.cinevagroup.musicplay.constants.VideoQuality
import com.cinevagroup.musicplay.constants.VideoQualityKey
import com.cinevagroup.musicplay.constants.WakelockKey
import com.cinevagroup.musicplay.constants.YouTubeVideoEnabledKey
import com.cinevagroup.musicplay.viewmodels.QobuzLoginError

internal object PlayerContract {
    val PlaybackSource = PlaybackSourceKey
    val FlacStreamingQuality = FlacStreamingQualityKey
    val FlacDownloadQuality = FlacDownloadQualityKey
    val AudioQuality = AudioQualityKey
    val LowDataMode = LowDataModeKey
    val SkipSilence = SkipSilenceKey
    val AudioNormalization = AudioNormalizationKey
    val AutoSkipNextOnError = AutoSkipNextOnErrorKey
    val PauseOnDeviceMute = PauseOnDeviceMuteKey
    val AutoStartOnBluetooth = AutoStartOnBluetoothKey
    val StopMusicOnTaskClear = StopMusicOnTaskClearKey
    val Wakelock = WakelockKey
    val CrossfadeEnabled = CrossfadeEnabledKey
    val CrossfadeDuration = CrossfadeDurationKey
    val CrossfadeGapless = CrossfadeGaplessKey
    val AutomixEnabled = AutomixEnabledKey
    val AutomixTransitionDuration = AutomixTransitionDurationKey
    val EnableLossless = EnableLosslessKey
    val LosslessOnlyMode = LosslessOnlyModeKey
    val MemoryCacheToggle = MemoryCacheToggleKey
    val DownloadLocationUri = DownloadLocationUriKey
    val QobuzAppId = QobuzAppIdKey
    val QobuzAppSecret = QobuzAppSecretKey
    val QobuzUserAuthToken = QobuzUserAuthTokenKey
    val QobuzConnectedEmail = QobuzConnectedEmailKey
}

@Immutable
data class PlayerSettingsUiState(
    val playbackSource: PlaybackSource = PlaybackSource.YT_MUSIC,
    val losslessOnlyMode: Boolean = false,
    val flacStreamingQuality: FlacQuality = FlacQuality.CD,
    val flacDownloadQuality: FlacQuality = FlacQuality.HI_RES,
    val audioQuality: AudioQuality = AudioQuality.AUTO,
    val lowDataMode: Boolean = true,
    val skipSilence: Boolean = false,
    val audioNormalization: Boolean = true,
    val autoSkipNextOnError: Boolean = false,
    val pauseOnDeviceMute: Boolean = false,
    val autoStartOnBluetooth: Boolean = false,
    val stopMusicOnTaskClear: Boolean = false,
    val wakelockEnabled: Boolean = false,
    val crossfadeEnabled: Boolean = false,
    val crossfadeDurationSeconds: Float = 5f,
    val crossfadeGapless: Boolean = true,
    val automixEnabled: Boolean = false,
    val automixTransitionDuration: AutomixTransitionDuration = AutomixTransitionDuration.AUTO,
    val transitionMode: TransitionMode = TransitionMode.OFF,
    val memoryCacheToggle: Boolean = false,
    val downloadLocationUri: String = "",
    val flacFolderPath: String? = null,
    val qobuzAppId: String = "",
    val qobuzAppSecret: String = "",
    val qobuzUserAuthToken: String = "",
    val qobuzConnectedEmail: String = "",
    val qobuzLoginLoading: Boolean = false,
    val qobuzLoginError: QobuzLoginError? = null,
    val youtubeVideoEnabled: Boolean = true,
    val videoQuality: VideoQuality = VideoQuality.AUTO,
    val autoPlayVideoMode: Boolean = true,
    val videoKeepScreenOn: Boolean = true,
)

@Immutable
data class PlayerSettingsUiActions(
    val onNavigateUp: () -> Unit = {},
    val onNavigateHome: () -> Unit = {},
    val onPlaybackSourceChange: (PlaybackSource) -> Unit = {},
    val onEnableLosslessChange: (Boolean) -> Unit = {},
    val onLosslessOnlyModeChange: (Boolean) -> Unit = {},
    val onFlacStreamingQualityChange: (FlacQuality) -> Unit = {},
    val onFlacDownloadQualityChange: (FlacQuality) -> Unit = {},
    val onAudioQualityChange: (AudioQuality) -> Unit = {},
    val onLowDataModeChange: (Boolean) -> Unit = {},
    val onSkipSilenceChange: (Boolean) -> Unit = {},
    val onAudioNormalizationChange: (Boolean) -> Unit = {},
    val onAutoSkipNextOnErrorChange: (Boolean) -> Unit = {},
    val onPauseOnDeviceMuteChange: (Boolean) -> Unit = {},
    val onAutoStartOnBluetoothChange: (Boolean) -> Unit = {},
    val onStopMusicOnTaskClearChange: (Boolean) -> Unit = {},
    val onWakelockChange: (Boolean) -> Unit = {},
    val onCrossfadeEnabledChange: (Boolean) -> Unit = {},
    val onCrossfadeDurationSecondsChange: (Float) -> Unit = {},
    val onCrossfadeGaplessChange: (Boolean) -> Unit = {},
    val onAutomixEnabledChange: (Boolean) -> Unit = {},
    val onAutomixTransitionDurationChange: (AutomixTransitionDuration) -> Unit = {},
    val onMemoryCacheToggleChange: (Boolean) -> Unit = {},
    val onSelectFlacDownloadFolder: () -> Unit = {},
    val onQobuzAppIdChange: (String) -> Unit = {},
    val onQobuzAppSecretChange: (String) -> Unit = {},
    val onQobuzUserAuthTokenChange: (String) -> Unit = {},
    val onQobuzConnect: (String, String) -> Unit = { _, _ -> },
    val onQobuzDisconnect: () -> Unit = {},
    val onQobuzLoginErrorClear: () -> Unit = {},
    val onEqualizerClick: () -> Unit = {},
    val onAudioQualitySourcesClick: () -> Unit = {},
    val onTransitionsClick: () -> Unit = {},
    val onYoutubeVideoEnabledChange: (Boolean) -> Unit = {},
    val onVideoQualityChange: (VideoQuality) -> Unit = {},
    val onAutoPlayVideoModeChange: (Boolean) -> Unit = {},
    val onVideoKeepScreenOnChange: (Boolean) -> Unit = {},
)

typealias PlayerSettingsActions = PlayerSettingsUiActions
