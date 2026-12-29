/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.settings.account.session

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.cinevagroup.musicplay.constants.AccountChannelHandleKey
import com.cinevagroup.musicplay.constants.AccountEmailKey
import com.cinevagroup.musicplay.constants.AccountNameKey
import com.cinevagroup.musicplay.constants.DataSyncIdKey
import com.cinevagroup.musicplay.constants.ForceSyncOnAccountSwitchKey
import com.cinevagroup.musicplay.constants.HideYtmLikedSongsKey
import com.cinevagroup.musicplay.constants.InnerTubeCookieKey
import com.cinevagroup.musicplay.constants.SavedAccountsKey
import com.cinevagroup.musicplay.constants.SelectedYtmPlaylistsKey
import com.cinevagroup.musicplay.constants.ServerQueueSyncKey
import com.cinevagroup.musicplay.constants.ShowSpotifyPlaylistsKey
import com.cinevagroup.musicplay.constants.SpotifySyncLikesKey
import com.cinevagroup.musicplay.constants.UseLoginForBrowse
import com.cinevagroup.musicplay.constants.UseSpotifyHomeKey
import com.cinevagroup.musicplay.constants.VisitorDataKey
import com.cinevagroup.musicplay.constants.YtmSyncKey
import com.cinevagroup.musicplay.innertube.YouTube
import com.cinevagroup.musicplay.innertube.utils.hasYouTubeLoginCookie
import com.cinevagroup.musicplay.utils.PreferenceStore
import com.cinevagroup.musicplay.utils.SavedAccountCollection
import com.cinevagroup.musicplay.utils.dataStore
import com.cinevagroup.musicplay.utils.decodeSavedAccounts
import com.cinevagroup.musicplay.utils.putLegacyPoToken
import com.cinevagroup.musicplay.utils.rememberPreference

internal class AccountSessionData(
    val accountNamePref: String,
    val onAccountNameChange: (String) -> Unit,
    val accountEmail: String,
    val onAccountEmailChange: (String) -> Unit,
    val accountChannelHandle: String,
    val onAccountChannelHandleChange: (String) -> Unit,
    val innerTubeCookie: String,
    val onInnerTubeCookieChange: (String) -> Unit,
    val visitorData: String,
    val onVisitorDataChange: (String) -> Unit,
    val dataSyncId: String,
    val onDataSyncIdChange: (String) -> Unit,
    val useLoginForBrowse: Boolean,
    val onUseLoginForBrowseChange: (Boolean) -> Unit,
    val ytmSync: Boolean,
    val onYtmSyncChange: (Boolean) -> Unit,
    val serverQueueSync: Boolean,
    val onServerQueueSyncChange: (Boolean) -> Unit,
    val forceSyncOnAccountSwitch: Boolean,
    val onForceSyncOnAccountSwitchChange: (Boolean) -> Unit,
    val selectedYtmPlaylists: String,
    val savedAccountsJson: String,
    val onSavedAccountsJsonChange: (String) -> Unit,
    val savedAccounts: SavedAccountCollection,
    val onLegacyPoTokenChange: (String) -> Unit,
    val isLoggedIn: Boolean,
    val showSpotifyPlaylists: Boolean,
    val onShowSpotifyPlaylistsChange: (Boolean) -> Unit,
    val useSpotifyHome: Boolean,
    val onUseSpotifyHomeChange: (Boolean) -> Unit,
    val spotifySyncLikes: Boolean,
    val onSpotifySyncLikesChange: (Boolean) -> Unit,
    val hideYtmLikedSongs: Boolean,
    val onHideYtmLikedSongsChange: (Boolean) -> Unit,
)

@Composable
internal fun rememberAccountSessionBinding(context: Context): AccountSessionData {
    val (accountNamePref, onAccountNameChange) = rememberPreference(AccountNameKey, "")
    val (accountEmail, onAccountEmailChange) = rememberPreference(AccountEmailKey, "")
    val (accountChannelHandle, onAccountChannelHandleChange) = rememberPreference(AccountChannelHandleKey, "")
    val (innerTubeCookie, onInnerTubeCookieChange) = rememberPreference(InnerTubeCookieKey, "")
    val (visitorData, onVisitorDataChange) = rememberPreference(VisitorDataKey, "")
    val (dataSyncId, onDataSyncIdChange) = rememberPreference(DataSyncIdKey, "")
    val (useLoginForBrowse, onUseLoginForBrowseChange) = rememberPreference(UseLoginForBrowse, true)
    val (ytmSync, onYtmSyncChange) = rememberPreference(YtmSyncKey, true)
    val (serverQueueSync, onServerQueueSyncChange) = rememberPreference(ServerQueueSyncKey, true)
    val (forceSyncOnAccountSwitch, onForceSyncOnAccountSwitchChange) =
        rememberPreference(ForceSyncOnAccountSwitchKey, false)
    val (selectedYtmPlaylists, _) = rememberPreference(SelectedYtmPlaylistsKey, "")
    val (savedAccountsJson, onSavedAccountsJsonChange) = rememberPreference(SavedAccountsKey, "")
    val savedAccounts =
        remember(savedAccountsJson) {
            SavedAccountCollection(decodeSavedAccounts(savedAccountsJson))
        }

    val onLegacyPoTokenChange: (String) -> Unit = { value ->
        PreferenceStore.launchEdit(context.dataStore) { putLegacyPoToken(value) }
    }

    val isLoggedIn = remember(innerTubeCookie) { hasYouTubeLoginCookie(innerTubeCookie) }

    LaunchedEffect(useLoginForBrowse) {
        YouTube.useLoginForBrowse = useLoginForBrowse
    }

    val (showSpotifyPlaylists, onShowSpotifyPlaylistsChange) = rememberPreference(ShowSpotifyPlaylistsKey, true)
    val (useSpotifyHome, onUseSpotifyHomeChange) = rememberPreference(UseSpotifyHomeKey, false)
    val (spotifySyncLikes, onSpotifySyncLikesChange) = rememberPreference(SpotifySyncLikesKey, false)
    val (hideYtmLikedSongs, onHideYtmLikedSongsChange) = rememberPreference(HideYtmLikedSongsKey, false)

    return AccountSessionData(
        accountNamePref = accountNamePref,
        onAccountNameChange = onAccountNameChange,
        accountEmail = accountEmail,
        onAccountEmailChange = onAccountEmailChange,
        accountChannelHandle = accountChannelHandle,
        onAccountChannelHandleChange = onAccountChannelHandleChange,
        innerTubeCookie = innerTubeCookie,
        onInnerTubeCookieChange = onInnerTubeCookieChange,
        visitorData = visitorData,
        onVisitorDataChange = onVisitorDataChange,
        dataSyncId = dataSyncId,
        onDataSyncIdChange = onDataSyncIdChange,
        useLoginForBrowse = useLoginForBrowse,
        onUseLoginForBrowseChange = onUseLoginForBrowseChange,
        ytmSync = ytmSync,
        onYtmSyncChange = onYtmSyncChange,
        serverQueueSync = serverQueueSync,
        onServerQueueSyncChange = onServerQueueSyncChange,
        forceSyncOnAccountSwitch = forceSyncOnAccountSwitch,
        onForceSyncOnAccountSwitchChange = onForceSyncOnAccountSwitchChange,
        selectedYtmPlaylists = selectedYtmPlaylists,
        savedAccountsJson = savedAccountsJson,
        onSavedAccountsJsonChange = onSavedAccountsJsonChange,
        savedAccounts = savedAccounts,
        onLegacyPoTokenChange = onLegacyPoTokenChange,
        isLoggedIn = isLoggedIn,
        showSpotifyPlaylists = showSpotifyPlaylists,
        onShowSpotifyPlaylistsChange = onShowSpotifyPlaylistsChange,
        useSpotifyHome = useSpotifyHome,
        onUseSpotifyHomeChange = onUseSpotifyHomeChange,
        spotifySyncLikes = spotifySyncLikes,
        onSpotifySyncLikesChange = onSpotifySyncLikesChange,
        hideYtmLikedSongs = hideYtmLikedSongs,
        onHideYtmLikedSongsChange = onHideYtmLikedSongsChange,
    )
}
