/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed as lazyRowItemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlin.math.min
import kotlinx.coroutines.CoroutineScope
import com.cinevagroup.musicplay.constants.ListItemHeight
import com.cinevagroup.musicplay.db.entities.LocalItem
import com.cinevagroup.musicplay.db.entities.Song
import com.cinevagroup.musicplay.extensions.toMediaItem
import com.cinevagroup.musicplay.extensions.togglePlayPause
import com.cinevagroup.musicplay.models.MediaMetadata
import com.cinevagroup.musicplay.models.toMediaMetadata
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.playback.queues.ListQueue
import com.cinevagroup.musicplay.playback.queues.YouTubeQueue
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.RevealSeenState
import com.cinevagroup.musicplay.ui.component.MusicPlayTrackRow
import com.cinevagroup.musicplay.ui.component.MusicPlayTrackRowStyle
import com.cinevagroup.musicplay.ui.component.rememberRevealSeenState
import com.cinevagroup.musicplay.ui.haptics.rememberMusicPlayHaptics
import com.cinevagroup.musicplay.ui.menu.SongMenu
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.YdsInsets
import com.cinevagroup.musicplay.ui.theme.musicPlaySegmentPosition

@Composable
fun KeepListeningSection(
    keepListening: List<LocalItem>,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    scope: CoroutineScope,
    modifier: Modifier = Modifier,
    revealSeenState: RevealSeenState = rememberRevealSeenState(),
) {
    HomeCompactLocalList(
        items = keepListening,
        mediaMetadata = mediaMetadata,
        isPlaying = isPlaying,
        navController = navController,
        playerConnection = playerConnection,
        menuState = menuState,
        scope = scope,
        modifier = modifier,
        revealSeenState = revealSeenState,
        revealKeyPrefix = "keep_listening",
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ForgottenFavoritesSection(
    forgottenFavorites: List<Song>,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    horizontalLazyGridItemWidth: Dp,
    lazyGridState: LazyGridState,
    snapLayoutInfoProvider: SnapLayoutInfoProvider,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    modifier: Modifier = Modifier,
) {
    val rows = min(4, forgottenFavorites.size)
    val distinctForgottenFavorites = remember(forgottenFavorites) { forgottenFavorites.distinctBy { it.id } }
    val haptics = rememberMusicPlayHaptics()
    val tokens = LocalMusicPlayDesignTokens.current

    if (tokens.pixelCornersEnabled && rows > 0) {
        val pages = remember(distinctForgottenFavorites, rows) { distinctForgottenFavorites.chunked(rows) }
        val listState = rememberLazyListState()
        LazyRow(
            state = listState,
            flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = modifier.fillMaxWidth(),
        ) {
            lazyRowItemsIndexed(
                items = pages,
                key = { pageIndex, page -> "forgotten_page_${page.firstOrNull()?.id ?: pageIndex}" },
                contentType = { _, _ -> "forgotten_favorite_page" },
            ) { _, pageSongs ->
                val count = pageSongs.size
                Column(
                    modifier = Modifier.width(horizontalLazyGridItemWidth),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    pageSongs.forEachIndexed { index, song ->
                        val currentMetadata = mediaMetadata()
                        MusicPlayTrackRow(
                            song = song,
                            onClick = {
                                if (song.id == mediaMetadata()?.id) {
                                    playerConnection.player.togglePlayPause()
                                } else {
                                    playerConnection.playQueue(
                                        if (song.song.isLocal) {
                                            ListQueue(items = listOf(song.toMediaItem()))
                                        } else {
                                            YouTubeQueue.radio(song.toMediaMetadata())
                                        },
                                    )
                                }
                            },
                            onLongClick = {
                                haptics.longPress()
                                menuState.show {
                                    SongMenu(
                                        originalSong = song,
                                        navController = navController,
                                        onDismiss = menuState::dismiss,
                                    )
                                }
                            },
                            onMenuClick = {
                                haptics.longPress()
                                menuState.show {
                                    SongMenu(
                                        originalSong = song,
                                        navController = navController,
                                        onDismiss = menuState::dismiss,
                                    )
                                }
                            },
                            style = MusicPlayTrackRowStyle.Segmented,
                            segmentPosition = musicPlaySegmentPosition(index, count),
                            segmentIndex = index,
                            segmentCount = count,
                            showInLibraryIcon = true,
                            isActive = song.id == currentMetadata?.id,
                            isPlaying = isPlaying(),
                            isSwipeable = false,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .focusable(),
                        )
                    }
                }
            }
        }
        return
    }

    LazyHorizontalGrid(
        state = lazyGridState,
        rows = GridCells.Fixed(rows),
        flingBehavior = rememberSnapFlingBehavior(snapLayoutInfoProvider),
        contentPadding =
            YdsInsets.stableSystemBars
                .only(WindowInsetsSides.Horizontal)
                .asPaddingValues(),
        modifier =
            modifier
                .fillMaxWidth()
                .height(ListItemHeight * rows),
    ) {
        itemsIndexed(
            items = distinctForgottenFavorites,
            key = { index, song -> "${song.id}_$index" },
            contentType = { _, _ -> "forgotten_favorite_song" },
        ) { index, song ->
            val currentMetadata = mediaMetadata()
            MusicPlayTrackRow(
                song = song,
                onClick = {
                    if (song.id == mediaMetadata()?.id) {
                        playerConnection.player.togglePlayPause()
                    } else {
                        playerConnection.playQueue(
                            if (song.song.isLocal) {
                                ListQueue(items = listOf(song.toMediaItem()))
                            } else {
                                YouTubeQueue.radio(song.toMediaMetadata())
                            },
                        )
                    }
                },
                onLongClick = {
                    haptics.longPress()
                    menuState.show {
                        SongMenu(
                            originalSong = song,
                            navController = navController,
                            onDismiss = menuState::dismiss,
                        )
                    }
                },
                onMenuClick = {
                    haptics.longPress()
                    menuState.show {
                        SongMenu(
                            originalSong = song,
                            navController = navController,
                            onDismiss = menuState::dismiss,
                        )
                    }
                },
                showInLibraryIcon = true,
                isActive = song.id == currentMetadata?.id,
                isPlaying = isPlaying(),
                isSwipeable = false,
                modifier =
                    Modifier
                        .width(horizontalLazyGridItemWidth)
                        .focusable(),
            )
        }
    }
}
