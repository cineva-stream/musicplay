/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.search

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.extensions.togglePlayPause
import com.cinevagroup.musicplay.innertube.models.AlbumItem
import com.cinevagroup.musicplay.innertube.models.ArtistItem
import com.cinevagroup.musicplay.innertube.models.PlaylistItem
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.innertube.models.YTItem
import com.cinevagroup.musicplay.models.MediaMetadata
import com.cinevagroup.musicplay.models.toMediaMetadata
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.playback.queues.YouTubeQueue
import com.cinevagroup.musicplay.ui.component.LocalMenuState
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.YouTubeListItem
import com.cinevagroup.musicplay.ui.menu.YouTubeAlbumMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeArtistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubePlaylistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeSongMenu
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.MusicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.theme.musicPlayCombinedClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow

@Composable
fun LazyItemScope.OnlineSearchItemRow(
    item: YTItem,
    navController: NavController,
    playerConnection: PlayerConnection,
    isPlaying: Boolean,
    mediaMetadata: MediaMetadata?,
    coroutineScope: CoroutineScope,
    position: MusicPlaySegmentPosition = MusicPlaySegmentPosition.Single,
    modifier: Modifier = Modifier,
    menuState: MenuState = LocalMenuState.current,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val shadowPad = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp
    val shape = segmentedSearchItemShape(position)
    val longClick = {
        menuState.show {
            when (item) {
                is SongItem -> {
                    YouTubeSongMenu(
                        song = item,
                        navController = navController,
                        onDismiss = menuState::dismiss,
                    )
                }

                is AlbumItem -> {
                    YouTubeAlbumMenu(
                        albumItem = item,
                        navController = navController,
                        onDismiss = menuState::dismiss,
                    )
                }

                is ArtistItem -> {
                    YouTubeArtistMenu(
                        artist = item,
                        onDismiss = menuState::dismiss,
                    )
                }

                is PlaylistItem -> {
                    YouTubePlaylistMenu(
                        playlist = item,
                        coroutineScope = coroutineScope,
                        onDismiss = menuState::dismiss,
                    )
                }
            }
        }
    }
    YouTubeListItem(
        item = item,
        viewCountText = (item as? SongItem)?.viewCountText,
        isActive =
            when (item) {
                is SongItem -> mediaMetadata?.id == item.id
                is AlbumItem -> mediaMetadata?.album?.id == item.id
                else -> false
            },
        isPlaying = isPlaying,
        trailingContent = {
            IconButton(
                onClick = longClick,
            ) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    contentDescription = null,
                )
            }
        },
        modifier =
            modifier
                .padding(horizontal = SettingsDimensions.ScreenHorizontalPadding)
                .padding(end = shadowPad, bottom = shadowPad)
                .containerTransformSource(
                    key =
                        when (item) {
                            is AlbumItem -> "album-${item.id}"
                            is ArtistItem -> "artist-${item.id}"
                            is PlaylistItem -> "playlist-${item.id}"
                            else -> null
                        },
                    coverUrl = item.thumbnail,
                )
                .musicPlayCombinedClickable(
                    onClick = {
                        when (item) {
                            is SongItem -> {
                                if (item.id == mediaMetadata?.id) {
                                    playerConnection.player.togglePlayPause()
                                } else {
                                    playerConnection.playQueue(YouTubeQueue.radio(item.toMediaMetadata()))
                                }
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
                    },
                    onLongClick = longClick,
                )
                .musicPlayHardShadow(
                    shape = shape,
                    enabled = tokens.hardShadowEnabled,
                    offsetX = 2.dp,
                    offsetY = 2.dp,
                    segmentPosition = position,
                )
                .musicPlayGlassCard(
                    shape = shape,
                    position = position,
                )
                .clip(shape)
                .animateItem(),
    )
}
