/*
 * ArchiveTune (2026)
 * Â© Rukamori â€” github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.cinevagroup.musicplay.ui.screens.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.extensions.togglePlayPause
import com.cinevagroup.musicplay.innertube.models.AlbumItem
import com.cinevagroup.musicplay.innertube.models.ArtistItem
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.models.toMediaMetadata
import com.cinevagroup.musicplay.playback.queues.YouTubeQueue
import com.cinevagroup.musicplay.ui.component.LocalMenuState
import com.cinevagroup.musicplay.ui.component.NavigationTitle
import com.cinevagroup.musicplay.ui.component.RevealSeenState
import com.cinevagroup.musicplay.ui.component.YouTubeGridItem
import com.cinevagroup.musicplay.ui.component.MusicPlayTrackRow
import com.cinevagroup.musicplay.ui.component.MusicPlayTrackRowStyle
import com.cinevagroup.musicplay.ui.component.rememberRevealSeenState
import com.cinevagroup.musicplay.ui.component.revealOnAppear
import com.cinevagroup.musicplay.ui.haptics.rememberMusicPlayHaptics
import com.cinevagroup.musicplay.ui.main.LocalPlayerConnection
import com.cinevagroup.musicplay.ui.menu.YouTubeAlbumMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeArtistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeSongMenu
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.screens.home.HomeLayoutConfig
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.musicPlayCombinedClickable
import com.cinevagroup.musicplay.ui.theme.musicPlaySegmentPosition
import com.cinevagroup.musicplay.utils.joinByBullet

@Composable
internal fun SuggestedSongsSection(
    songs: List<SongItem>,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    if (songs.isEmpty()) return

    val playerConnection = LocalPlayerConnection.current ?: return
    val menuState = LocalMenuState.current
    val haptics = rememberMusicPlayHaptics()
    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()

    val sectionTitle = stringResource(R.string.search_suggested_songs)
    SectionContainer(
        title = sectionTitle,
        modifier = modifier,
    ) {
        val visibleSongs = remember(songs) { songs.take(6) }

        Column(
            verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SegmentGap),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = SuggestedSongGroupHorizontalPadding,
                        vertical = SuggestedSongGroupVerticalPadding,
                    ),
        ) {
            visibleSongs.forEachIndexed { index, song ->
                val openSongMenu = {
                    menuState.show {
                        YouTubeSongMenu(
                            song = song,
                            navController = navController,
                            onDismiss = menuState::dismiss,
                        )
                    }
                }
                val segmentPosition =
                    remember(index, visibleSongs.size) {
                        musicPlaySegmentPosition(index, visibleSongs.size)
                    }
                MusicPlayTrackRow(
                    title = song.title,
                    subtitle = joinByBullet(song.artists.joinToString { it.name }, song.viewCountText),
                    thumbnailUrl = song.thumbnail,
                    durationMs = (song.duration ?: 0) * 1000L,
                    isExplicit = song.explicit,
                    onClick = {
                        if (song.id == mediaMetadata?.id) {
                            playerConnection.player.togglePlayPause()
                        } else {
                            playerConnection.playQueue(YouTubeQueue.radio(song.toMediaMetadata()))
                        }
                    },
                    onLongClick = {
                        haptics.longPress()
                        openSongMenu()
                    },
                    onMenuClick = openSongMenu,
                    isActive = song.id == mediaMetadata?.id,
                    isPlaying = isPlaying,
                    style = MusicPlayTrackRowStyle.Segmented,
                    segmentPosition = segmentPosition,
                    segmentIndex = index,
                    segmentCount = visibleSongs.size,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
@Composable
internal fun TrendingAlbumsSection(
    albums: List<AlbumItem>,
    navController: NavController,
    modifier: Modifier = Modifier,
    revealSeenState: RevealSeenState = rememberRevealSeenState(),
) {
    if (albums.isEmpty()) return

    val playerConnection = LocalPlayerConnection.current ?: return
    val menuState = LocalMenuState.current
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()
    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    NavigationTitle(
        title = stringResource(R.string.top_albums),
        modifier = modifier,
    )
    BoxWithConstraints {
        val cardWidth = HomeLayoutConfig.cardWidth(maxWidth)

        LazyRow(
            contentPadding = PaddingValues(horizontal = HomeLayoutConfig.shelfHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(HomeLayoutConfig.shelfSpacing),
        ) {
            itemsIndexed(
                items = albums,
                key = { _, album -> album.id },
                contentType = { _, _ -> "trending_album" },
            ) { index, album ->
                YouTubeGridItem(
                    item = album,
                    isActive = mediaMetadata?.album?.id == album.id,
                    isPlaying = isPlaying,
                    fillMaxWidth = false,
                    thumbnailRatio = 1f,
                    thumbnailHeight = cardWidth,
                    coroutineScope = coroutineScope,
                    modifier =
                        Modifier
                            .revealOnAppear(
                                key = "search_trending_album_${album.id}_$index",
                                seenState = revealSeenState,
                                delayMillis = minOf(index, 4) * 60,
                            )
                            .containerTransformSource(
                                key = "album-${album.id}",
                                coverUrl = album.thumbnail,
                            )
                            .musicPlayCombinedClickable(
                                onClick = {
                                    navController.navigate("album/${album.id}")
                                },
                                onLongClick = {
                                    menuState.show {
                                        YouTubeAlbumMenu(
                                            albumItem = album,
                                            navController = navController,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                            ).animateItem(),
                )
            }
        }
    }
}

@Composable
internal fun SuggestedArtistsSection(
    artists: List<ArtistItem>,
    navController: NavController,
    modifier: Modifier = Modifier,
    revealSeenState: RevealSeenState = rememberRevealSeenState(),
) {
    if (artists.isEmpty()) return

    val menuState = LocalMenuState.current

    NavigationTitle(
        title = stringResource(R.string.stats_unique_artists),
        modifier = modifier,
    )
    BoxWithConstraints {
        val artistSize = HomeLayoutConfig.artistSize(maxWidth)

        LazyRow(
            contentPadding = PaddingValues(horizontal = HomeLayoutConfig.shelfHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(HomeLayoutConfig.shelfSpacing),
        ) {
            itemsIndexed(
                items = artists,
                key = { _, artist -> artist.id },
                contentType = { _, _ -> "trending_artist" },
            ) { index, artist ->
                YouTubeGridItem(
                    item = artist,
                    fillMaxWidth = false,
                    thumbnailRatio = 1f,
                    thumbnailHeight = artistSize,
                    modifier =
                        Modifier
                            .revealOnAppear(
                                key = "search_suggested_artist_${artist.id}_$index",
                                seenState = revealSeenState,
                                delayMillis = minOf(index, 4) * 60,
                            )
                            .musicPlayCombinedClickable(
                                onClick = {
                                    navController.navigate("artist/${artist.id}")
                                },
                                onLongClick = {
                                    menuState.show {
                                        YouTubeArtistMenu(
                                            artist = artist,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                            ).animateItem(),
                )
            }
        }
    }
}
@Composable
private fun SectionContainer(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    NavigationTitle(
        title = title,
        modifier = modifier,
    )
    content()
}
