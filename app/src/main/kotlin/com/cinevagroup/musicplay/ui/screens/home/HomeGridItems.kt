/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.home

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import com.cinevagroup.musicplay.constants.GridThumbnailHeight
import com.cinevagroup.musicplay.constants.HomeShelfThumbnailCornerRadius
import com.cinevagroup.musicplay.db.entities.Album
import com.cinevagroup.musicplay.db.entities.Artist
import com.cinevagroup.musicplay.db.entities.LocalItem
import com.cinevagroup.musicplay.db.entities.Playlist
import com.cinevagroup.musicplay.db.entities.Song
import com.cinevagroup.musicplay.extensions.togglePlayPause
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
import com.cinevagroup.musicplay.ui.component.AlbumGridItem
import com.cinevagroup.musicplay.ui.component.ArtistGridItem
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.SongGridItem
import com.cinevagroup.musicplay.ui.component.YouTubeGridItem
import com.cinevagroup.musicplay.ui.haptics.rememberMusicPlayHaptics
import com.cinevagroup.musicplay.ui.menu.AlbumMenu
import com.cinevagroup.musicplay.ui.menu.ArtistMenu
import com.cinevagroup.musicplay.ui.menu.SongMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeAlbumMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeArtistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubePlaylistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeSongMenu
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlaySurfaceColor
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow

@Composable
internal fun YouTubeGridItemWrapper(
    item: YTItem,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    scope: CoroutineScope,
    modifier: Modifier = Modifier,
    visibleItems: List<YTItem>? = null,
    clickedIndex: Int = -1,
    sectionTitle: String? = null,
    cardWidth: Dp = GridThumbnailHeight,
    artistSize: Dp = GridThumbnailHeight,
) {
    val haptics = rememberMusicPlayHaptics()
    val tokens = LocalMusicPlayDesignTokens.current
    val outerCardShape = rememberMusicPlayCardShape(tokens = tokens)
    val pixelCardBg = MaterialTheme.colorScheme.surfaceContainerLow
    val shadowPad = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp
    val thumbnailHeight =
        when (item) {
            is ArtistItem -> artistSize
            else -> cardWidth
        }

    val itemModifier =
        modifier
            .padding(end = shadowPad, bottom = shadowPad)
            .focusable()
            .musicPlayClickable(
                pressedScale = 0.96f,
                onLongClick = {
                    haptics.longPress()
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
                                    coroutineScope = scope,
                                    onDismiss = menuState::dismiss,
                                )
                            }
                        }
                    }
                },
                onClick = {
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
                },
            )
            .then(
                if (tokens.pixelCornersEnabled) {
                    Modifier
                        .musicPlayHardShadow(
                            shape = outerCardShape,
                            enabled = tokens.hardShadowEnabled,
                            offsetX = 2.dp,
                            offsetY = 2.dp,
                        )
                        .musicPlayGlassCard(shape = outerCardShape)
                        .padding(8.dp)
                } else {
                    Modifier
                },
            )
    val thumbnailModifier =
        Modifier.containerTransformSource(
            key =
                when (item) {
                    is AlbumItem -> "album-${item.id}"
                    is ArtistItem -> "artist-${item.id}"
                    is PlaylistItem -> "playlist-${item.id}"
                    else -> null
                },
            cornerRadius = HomeShelfThumbnailCornerRadius,
            coverUrl = item.thumbnail,
            isCircle = item is ArtistItem && !tokens.pixelCornersEnabled,
        )
    if (tokens.pixelCornersEnabled) {
        CompositionLocalProvider(LocalMusicPlaySurfaceColor provides pixelCardBg) {
            YouTubeGridItemLeaf(
                item = item,
                mediaMetadata = mediaMetadata,
                isPlaying = isPlaying,
                scope = scope,
                thumbnailHeight = thumbnailHeight,
                thumbnailModifier = thumbnailModifier,
                modifier = itemModifier,
            )
        }
    } else {
        YouTubeGridItemLeaf(
            item = item,
            mediaMetadata = mediaMetadata,
            isPlaying = isPlaying,
            scope = scope,
            thumbnailHeight = thumbnailHeight,
            thumbnailModifier = thumbnailModifier,
            modifier = itemModifier,
        )
    }
}

@Composable
private fun YouTubeGridItemLeaf(
    item: YTItem,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    scope: CoroutineScope,
    thumbnailHeight: Dp,
    thumbnailModifier: Modifier,
    modifier: Modifier,
) {
    val currentMetadata = mediaMetadata()
    YouTubeGridItem(
        item = item,
        isActive = item.id == currentMetadata?.album?.id || item.id == currentMetadata?.id,
        isPlaying = isPlaying(),
        coroutineScope = scope,
        thumbnailRatio = 1f,
        thumbnailHeight = thumbnailHeight,
        thumbnailCornerRadius = HomeShelfThumbnailCornerRadius,
        thumbnailModifier = thumbnailModifier,
        modifier = modifier,
    )
}

@Composable
internal fun LocalGridItem(
    item: LocalItem,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    scope: CoroutineScope,
    modifier: Modifier = Modifier,
    cardWidth: Dp = GridThumbnailHeight,
    artistSize: Dp = GridThumbnailHeight,
) {
    val haptics = rememberMusicPlayHaptics()
    val tokens = LocalMusicPlayDesignTokens.current
    val outerCardShape = rememberMusicPlayCardShape(tokens = tokens)
    val pixelCardBg = MaterialTheme.colorScheme.surfaceContainerLow
    val shadowPad = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp
    val pixelCardModifier =
        if (tokens.pixelCornersEnabled) {
            Modifier
                .musicPlayHardShadow(
                    shape = outerCardShape,
                    enabled = tokens.hardShadowEnabled,
                    offsetX = 2.dp,
                    offsetY = 2.dp,
                )
                .musicPlayGlassCard(shape = outerCardShape)
                .padding(8.dp)
        } else {
            Modifier
        }
    val wrapPixelCard: @Composable (@Composable () -> Unit) -> Unit = { content ->
        if (tokens.pixelCornersEnabled) {
            CompositionLocalProvider(LocalMusicPlaySurfaceColor provides pixelCardBg) {
                content()
            }
        } else {
            content()
        }
    }
    when (item) {
        is Song -> {
            wrapPixelCard {
                LocalSongGridItemLeaf(
                    song = item,
                    mediaMetadata = mediaMetadata,
                    isPlaying = isPlaying,
                    cardWidth = cardWidth,
                    modifier =
                        modifier
                            .fillMaxWidth()
                            .padding(end = shadowPad, bottom = shadowPad)
                            .focusable()
                            .musicPlayClickable(
                                pressedScale = 0.96f,
                                onLongClick = {
                                    haptics.longPress()
                                    menuState.show {
                                        SongMenu(
                                            originalSong = item,
                                            navController = navController,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                                onClick = {
                                    if (item.id == mediaMetadata()?.id) {
                                        playerConnection.player.togglePlayPause()
                                    } else {
                                        playerConnection.playQueue(YouTubeQueue.radio(item.toMediaMetadata()))
                                    }
                                },
                            )
                            .then(pixelCardModifier),
                )
            }
        }

        is Album -> {
            wrapPixelCard {
                LocalAlbumGridItemLeaf(
                    album = item,
                    mediaMetadata = mediaMetadata,
                    isPlaying = isPlaying,
                    scope = scope,
                    cardWidth = cardWidth,
                    thumbnailModifier =
                        Modifier.containerTransformSource(
                            key = "album-${item.id}",
                            cornerRadius = HomeShelfThumbnailCornerRadius,
                            coverUrl = item.album.thumbnailUrl,
                        ),
                    modifier =
                        modifier
                            .fillMaxWidth()
                            .padding(end = shadowPad, bottom = shadowPad)
                            .focusable()
                            .musicPlayClickable(
                                pressedScale = 0.96f,
                                onLongClick = {
                                    haptics.longPress()
                                    menuState.show {
                                        AlbumMenu(
                                            originalAlbum = item,
                                            navController = navController,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                                onClick = { navController.navigate("album/${item.id}") },
                            )
                            .then(pixelCardModifier),
                )
            }
        }

        is Artist -> {
            wrapPixelCard {
                ArtistGridItem(
                    artist = item,
                    thumbnailHeight = artistSize,
                    thumbnailModifier =
                        Modifier.containerTransformSource(
                            key = "artist-${item.id}",
                            coverUrl = item.artist.thumbnailUrl,
                            isCircle = !tokens.pixelCornersEnabled,
                        ),
                    modifier =
                        modifier
                            .fillMaxWidth()
                            .padding(end = shadowPad, bottom = shadowPad)
                            .focusable()
                            .musicPlayClickable(
                                pressedScale = 0.96f,
                                onLongClick = {
                                    haptics.longPress()
                                    menuState.show {
                                        ArtistMenu(
                                            originalArtist = item,
                                            coroutineScope = scope,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                                onClick = { navController.navigate("artist/${item.id}") },
                            )
                            .then(pixelCardModifier),
                )
            }
        }

        is Playlist -> { /* Not displayed */ }
    }
}

@Composable
private fun LocalSongGridItemLeaf(
    song: Song,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    cardWidth: Dp,
    modifier: Modifier,
) {
    SongGridItem(
        song = song,
        thumbnailHeight = cardWidth,
        thumbnailCornerRadius = HomeShelfThumbnailCornerRadius,
        modifier = modifier,
        isActive = song.id == mediaMetadata()?.id,
        isPlaying = isPlaying(),
    )
}

@Composable
private fun LocalAlbumGridItemLeaf(
    album: Album,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    scope: CoroutineScope,
    cardWidth: Dp,
    thumbnailModifier: Modifier,
    modifier: Modifier,
) {
    AlbumGridItem(
        album = album,
        isActive = album.id == mediaMetadata()?.album?.id,
        isPlaying = isPlaying(),
        coroutineScope = scope,
        thumbnailHeight = cardWidth,
        thumbnailCornerRadius = HomeShelfThumbnailCornerRadius,
        thumbnailModifier = thumbnailModifier,
        modifier = modifier,
    )
}
