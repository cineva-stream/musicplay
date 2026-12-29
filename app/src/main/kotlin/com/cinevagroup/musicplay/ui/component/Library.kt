/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.db.entities.Album
import com.cinevagroup.musicplay.db.entities.Artist
import com.cinevagroup.musicplay.db.entities.Playlist
import com.cinevagroup.musicplay.innertube.models.PlaylistItem
import com.cinevagroup.musicplay.innertube.models.WatchEndpoint
import com.cinevagroup.musicplay.ui.menu.AlbumMenu
import com.cinevagroup.musicplay.ui.menu.ArtistMenu
import com.cinevagroup.musicplay.ui.menu.PlaylistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubePlaylistMenu
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape

@Composable
fun LibraryArtistListItem(
    navController: NavController,
    menuState: MenuState,
    coroutineScope: CoroutineScope,
    artist: Artist,
    modifier: Modifier = Modifier,
) = ArtistListItem(
    artist = artist,
    trailingContent = {
        androidx.compose.material3.IconButton(
            onClick = {
                menuState.show {
                    ArtistMenu(
                        originalArtist = artist,
                        coroutineScope = coroutineScope,
                        onDismiss = menuState::dismiss,
                    )
                }
            },
        ) {
            Icon(
                painter = painterResource(R.drawable.more_vert),
                contentDescription = null,
            )
        }
    },
    modifier =
        modifier
            .fillMaxWidth()
            .containerTransformSource(
                key = "artist-${artist.id}",
                coverUrl = artist.artist.thumbnailUrl,
            )
            .clickable {
                navController.navigate("artist/${artist.id}")
            },
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryArtistGridItem(
    navController: NavController,
    menuState: MenuState,
    coroutineScope: CoroutineScope,
    artist: Artist,
    modifier: Modifier = Modifier,
) = ArtistGridItem(
    artist = artist,
    fillMaxWidth = true,
    modifier =
        modifier
            .fillMaxWidth()
            .containerTransformSource(
                key = "artist-${artist.id}",
                coverUrl = artist.artist.thumbnailUrl,
            )
            .combinedClickable(
                onClick = {
                    navController.navigate("artist/${artist.id}")
                },
                onLongClick = {
                    menuState.show {
                        ArtistMenu(
                            originalArtist = artist,
                            coroutineScope = coroutineScope,
                            onDismiss = menuState::dismiss,
                        )
                    }
                },
            ),
)

@Composable
fun LibraryAlbumListItem(
    modifier: Modifier = Modifier,
    navController: NavController,
    menuState: MenuState,
    album: Album,
    isActive: Boolean = false,
    isPlaying: Boolean = false,
) = AlbumListItem(
    album = album,
    isActive = isActive,
    isPlaying = isPlaying,
    trailingContent = {
        androidx.compose.material3.IconButton(
            onClick = {
                menuState.show {
                    AlbumMenu(
                        originalAlbum = album,
                        navController = navController,
                        onDismiss = menuState::dismiss,
                    )
                }
            },
        ) {
            Icon(
                painter = painterResource(R.drawable.more_vert),
                contentDescription = null,
            )
        }
    },
    modifier =
        modifier
            .fillMaxWidth()
            .containerTransformSource(
                key = "album-${album.id}",
                coverUrl = album.album.thumbnailUrl,
            )
            .clickable {
                navController.navigate("album/${album.id}")
            },
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryAlbumGridItem(
    modifier: Modifier = Modifier,
    navController: NavController,
    menuState: MenuState,
    coroutineScope: CoroutineScope,
    album: Album,
    isActive: Boolean = false,
    isPlaying: Boolean = false,
) = AlbumGridItem(
    album = album,
    isActive = isActive,
    isPlaying = isPlaying,
    coroutineScope = coroutineScope,
    fillMaxWidth = true,
    modifier =
        modifier
            .fillMaxWidth()
            .containerTransformSource(
                key = "album-${album.id}",
                coverUrl = album.album.thumbnailUrl,
            )
            .combinedClickable(
                onClick = {
                    navController.navigate("album/${album.id}")
                },
                onLongClick = {
                    menuState.show {
                        AlbumMenu(
                            originalAlbum = album,
                            navController = navController,
                            onDismiss = menuState::dismiss,
                        )
                    }
                },
            ),
)

@Composable
fun LibraryPlaylistListItem(
    navController: NavController,
    menuState: MenuState,
    coroutineScope: CoroutineScope,
    playlist: Playlist,
    modifier: Modifier = Modifier,
    shape: Shape = rememberMusicPlayCardShape(
        tokens = LocalMusicPlayDesignTokens.current,
        radiusOverrideDp = (LocalMusicPlayDesignTokens.current.cornerRadiusDp * 1.625f).coerceAtMost(32f),
    ),
    showDragHandle: Boolean = false,
    dragHandleModifier: Modifier = Modifier,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val defaultCardRadiusDp = (tokens.cornerRadiusDp * 1.625f).coerceAtMost(32f).dp
    val trailing: @Composable RowScope.() -> Unit = {
        if (showDragHandle) {
            androidx.compose.material3.IconButton(
                onClick = { },
                modifier = dragHandleModifier,
            ) {
                Icon(
                    painter = painterResource(R.drawable.drag_handle),
                    contentDescription = null,
                )
            }
        }
        androidx.compose.material3.IconButton(
            onClick = {
                menuState.show {
                    if (playlist.playlist.isEditable || playlist.songCount != 0) {
                        PlaylistMenu(
                            playlist = playlist,
                            coroutineScope = coroutineScope,
                            onDismiss = menuState::dismiss,
                        )
                    } else {
                        playlist.playlist.browseId?.let { browseId ->
                            YouTubePlaylistMenu(
                                playlist =
                                    PlaylistItem(
                                        id = browseId,
                                        title = playlist.playlist.name,
                                        author = null,
                                        songCountText = null,
                                        thumbnail = playlist.thumbnails.getOrNull(0) ?: "",
                                        playEndpoint =
                                            WatchEndpoint(
                                                playlistId = browseId,
                                                params = playlist.playlist.playEndpointParams,
                                            ),
                                        shuffleEndpoint =
                                            WatchEndpoint(
                                                playlistId = browseId,
                                                params = playlist.playlist.shuffleEndpointParams,
                                            ),
                                        radioEndpoint =
                                            WatchEndpoint(
                                                playlistId = "RDAMPL$browseId",
                                                params = playlist.playlist.radioEndpointParams,
                                            ),
                                        isEditable = false,
                                    ),
                                coroutineScope = coroutineScope,
                                onDismiss = menuState::dismiss,
                            )
                        }
                    }
                }
            },
        ) {
            Icon(
                painter = painterResource(R.drawable.more_vert),
                contentDescription = null,
            )
        }
    }

    val isOnlinePlaylist =
        !playlist.playlist.isEditable &&
            playlist.playlist.browseId?.startsWith("VL") == true &&
            (playlist.songCount == 0 || playlist.playlist.remoteSongCount == 0)
    val transformKey =
        if (isOnlinePlaylist) {
            "playlist-${playlist.playlist.browseId}"
        } else {
            "playlist-${playlist.id}"
        }

    val openPlaylist: () -> Unit = {
        if (isOnlinePlaylist) {
            navController.navigate("online_playlist/${playlist.playlist.browseId}")
        } else {
            navController.navigate("local_playlist/${playlist.id}")
        }
    }

    LibraryPlaylistFeatureCard(
        playlist = playlist,
        shape = shape,
        trailingContent = trailing,
        modifier =
            modifier
                .fillMaxWidth()
                .containerTransformSource(
                    key = transformKey,
                    cornerRadius = defaultCardRadiusDp,
                )
                .focusable()
                .clickable(onClick = openPlaylist),
    )
}
