/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.album

import android.content.Context
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.db.MusicDatabase
import com.cinevagroup.musicplay.db.entities.Album
import com.cinevagroup.musicplay.db.entities.AlbumWithSongs
import com.cinevagroup.musicplay.download.DownloadUtil
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.playback.queues.LocalAlbumRadio
import com.cinevagroup.musicplay.ui.component.IconButton
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.MusicPlayBackButton
import com.cinevagroup.musicplay.ui.component.MusicPlayTopBarTitle
import com.cinevagroup.musicplay.ui.menu.AlbumMenu
import com.cinevagroup.musicplay.ui.menu.SelectionSongMenu
import com.cinevagroup.musicplay.ui.theme.LocalAccentFontFamily
import com.cinevagroup.musicplay.ui.utils.HeaderDownloadItem
import com.cinevagroup.musicplay.ui.utils.HeaderDownloadState
import com.cinevagroup.musicplay.ui.utils.backToMain
import com.cinevagroup.musicplay.ui.utils.sendAddMissingDownloads
import com.cinevagroup.musicplay.ui.utils.sendRemoveDownloads

@Composable
fun AlbumEffects(
    albumWithSongs: AlbumWithSongs?,
    downloadUtil: DownloadUtil,
    downloadUiState: AlbumDownloadUiState,
) {
    AlbumDownloadSyncEffect(
        albumWithSongs = albumWithSongs,
        downloadUtil = downloadUtil,
        onDownloadsChange = { downloadUiState.downloads = it },
        onDownloadStateChange = { downloadUiState.downloadState = it },
    )
    AlbumDownloadPausedEffect(
        downloadState = downloadUiState.downloadState,
        onResetPaused = { downloadUiState.downloadsPaused = false },
    )
}
@Composable
fun rememberAlbumActions(
    albumWithSongs: AlbumWithSongs?,
    downloadUiState: AlbumDownloadUiState,
    playerConnection: PlayerConnection,
    database: MusicDatabase,
    menuState: MenuState,
    navController: NavController,
    context: Context,
): AlbumActions {
    val downloadState = downloadUiState.downloadState
    val downloads = downloadUiState.downloads
    return remember(
        albumWithSongs,
        downloadState,
        downloads,
        context,
        playerConnection,
        database,
        menuState,
        navController,
    ) {
        val currentAlbumWithSongs = albumWithSongs
        if (currentAlbumWithSongs != null) {
            AlbumActions(
                onPlay = {
                    val mediaId = currentAlbumWithSongs.songs.firstOrNull()?.id
                    if (com.cinevagroup.musicplay.BuildConfig.DEBUG) {
                        val attemptId = com.cinevagroup.musicplay.playback.PlaybackTiming.markClick(mediaId)
                        com.cinevagroup.musicplay.playback.PlaybackTiming.log(
                            "TRACK_CLICKED", attemptId = attemptId, mediaId = mediaId, extra = "src=albumPlay",
                        )
                    }
                    playerConnection.playQueue(
                        LocalAlbumRadio(currentAlbumWithSongs),
                    )
                },
                onShuffle = {
                    val shuffled = currentAlbumWithSongs.songs.shuffled()
                    val mediaId = shuffled.firstOrNull()?.id
                    if (com.cinevagroup.musicplay.BuildConfig.DEBUG) {
                        val attemptId = com.cinevagroup.musicplay.playback.PlaybackTiming.markClick(mediaId)
                        com.cinevagroup.musicplay.playback.PlaybackTiming.log(
                            "TRACK_CLICKED", attemptId = attemptId, mediaId = mediaId, extra = "src=albumShuffle",
                        )
                    }
                    playerConnection.playQueue(
                        LocalAlbumRadio(currentAlbumWithSongs.copy(songs = shuffled)),
                    )
                },
                onSongClick = { index ->
                    val mediaId = currentAlbumWithSongs.songs.getOrNull(index)?.id
                    if (com.cinevagroup.musicplay.BuildConfig.DEBUG) {
                        val attemptId = com.cinevagroup.musicplay.playback.PlaybackTiming.markClick(mediaId)
                        com.cinevagroup.musicplay.playback.PlaybackTiming.log(
                            "TRACK_CLICKED", attemptId = attemptId, mediaId = mediaId, extra = "src=albumSong index=$index",
                        )
                    }
                    playerConnection.playQueue(
                        LocalAlbumRadio(currentAlbumWithSongs, startIndex = index),
                    )
                },
                onLike = {
                    database.query {
                        update(currentAlbumWithSongs.album.toggleLike())
                    }
                },
                onMenu = {
                    menuState.show {
                        AlbumMenu(
                            originalAlbum =
                                Album(
                                    currentAlbumWithSongs.album,
                                    currentAlbumWithSongs.artists,
                                ),
                            navController = navController,
                            onDismiss = menuState::dismiss,
                        )
                    }
                },
                onDownload = {
                    when (downloadState) {
                        HeaderDownloadState.Completed -> {
                            sendRemoveDownloads(
                                context = context,
                                songIds = currentAlbumWithSongs.songs.map { it.id },
                            )
                        }

                        else -> {
                            downloadUiState.dismissed = false
                            sendAddMissingDownloads(
                                context = context,
                                songs =
                                    currentAlbumWithSongs.songs.map {
                                        HeaderDownloadItem(
                                            id = it.id,
                                            title = it.song.title,
                                        )
                                    },
                                downloads = downloads,
                            )
                        }
                    }
                },
            )
        } else {
            AlbumActions()
        }
    }
}
@Composable
fun AlbumTopBarTitle(
    selection: Boolean,
    selectedCount: Int,
    title: String,
    showTitle: Boolean,
) {
    if (selection) {
        Text(
            text = pluralStringResource(R.plurals.n_song, selectedCount, selectedCount),
            style = MaterialTheme.typography.titleLarge,
            fontFamily = LocalAccentFontFamily.current,
        )
    } else {
        MusicPlayTopBarTitle(
            visible = showTitle,
            text = title,
        )
    }
}
@Composable
fun AlbumTopBarNavigationIcon(
    selectionState: AlbumSelectionState,
    navController: NavController,
) {
    if (selectionState.selection) {
        IconButton(
            onClick = { selectionState.clearSelection() },
            onLongClick = {},
        ) {
            Icon(
                painter = painterResource(R.drawable.close),
                contentDescription = null,
            )
        }
    } else {
        MusicPlayBackButton(
            onClick = { navController.navigateUp() },
            onLongClick = { navController.backToMain() },
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}
@Composable
fun AlbumSelectionTopBarActions(
    selectionState: AlbumSelectionState,
    menuState: MenuState,
) {
    val count = selectionState.selectedCount
    IconButton(
        onClick = selectionState::toggleSelectAll,
        onLongClick = {},
    ) {
        Icon(
            painter =
                painterResource(
                    if (count == selectionState.wrappedSongs.size) R.drawable.deselect else R.drawable.select_all,
                ),
            contentDescription = null,
        )
    }

    IconButton(
        onClick = {
            menuState.show {
                SelectionSongMenu(
                    songSelection =
                        selectionState.wrappedSongs
                            .filter { it.isSelected }
                            .map { it.item },
                    onDismiss = menuState::dismiss,
                    clearAction = selectionState::clearSelection,
                )
            }
        },
        onLongClick = {},
    ) {
        Icon(
            painter = painterResource(R.drawable.more_vert),
            contentDescription = null,
        )
    }
}
