/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import com.cinevagroup.musicplay.constants.HomeShelfThumbnailCornerRadius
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
import com.cinevagroup.musicplay.ui.component.RevealSeenState
import com.cinevagroup.musicplay.ui.component.YouTubeGridItem
import com.cinevagroup.musicplay.ui.component.revealOnAppear
import com.cinevagroup.musicplay.ui.haptics.rememberMusicPlayHaptics
import com.cinevagroup.musicplay.ui.menu.YouTubeAlbumMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeArtistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubePlaylistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeSongMenu
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow

private const val COMPACT_GRID_PAGE_SIZE = 4

@Composable
fun HomeCompactYouTubeGrid(
    items: List<YTItem>,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    scope: CoroutineScope,
    modifier: Modifier = Modifier,
    revealSeenState: RevealSeenState? = null,
    revealKeyPrefix: String = "compact_grid",
) {
    val pages = remember(items) { items.chunked(COMPACT_GRID_PAGE_SIZE) }
    if (pages.isEmpty()) return

    if (pages.size == 1) {
        HomeCompactYouTubeGridPage(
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

    val tokens = LocalMusicPlayDesignTokens.current
    val pagerState = rememberPagerState(pageCount = { pages.size })
    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(start = tokens.sectionSpacingDp.dp, end = 36.dp),
        pageSpacing = tokens.cardSpacingDp.dp,
        verticalAlignment = Alignment.Top,
        modifier = modifier.fillMaxWidth(),
    ) { pageIndex ->
        HomeCompactYouTubeGridPage(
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
private fun HomeCompactYouTubeGridPage(
    pageItems: List<YTItem>,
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
    val rows = pageItems.chunked(2)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SegmentGap),
    ) {
        rows.forEachIndexed { rowIndex, rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(SettingsDimensions.SegmentGap),
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            ) {
                rowItems.forEachIndexed { columnIndex, item ->
                    val itemIndex = pageIndex * COMPACT_GRID_PAGE_SIZE + rowIndex * 2 + columnIndex
                    HomeCompactYouTubeGridCard(
                        item = item,
                        mediaMetadata = mediaMetadata,
                        isPlaying = isPlaying,
                        navController = navController,
                        playerConnection = playerConnection,
                        menuState = menuState,
                        scope = scope,
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .then(
                                    if (revealSeenState != null) {
                                        Modifier.revealOnAppear(
                                            key = "${revealKeyPrefix}_${item.id}_$itemIndex",
                                            seenState = revealSeenState,
                                            delayMillis = minOf(itemIndex, 4) * 60,
                                        )
                                    } else {
                                        Modifier
                                    },
                                ),
                    )
                }
                if (rowItems.size < 2) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HomeCompactYouTubeGridCard(
    item: YTItem,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    scope: CoroutineScope,
    modifier: Modifier = Modifier,
) {
    val colors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val haptics = rememberMusicPlayHaptics()
    val shape = rememberMusicPlayCardShape(
        tokens = tokens,
        radiusOverrideDp = (tokens.cornerRadiusDp * (SettingsDimensions.SegmentedCornerLarge.value / 16f)).coerceAtMost(32f),
    )
    val currentMetadata = mediaMetadata()

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .musicPlayClickable(
                    pressedScale = 0.96f,
                    onLongClick = {
                        haptics.longPress()
                        menuState.show {
                            when (item) {
                                is SongItem ->
                                    YouTubeSongMenu(
                                        song = item,
                                        navController = navController,
                                        onDismiss = menuState::dismiss,
                                    )
                                is AlbumItem ->
                                    YouTubeAlbumMenu(
                                        albumItem = item,
                                        navController = navController,
                                        onDismiss = menuState::dismiss,
                                    )
                                is ArtistItem ->
                                    YouTubeArtistMenu(
                                        artist = item,
                                        onDismiss = menuState::dismiss,
                                    )
                                is PlaylistItem ->
                                    YouTubePlaylistMenu(
                                        playlist = item,
                                        coroutineScope = scope,
                                        onDismiss = menuState::dismiss,
                                    )
                            }
                        }
                    },
                    onClick = {
                        when (item) {
                            is SongItem ->
                                playerConnection.playQueue(
                                    YouTubeQueue(
                                        item.endpoint ?: WatchEndpoint(videoId = item.id),
                                        item.toMediaMetadata(),
                                    ),
                                )
                            is AlbumItem -> navController.navigate("album/${item.id}")
                            is ArtistItem -> navController.navigate("artist/${item.id}")
                            is PlaylistItem -> navController.navigate("online_playlist/${item.id}")
                        }
                    },
                )
                .musicPlayHardShadow(
                    shape = shape,
                    enabled = tokens.hardShadowEnabled,
                )
                .musicPlayGlassCard(
                    shape = shape,
                    backgroundColor = colors.glassBackground,
                    borderColor = colors.glassBorder,
                )
                .clip(shape)
                .padding(SettingsDimensions.SpaceS),
    ) {
        YouTubeGridItem(
            item = item,
            isActive = item.id in listOf(currentMetadata?.album?.id, currentMetadata?.id),
            isPlaying = isPlaying(),
            coroutineScope = scope,
            thumbnailRatio = 1f,
            thumbnailCornerRadius = HomeShelfThumbnailCornerRadius,
            thumbnailModifier =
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
                    isCircle = item is ArtistItem,
                ),
            fillMaxWidth = true,
        )
    }
}
