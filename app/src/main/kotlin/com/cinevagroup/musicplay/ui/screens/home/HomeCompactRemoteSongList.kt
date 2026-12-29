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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.innertube.models.WatchEndpoint
import com.cinevagroup.musicplay.models.MediaMetadata
import com.cinevagroup.musicplay.models.toMediaMetadata
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.playback.queues.YouTubeQueue
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.RevealSeenState
import com.cinevagroup.musicplay.ui.component.MusicPlayTrackRow
import com.cinevagroup.musicplay.ui.component.MusicPlayTrackRowStyle
import com.cinevagroup.musicplay.ui.component.revealOnAppear
import com.cinevagroup.musicplay.ui.haptics.rememberMusicPlayHaptics
import com.cinevagroup.musicplay.ui.menu.YouTubeSongMenu
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.musicPlaySegmentPosition
import com.cinevagroup.musicplay.utils.joinByBullet
import com.cinevagroup.musicplay.utils.makeTimeString

private const val REMOTE_SONG_PAGE_SIZE = 4

@Composable
fun HomeCompactRemoteSongList(
    songs: List<SongItem>,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    modifier: Modifier = Modifier,
    revealSeenState: RevealSeenState? = null,
    revealKeyPrefix: String = "compact_remote_songs",
) {
    val pages = remember(songs) { songs.chunked(REMOTE_SONG_PAGE_SIZE) }
    if (pages.isEmpty()) return

    if (pages.size == 1) {
        HomeCompactRemoteSongPage(
            pageSongs = pages.first(),
            pageIndex = 0,
            mediaMetadata = mediaMetadata,
            isPlaying = isPlaying,
            navController = navController,
            playerConnection = playerConnection,
            menuState = menuState,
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
        HomeCompactRemoteSongPage(
            pageSongs = pages[pageIndex],
            pageIndex = pageIndex,
            mediaMetadata = mediaMetadata,
            isPlaying = isPlaying,
            navController = navController,
            playerConnection = playerConnection,
            menuState = menuState,
            revealSeenState = revealSeenState,
            revealKeyPrefix = revealKeyPrefix,
        )
    }
}

@Composable
private fun HomeCompactRemoteSongPage(
    pageSongs: List<SongItem>,
    pageIndex: Int,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    revealSeenState: RevealSeenState?,
    revealKeyPrefix: String,
    modifier: Modifier = Modifier,
) {
    val count = pageSongs.size
    val context = LocalContext.current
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
        pageSongs.forEachIndexed { index, song ->
            val globalIndex = pageIndex * REMOTE_SONG_PAGE_SIZE + index
            val durationMs = (song.duration ?: 0) * 1000L
            val subtitle =
                joinByBullet(
                    song.artists.joinToString { it.name },
                    makeTimeString(durationMs, context),
                )
            val openMenu = {
                haptics.longPress()
                menuState.show {
                    YouTubeSongMenu(
                        song = song,
                        navController = navController,
                        onDismiss = menuState::dismiss,
                    )
                }
            }
            val itemModifier =
                Modifier
                    .fillMaxWidth()
                    .then(
                        if (revealSeenState != null) {
                            Modifier.revealOnAppear(
                                key = "${revealKeyPrefix}_${song.id}_$globalIndex",
                                seenState = revealSeenState,
                                delayMillis = minOf(index, 4) * 60,
                            )
                        } else {
                            Modifier
                        },
                    )

            MusicPlayTrackRow(
                title = song.title,
                subtitle = subtitle,
                thumbnailUrl = song.thumbnail,
                durationMs = durationMs,
                isExplicit = song.explicit,
                onClick = {
                    playerConnection.playQueue(
                        YouTubeQueue(
                            song.endpoint ?: WatchEndpoint(videoId = song.id),
                            song.toMediaMetadata(),
                        ),
                    )
                },
                onLongClick = openMenu,
                onMenuClick = openMenu,
                style = MusicPlayTrackRowStyle.Segmented,
                segmentPosition = musicPlaySegmentPosition(index, count),
                segmentIndex = index,
                segmentCount = count,
                isActive = song.id == mediaMetadata()?.id,
                isPlaying = isPlaying(),
                modifier = itemModifier,
            )
        }
    }
}
