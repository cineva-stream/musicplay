/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.artist

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.constants.CONTENT_TYPE_ALBUM
import com.cinevagroup.musicplay.constants.CONTENT_TYPE_ARTIST
import com.cinevagroup.musicplay.constants.CONTENT_TYPE_PLAYLIST
import com.cinevagroup.musicplay.constants.CONTENT_TYPE_SONG
import com.cinevagroup.musicplay.innertube.models.AlbumItem
import com.cinevagroup.musicplay.innertube.models.ArtistItem
import com.cinevagroup.musicplay.innertube.models.PlaylistItem
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.innertube.models.WatchEndpoint
import com.cinevagroup.musicplay.innertube.models.YTItem
import com.cinevagroup.musicplay.models.MediaMetadata
import com.cinevagroup.musicplay.models.toMediaMetadata
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.playback.queues.YouTubeQueue
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.MusicPlayBackButton
import com.cinevagroup.musicplay.ui.menu.YouTubeAlbumMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeArtistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubePlaylistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeSongMenu
import com.cinevagroup.musicplay.ui.utils.backToMain

@Composable
fun TopAppBarBackButton(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    MusicPlayBackButton(
        onClick = navController::navigateUp,
        onLongClick = navController::backToMain,
        modifier = modifier.padding(start = 8.dp),
    )
}

@Composable
fun ArtistBackButton(
    navController: NavController,
    modifier: Modifier = Modifier,
) = TopAppBarBackButton(navController = navController, modifier = modifier)

val YTItem.contentKey: String
    get() {
        val type =
            when (this) {
                is SongItem -> "song"
                is AlbumItem -> "album"
                is ArtistItem -> "artist"
                is PlaylistItem -> "playlist"
            }
        return "${type}_$id"
    }

val YTItem.contentType: Int
    get() =
        when (this) {
            is SongItem -> CONTENT_TYPE_SONG
            is AlbumItem -> CONTENT_TYPE_ALBUM
            is ArtistItem -> CONTENT_TYPE_ARTIST
            is PlaylistItem -> CONTENT_TYPE_PLAYLIST
        }

fun YTItem.isActive(mediaMetadata: MediaMetadata?): Boolean =
    when (this) {
        is SongItem -> mediaMetadata?.id == id
        is AlbumItem -> mediaMetadata?.album?.id == id
        else -> false
    }

fun isYTItemActive(
    item: YTItem,
    mediaMetadata: MediaMetadata?,
): Boolean = item.isActive(mediaMetadata)

@Composable
fun YTItemMenu(
    item: YTItem,
    navController: NavController,
    coroutineScope: CoroutineScope,
    onDismiss: () -> Unit,
) {
    when (item) {
        is SongItem -> {
            YouTubeSongMenu(
                song = item,
                navController = navController,
                onDismiss = onDismiss,
            )
        }

        is AlbumItem -> {
            YouTubeAlbumMenu(
                albumItem = item,
                navController = navController,
                onDismiss = onDismiss,
            )
        }

        is ArtistItem -> {
            YouTubeArtistMenu(
                artist = item,
                onDismiss = onDismiss,
            )
        }

        is PlaylistItem -> {
            YouTubePlaylistMenu(
                playlist = item,
                coroutineScope = coroutineScope,
                onDismiss = onDismiss,
            )
        }
    }
}

fun showYTItemMenu(
    menuState: MenuState,
    item: YTItem,
    navController: NavController,
    coroutineScope: CoroutineScope,
) {
    menuState.show {
        YTItemMenu(
            item = item,
            navController = navController,
            coroutineScope = coroutineScope,
            onDismiss = menuState::dismiss,
        )
    }
}

fun onYTItemClick(
    item: YTItem,
    navController: NavController,
    playerConnection: PlayerConnection,
) {
    when (item) {
        is SongItem -> {
            playerConnection.playQueue(
                YouTubeQueue(
                    item.endpoint ?: WatchEndpoint(videoId = item.id),
                    item.toMediaMetadata(),
                ),
            )
        }

        is AlbumItem -> {
            navController.navigate("album/${item.id}")
        }

        is ArtistItem -> {
            navController.navigate("artist/${item.id}")
        }

        is PlaylistItem -> {
            navController.navigate("online_playlist/${item.id}")
        }
    }
}
