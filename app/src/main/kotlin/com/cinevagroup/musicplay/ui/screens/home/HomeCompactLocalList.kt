/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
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
import com.cinevagroup.musicplay.ui.component.revealOnAppear
import com.cinevagroup.musicplay.ui.haptics.rememberMusicPlayHaptics
import com.cinevagroup.musicplay.ui.menu.SongMenu
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.musicPlaySegmentPosition

private const val HOME_COMPACT_PAGE_SIZE = 4

@Composable
fun HomeCompactLocalList(
    items: List<LocalItem>,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    scope: CoroutineScope,
    modifier: Modifier = Modifier,
    revealSeenState: RevealSeenState? = null,
    revealKeyPrefix: String = "compact_local",
) {
    val pages = remember(items) { items.chunked(HOME_COMPACT_PAGE_SIZE) }
    if (pages.isEmpty()) return

    if (pages.size == 1) {
        HomeCompactLocalPage(
            pageItems = pages.first(),
            pageIndex = 0,
            mediaMetadata = mediaMetadata,
            isPlaying = isPlaying,
            navController = navController,
            playerConnection = playerConnection,
            menuState = menuState,
            scope = scope,
            revealSeenState = revealSeenState,
            revealKeyPrefix = revealKeyPrefix,
            modifier =
                modifier
                    .fillMaxWidth()
                    .padding(horizontal = HomeLayoutConfig.shelfHorizontalPadding),
        )
        return
    }

    val pagerState = rememberPagerState(pageCount = { pages.size })
    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(start = 16.dp, end = 40.dp),
        pageSpacing = 12.dp,
        verticalAlignment = Alignment.Top,
        modifier = modifier.fillMaxWidth(),
    ) { pageIndex ->
        HomeCompactLocalPage(
            pageItems = pages[pageIndex],
            pageIndex = pageIndex,
            mediaMetadata = mediaMetadata,
            isPlaying = isPlaying,
            navController = navController,
            playerConnection = playerConnection,
            menuState = menuState,
            scope = scope,
            revealSeenState = revealSeenState,
            revealKeyPrefix = revealKeyPrefix,
        )
    }
}

@Composable
private fun HomeCompactLocalPage(
    pageItems: List<LocalItem>,
    pageIndex: Int,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    scope: CoroutineScope,
    revealSeenState: RevealSeenState?,
    revealKeyPrefix: String,
    modifier: Modifier = Modifier,
) {
    val count = pageItems.size
    val haptics = rememberMusicPlayHaptics()
    val tokens = LocalMusicPlayDesignTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                end = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp,
                bottom = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(if (tokens.pixelCornersEnabled) 3.dp else SettingsDimensions.SegmentGap),
    ) {
        pageItems.forEachIndexed { index, item ->
            val globalIndex = pageIndex * HOME_COMPACT_PAGE_SIZE + index
            val position = musicPlaySegmentPosition(index, count)
            val itemModifier =
                Modifier
                    .fillMaxWidth()
                    .then(
                        if (revealSeenState != null) {
                            Modifier.revealOnAppear(
                                key = "${revealKeyPrefix}_${item.id}_$globalIndex",
                                seenState = revealSeenState,
                                delayMillis = minOf(index, 4) * 60,
                            )
                        } else {
                            Modifier
                        },
                    )

            when (item) {
                is Song -> {
                    MusicPlayTrackRow(
                        song = item,
                        onClick = {
                            if (item.id == mediaMetadata()?.id) {
                                playerConnection.player.togglePlayPause()
                            } else {
                                playerConnection.playQueue(
                                    if (item.song.isLocal) {
                                        ListQueue(items = listOf(item.toMediaItem()))
                                    } else {
                                        YouTubeQueue.radio(item.toMediaMetadata())
                                    },
                                )
                            }
                        },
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
                        onMenuClick = {
                            haptics.longPress()
                            menuState.show {
                                SongMenu(
                                    originalSong = item,
                                    navController = navController,
                                    onDismiss = menuState::dismiss,
                                )
                            }
                        },
                        style = MusicPlayTrackRowStyle.Segmented,
                        segmentPosition = position,
                        segmentIndex = index,
                        segmentCount = count,
                        showInLibraryIcon = true,
                        isActive = item.id == mediaMetadata()?.id,
                        isPlaying = isPlaying(),
                        isSwipeable = false,
                        modifier = itemModifier,
                    )
                }

                else -> {
                    HomeCompactLocalItemRow(
                        item = item,
                        index = index,
                        count = count,
                        position = position,
                        mediaMetadata = mediaMetadata,
                        isPlaying = isPlaying,
                        navController = navController,
                        menuState = menuState,
                        scope = scope,
                        modifier = itemModifier,
                    )
                }
            }
        }
    }
}
