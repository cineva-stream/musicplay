/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.search

import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.db.entities.Album
import com.cinevagroup.musicplay.db.entities.Artist
import com.cinevagroup.musicplay.db.entities.Playlist
import com.cinevagroup.musicplay.db.entities.Song
import com.cinevagroup.musicplay.extensions.toMediaItem
import com.cinevagroup.musicplay.extensions.togglePlayPause
import com.cinevagroup.musicplay.models.MediaMetadata
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.playback.queues.ListQueue
import com.cinevagroup.musicplay.ui.component.AlbumListItem
import com.cinevagroup.musicplay.ui.component.ArtistListItem
import com.cinevagroup.musicplay.ui.component.ItemLocalSourceBadge
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.PlaylistListItem
import com.cinevagroup.musicplay.ui.component.MusicPlayEmptyState
import com.cinevagroup.musicplay.ui.component.MusicPlayMood
import com.cinevagroup.musicplay.ui.component.MusicPlayTrackRow
import com.cinevagroup.musicplay.ui.menu.SongMenu
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource

internal fun LazyListScope.localSearchArtistBranch(
    artists: List<Artist>,
    navController: NavController,
    onDismiss: () -> Unit,
) {
    items(
        items = artists.distinctBy { it.id },
        key = { it.id },
        contentType = { CONTENT_TYPE_LOCAL_SEARCH_ITEM },
    ) { artist ->
        LocalSearchArtistItem(
            artist = artist,
            navController = navController,
            onDismiss = onDismiss,
        )
    }
}
internal fun LazyListScope.localSearchPlaylistBranch(
    playlists: List<Playlist>,
    navController: NavController,
    onDismiss: () -> Unit,
) {
    items(
        items = playlists.distinctBy { it.id },
        key = { it.id },
        contentType = { CONTENT_TYPE_LOCAL_SEARCH_ITEM },
    ) { playlist ->
        LocalSearchPlaylistItem(
            playlist = playlist,
            navController = navController,
            onDismiss = onDismiss,
        )
    }
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LazyItemScope.LocalSearchSongItem(
    song: Song,
    allSongs: List<Song>,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    playerConnection: PlayerConnection,
    navController: NavController,
    menuState: MenuState,
    onDismiss: () -> Unit,
    isFromCache: Boolean,
    context: Context,
) {
    MusicPlayTrackRow(
        song = song,
        onClick = {
            if (song.id == mediaMetadata?.id) {
                playerConnection.player.togglePlayPause()
            } else {
                val songs = allSongs.map { it.toMediaItem() }
                playerConnection.playQueue(
                    ListQueue(
                        title = context.getString(R.string.queue_searched_songs),
                        items = songs,
                        startIndex = songs.indexOfFirst { it.mediaId == song.id },
                    ),
                )
            }
        },
        onLongClick = {
            menuState.show {
                SongMenu(
                    originalSong = song,
                    navController = navController,
                    onDismiss = {
                        onDismiss()
                        menuState.dismiss()
                    },
                    isFromCache = isFromCache,
                )
            }
        },
        onMenuClick = {
            menuState.show {
                SongMenu(
                    originalSong = song,
                    navController = navController,
                    onDismiss = {
                        onDismiss()
                        menuState.dismiss()
                    },
                    isFromCache = isFromCache,
                )
            }
        },
        showInLibraryIcon = true,
        sourceBadge = { ItemLocalSourceBadge() },
        isActive = song.id == mediaMetadata?.id,
        isPlaying = isPlaying,
        modifier = Modifier.animateItem(),
    )
}
@Composable
internal fun LazyItemScope.LocalSearchAlbumItem(
    album: Album,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    navController: NavController,
    onDismiss: () -> Unit,
) {
    AlbumListItem(
        album = album,
        isActive = album.id == mediaMetadata?.album?.id,
        isPlaying = isPlaying,
        badges = { ItemLocalSourceBadge() },
        modifier =
            Modifier
                .containerTransformSource(
                    key = "album-${album.id}",
                    coverUrl = album.album.thumbnailUrl,
                )
                .clickable {
                    onDismiss()
                    navController.navigate("album/${album.id}")
                }.animateItem(),
    )
}
@Composable
internal fun LazyItemScope.LocalSearchArtistItem(
    artist: Artist,
    navController: NavController,
    onDismiss: () -> Unit,
) {
    ArtistListItem(
        artist = artist,
        modifier =
            Modifier
                .containerTransformSource(
                    key = "artist-${artist.id}",
                    coverUrl = artist.artist.thumbnailUrl,
                )
                .clickable {
                    onDismiss()
                    navController.navigate("artist/${artist.id}")
                }.animateItem(),
    )
}
@Composable
internal fun LazyItemScope.LocalSearchPlaylistItem(
    playlist: Playlist,
    navController: NavController,
    onDismiss: () -> Unit,
) {
    PlaylistListItem(
        playlist = playlist,
        badges = { ItemLocalSourceBadge() },
        modifier =
            Modifier
                .containerTransformSource(
                    key = "playlist-${playlist.id}",
                    coverUrl = playlist.thumbnails.firstOrNull(),
                )
                .clickable {
                    onDismiss()
                    navController.navigate("local_playlist/${playlist.id}")
                }.animateItem(),
    )
}
internal fun LazyListScope.localSearchEmptyItem() {
    item(key = KEY_LOCAL_SEARCH_EMPTY) {
        MusicPlayEmptyState(
            title = stringResource(R.string.no_results_found),
            mood = MusicPlayMood.Search,
            lottieRawRes = R.raw.lottie_search_empty,
        )
    }
}
