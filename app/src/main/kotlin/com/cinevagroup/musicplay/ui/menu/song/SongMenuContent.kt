/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.menu.song

import android.content.Context
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.offline.Download
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import com.cinevagroup.musicplay.db.MusicDatabase
import com.cinevagroup.musicplay.db.entities.Event
import com.cinevagroup.musicplay.db.entities.PlaylistSong
import com.cinevagroup.musicplay.db.entities.Song
import com.cinevagroup.musicplay.extensions.toMediaItem
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.ui.component.MenuSurfaceSection
import com.cinevagroup.musicplay.ui.menu.MenuPlayNextButton
import com.cinevagroup.musicplay.utils.SpeedDialPin
import com.cinevagroup.musicplay.ui.screens.playlist.CachePlaylistViewModel
import com.cinevagroup.musicplay.utils.rememberCanDownloadFlac

@Composable
internal fun SongMenuContent(
    song: Song,
    event: Event?,
    playlistSong: PlaylistSong?,
    playlistBrowseId: String?,
    isFromCache: Boolean,
    isLocalSong: Boolean,
    isInSpeedDial: Boolean,
    songPin: SpeedDialPin,
    speedDialPins: List<SpeedDialPin>,
    download: Download?,
    canDownloadFlac: Boolean = rememberCanDownloadFlac(),
    externalDownloaderEnabled: Boolean,
    externalDownloaderPackage: String,
    rotationAnimation: Float,
    splitArtists: List<SongMenuSplitArtist>,
    cacheViewModel: CachePlaylistViewModel,
    playerConnection: PlayerConnection,
    database: MusicDatabase,
    coroutineScope: CoroutineScope,
    navController: NavController,
    context: Context,
    onSpeedDialSongIdsChange: (String) -> Unit,
    onShowChoosePlaylistDialog: () -> Unit,
    onShowEditDialog: () -> Unit,
    onShowSelectArtistDialog: () -> Unit,
    onRotateRefetch: () -> Unit,
    onDismiss: () -> Unit,
) {
    val hasExtraDownloads = !isLocalSong && (canDownloadFlac || externalDownloaderEnabled)
    val showMutationSection = event != null || playlistSong != null || isFromCache || hasExtraDownloads

    LazyColumn(
        contentPadding =
            PaddingValues(
                start = 0.dp,
                top = 0.dp,
                end = 0.dp,
                bottom = 8.dp + WindowInsets.systemBars.asPaddingValues().calculateBottomPadding(),
            ),
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            MenuPlayNextButton(
                onClick = {
                    onDismiss()
                    playerConnection.playNext(song.toMediaItem())
                },
            )
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            SongMenuBentoTileGrid(
                song = song,
                isLocalSong = isLocalSong,
                download = download,
                playerConnection = playerConnection,
                context = context,
                onDismiss = onDismiss,
                onShowChoosePlaylistDialog = onShowChoosePlaylistDialog,
            )
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            SongMenuSecondaryNavigationSection(
                song = song,
                isLocalSong = isLocalSong,
                splitArtists = splitArtists,
                albumId = song.song.albumId,
                albumTitle = song.album?.title ?: song.song.albumName,
                rotationAnimation = rotationAnimation,
                database = database,
                coroutineScope = coroutineScope,
                context = context,
                navController = navController,
                onRotateRefetch = onRotateRefetch,
                onDismiss = onDismiss,
                onShowSelectArtistDialog = onShowSelectArtistDialog,
            )
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            SongMenuQuickToolsSection(
                song = song,
                isLocalSong = isLocalSong,
                playerConnection = playerConnection,
                onShowEditDialog = onShowEditDialog,
                onDismiss = onDismiss,
            )
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            SongMenuLibraryAndSpeedDialSection(
                song = song,
                isLocalSong = isLocalSong,
                isInSpeedDial = isInSpeedDial,
                songPin = songPin,
                speedDialPins = speedDialPins,
                database = database,
                onSpeedDialSongIdsChange = onSpeedDialSongIdsChange,
                onDismiss = onDismiss,
            )
        }

        if (showMutationSection) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                val mutationItemCount =
                    (if (event != null) 1 else 0) +
                        (if (playlistSong != null) 1 else 0) +
                        (if (isFromCache) 1 else 0) +
                        (if (!isLocalSong) {
                            (if (canDownloadFlac) 1 else 0) + (if (externalDownloaderEnabled) 1 else 0)
                        } else 0)

                val eventIndex = 0
                val playlistSongIndex = if (event != null) 1 else 0
                val cacheIndex = (if (event != null) 1 else 0) + (if (playlistSong != null) 1 else 0)
                val flacIndex = cacheIndex + (if (isFromCache) 1 else 0)
                val externalDownloaderIndex = flacIndex + (if (canDownloadFlac) 1 else 0)

                MenuSurfaceSection {
                    if (event != null) {
                        SongMenuMutationHistoryItem(
                            event = event,
                            database = database,
                            index = eventIndex,
                            count = mutationItemCount,
                            onDismiss = onDismiss,
                        )
                    }

                    if (playlistSong != null) {
                        SongMenuMutationPlaylistItem(
                            playlistSong = playlistSong,
                            playlistBrowseId = playlistBrowseId,
                            database = database,
                            coroutineScope = coroutineScope,
                            context = context,
                            index = playlistSongIndex,
                            count = mutationItemCount,
                            onDismiss = onDismiss,
                        )
                    }

                    if (isFromCache) {
                        SongMenuMutationCacheItem(
                            song = song,
                            cacheViewModel = cacheViewModel,
                            index = cacheIndex,
                            count = mutationItemCount,
                            onDismiss = onDismiss,
                        )
                    }

                    if (hasExtraDownloads) {
                        SongMenuDownloadItems(
                            song = song,
                            canDownloadFlac = canDownloadFlac,
                            externalDownloaderEnabled = externalDownloaderEnabled,
                            externalDownloaderPackage = externalDownloaderPackage,
                            flacIndex = flacIndex,
                            externalDownloaderIndex = externalDownloaderIndex,
                            mutationItemCount = mutationItemCount,
                            context = context,
                            onDismiss = onDismiss,
                        )
                    }
                }
            }
        }
    }
}
