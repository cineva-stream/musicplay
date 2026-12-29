/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.navigation

import android.net.Uri
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.cinevagroup.musicplay.constants.UpdateChannel
import com.cinevagroup.musicplay.defaultUpdateChannel
import com.cinevagroup.musicplay.ui.screens.audiolab.AudioFxScreen
import com.cinevagroup.musicplay.ui.screens.audiolab.AudioLabEqualizerScreen
import com.cinevagroup.musicplay.ui.screens.audiolab.AudioLabScreen
import com.cinevagroup.musicplay.ui.screens.audiolab.AudioPassScreen
import com.cinevagroup.musicplay.ui.screens.audiolab.quality.AudioQualitySourcesScreen
import com.cinevagroup.musicplay.ui.screens.audiolab.stage.StageScreen
import com.cinevagroup.musicplay.ui.screens.audiolab.transitions.TransitionsScreen
import com.cinevagroup.musicplay.ui.screens.login.LOGIN_ROUTE
import com.cinevagroup.musicplay.ui.screens.login.LOGIN_URL_ARGUMENT
import com.cinevagroup.musicplay.ui.screens.login.LoginScreen
import com.cinevagroup.musicplay.ui.screens.settings.AboutScreen
import com.cinevagroup.musicplay.ui.screens.settings.AccountSettings
import com.cinevagroup.musicplay.ui.screens.settings.AiIntegrationSettings
import com.cinevagroup.musicplay.ui.screens.settings.AppearanceContract
import com.cinevagroup.musicplay.ui.screens.settings.AppearanceSettings
import com.cinevagroup.musicplay.ui.screens.settings.BackupAndRestore
import com.cinevagroup.musicplay.ui.screens.settings.ChangelogScreen
import com.cinevagroup.musicplay.ui.screens.settings.ContentSettings
import com.cinevagroup.musicplay.ui.screens.settings.DebugSettings
import com.cinevagroup.musicplay.ui.screens.settings.DiscordSettings
import com.cinevagroup.musicplay.ui.screens.settings.graphics.GraphicsContract
import com.cinevagroup.musicplay.ui.screens.settings.graphics.GraphicsSettings
import com.cinevagroup.musicplay.ui.screens.settings.HiddenPlaylistsScreen
import com.cinevagroup.musicplay.ui.screens.settings.IconScreen
import com.cinevagroup.musicplay.ui.screens.settings.IntegrationScreen
import com.cinevagroup.musicplay.ui.screens.settings.InternetSettings
import com.cinevagroup.musicplay.ui.screens.settings.LastFMSettings
import com.cinevagroup.musicplay.ui.screens.settings.LyricsSettings
import com.cinevagroup.musicplay.ui.screens.settings.MusicTogetherScreen
import com.cinevagroup.musicplay.ui.screens.settings.PalettePickerScreen
import com.cinevagroup.musicplay.ui.screens.settings.player.PlayerSettings
import com.cinevagroup.musicplay.ui.screens.settings.PoTokenScreen
import com.cinevagroup.musicplay.ui.screens.settings.PrivacySettings
import com.cinevagroup.musicplay.ui.screens.settings.StorageSettings
import com.cinevagroup.musicplay.ui.screens.settings.UiTokensCustomizerScreen
import com.cinevagroup.musicplay.ui.screens.settings.spotify.transfer.SpotifyTransferScreen
import com.cinevagroup.musicplay.ui.state.UpdateState

internal fun NavGraphBuilder.settingsNavigationRoutes(
    navController: NavHostController,
    updateState: UpdateState,
) {
    musicPlayComposable("settings/account") {
        AccountSettings(navController, updateState)
    }
    musicPlayComposable("settings/hidden_playlists") {
        HiddenPlaylistsScreen(navController)
    }
    musicPlayComposable("settings/appearance") {
        AppearanceSettings(navController)
    }
    musicPlayComposable(GraphicsContract.GRAPHICS_SETTINGS_ROUTE) {
        GraphicsSettings(navController)
    }
    musicPlayComposable(AppearanceContract.CANVAS_ROUTE) {
        com.cinevagroup.musicplay.ui.screens.settings.canvas.CanvasSettings(navController)
    }
    musicPlayComposable("settings/appearance/icon") {
        IconScreen(navController)
    }
    musicPlayComposable("settings/appearance/palette_picker") {
        PalettePickerScreen(navController)
    }
    musicPlayComposable(AppearanceContract.THEME_CREATOR_ROUTE) {
        UiTokensCustomizerScreen(navController)
    }
    musicPlayComposable("settings/content") {
        ContentSettings(navController)
    }
    musicPlayComposable("settings/player") {
        PlayerSettings(navController)
    }
    musicPlayComposable("settings/audio_lab") {
        AudioLabScreen(navController = navController)
    }
    musicPlayComposable("settings/audio_lab/equalizer") {
        AudioLabEqualizerScreen(navController = navController)
    }
    musicPlayComposable("settings/audio_lab/fx") {
        AudioFxScreen(navController = navController)
    }
    musicPlayComposable("settings/audio_lab/stage") {
        StageScreen(navController = navController)
    }
    musicPlayComposable("settings/audio_lab/quality") {
        AudioQualitySourcesScreen(navController = navController)
    }
    musicPlayComposable("settings/audio_lab/pass") {
        AudioPassScreen(navController = navController)
    }
    musicPlayComposable("settings/audio_lab/transitions") {
        TransitionsScreen(navController = navController)
    }
    musicPlayComposable("settings/lyrics") {
        LyricsSettings(navController)
    }
    musicPlayComposable("settings/internet") {
        InternetSettings(navController)
    }
    musicPlayComposable("settings/storage") {
        StorageSettings(navController)
    }
    musicPlayComposable("settings/privacy") {
        PrivacySettings(navController)
    }
    musicPlayComposable("settings/backup_restore") {
        BackupAndRestore(navController)
    }
    musicPlayComposable("settings/discord") {
        DiscordSettings(navController)
    }
    musicPlayComposable("settings/integration") {
        IntegrationScreen(navController)
    }
    musicPlayComposable("settings/spotify/transfer") {
        SpotifyTransferScreen(navController)
    }
    musicPlayComposable("settings/ai_integration") {
        AiIntegrationSettings(navController)
    }
    musicPlayComposable("settings/music_together") {
        MusicTogetherScreen(navController)
    }
    musicPlayComposable("settings/lastfm") {
        LastFMSettings(navController)
    }
    musicPlayComposable("settings/discord/experimental") {
        com.cinevagroup.musicplay.ui.screens.settings
            .DiscordExperimental(navController)
    }
    musicPlayComposable("settings/misc") {
        DebugSettings(navController)
    }
    musicPlayComposable(
        route = "settings/changelog?channel={channel}",
        arguments =
            listOf(
                navArgument("channel") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) { backStackEntry ->
        val channelName = backStackEntry.arguments?.getString("channel")
        val channel =
            channelName?.let {
                runCatching { UpdateChannel.valueOf(it) }.getOrNull()
            } ?: defaultUpdateChannel
        ChangelogScreen(navController, channel = channel)
    }
    musicPlayComposable("settings/about") {
        AboutScreen(navController)
    }
    musicPlayComposable("settings/po_token") {
        PoTokenScreen(navController)
    }
    musicPlayComposable(
        route = "$LOGIN_ROUTE?$LOGIN_URL_ARGUMENT={$LOGIN_URL_ARGUMENT}",
        arguments =
            listOf(
                navArgument(LOGIN_URL_ARGUMENT) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) { backStackEntry ->
        LoginScreen(
            navController,
            startUrl = backStackEntry.arguments?.getString(LOGIN_URL_ARGUMENT)?.let(Uri::decode),
        )
    }
}
