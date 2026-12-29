/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.cinevagroup.musicplay.ui.screens.playlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.cinevagroup.musicplay.ui.component.MusicPlayButton
import com.cinevagroup.musicplay.ui.component.MusicPlayButtonVariant
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastAny
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.valentinilk.shimmer.shimmer
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.constants.AppBarHeight
import com.cinevagroup.musicplay.constants.SwipeToSongKey
import com.cinevagroup.musicplay.extensions.toMediaItem
import com.cinevagroup.musicplay.innertube.models.PlaylistItem
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.ui.component.DraggableScrollbar
import com.cinevagroup.musicplay.ui.component.SwipeToSongBox
import com.cinevagroup.musicplay.ui.component.MusicPlayEmptyState
import com.cinevagroup.musicplay.ui.component.MusicPlayTrackRow
import com.cinevagroup.musicplay.ui.component.rememberEffectiveLiked
import com.cinevagroup.musicplay.utils.joinByBullet
import com.cinevagroup.musicplay.utils.rememberPreference
import com.cinevagroup.musicplay.ui.component.MusicPlayMood
import com.cinevagroup.musicplay.ui.component.shimmer.ButtonPlaceholder
import com.cinevagroup.musicplay.ui.component.shimmer.ListItemPlaceHolder
import com.cinevagroup.musicplay.ui.component.shimmer.ShimmerHost
import com.cinevagroup.musicplay.ui.component.shimmer.TextPlaceholder
import com.cinevagroup.musicplay.ui.main.LocalDatabase
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.utils.HeaderDownloadState
import com.cinevagroup.musicplay.ui.utils.formatCompactCount

fun filterPlaylistSongs(
    songs: List<SongItem>,
    query: String,
): List<Pair<Int, SongItem>> {
    if (query.isEmpty()) {
        return songs.mapIndexed { index, song -> index to song }
    }
    return songs
        .mapIndexed { index, song -> index to song }
        .filter { (_, song) ->
            song.title.contains(query, ignoreCase = true) ||
                song.artists.fastAny { it.name.contains(query, ignoreCase = true) }
        }
}

fun LazyListScope.onlinePlaylistShimmerItem() {
    item(key = ONLINE_PLAYLIST_KEY_SHIMMER, contentType = CONTENT_TYPE_ONLINE_PLAYLIST_SHIMMER) {
        val tokens = LocalMusicPlayDesignTokens.current
        val actionShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = 24f)
        ShimmerHost {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TextPlaceholder(
                    height = 28.dp,
                    modifier =
                        Modifier.fillMaxWidth(0.6f).padding(horizontal = 32.dp),
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextPlaceholder(
                    height = 20.dp,
                    modifier = Modifier.fillMaxWidth(0.4f),
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    repeat(2) {
                        TextPlaceholder(
                            height = 32.dp,
                            modifier = Modifier.width(80.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .shimmer()
                                .clip(actionShape)
                                .background(MaterialTheme.colorScheme.onSurface),
                    )
                    ButtonPlaceholder(modifier = Modifier.weight(1f).height(48.dp))
                    ButtonPlaceholder(modifier = Modifier.weight(1f).height(48.dp))
                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .shimmer()
                                .clip(actionShape)
                                .background(MaterialTheme.colorScheme.onSurface),
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            repeat(6) { ListItemPlaceHolder() }
        }
    }
}

fun LazyListScope.onlinePlaylistHeaderItem(
    playlist: PlaylistItem,
    isBookmarked: Boolean,
    downloadState: HeaderDownloadState,
    systemBarsTopPadding: Dp,
    actions: OnlinePlaylistActions,
    headerProgress: () -> Float,
    disableBlur: Boolean = false,
    isCollectionPlaying: Boolean = false,
    onPlayClick: () -> Unit = actions.onPlay,
) {
    item(key = ONLINE_PLAYLIST_KEY_HEADER, contentType = CONTENT_TYPE_ONLINE_PLAYLIST_HEADER) {
        OnlinePlaylistHeroSection(
            playlist = playlist,
            isBookmarked = isBookmarked,
            downloadState = downloadState,
            systemBarsTopPadding = systemBarsTopPadding,
            actions = actions,
            headerProgress = headerProgress,
            disableBlur = disableBlur,
            isCollectionPlaying = isCollectionPlaying,
            onPlayClick = onPlayClick,
            modifier = Modifier.animateItem(),
        )
    }
}

fun LazyListScope.onlinePlaylistEmptyItem() {
    item(key = ONLINE_PLAYLIST_KEY_EMPTY, contentType = CONTENT_TYPE_ONLINE_PLAYLIST_EMPTY) {
        MusicPlayEmptyState(
            title = stringResource(R.string.empty_playlist),
            subtitle = stringResource(R.string.empty_playlist_desc),
            mood = MusicPlayMood.Oops,
        )
    }
}

fun LazyListScope.onlinePlaylistSongItems(
    wrappedSongs: List<WrappedSongItem>,
    viewCounts: Map<String, Int>,
    activeMediaId: String?,
    isPlaying: Boolean,
    selection: Boolean,
    hideExplicit: Boolean,
    actions: OnlinePlaylistActions,
) {
    items(
        items = wrappedSongs,
        key = { onlinePlaylistSongKey(it) },
        contentType = { CONTENT_TYPE_ONLINE_PLAYLIST_SONG },
    ) { song ->
        OnlinePlaylistSongRow(
            song = song,
            viewCounts = viewCounts,
            activeMediaId = activeMediaId,
            isPlaying = isPlaying,
            selection = selection,
            hideExplicit = hideExplicit,
            actions = actions,
        )
    }
}

@Composable
fun LazyItemScope.OnlinePlaylistSongRow(
    song: WrappedSongItem,
    viewCounts: Map<String, Int>,
    activeMediaId: String?,
    isPlaying: Boolean,
    selection: Boolean,
    hideExplicit: Boolean,
    actions: OnlinePlaylistActions,
    modifier: Modifier = Modifier,
) {
    val database = LocalDatabase.current
    val songItem = song.item.second
    val swipeEnabled by rememberPreference(SwipeToSongKey, defaultValue = false)
    val librarySong by remember(songItem.id) {
        database.song(songItem.id)
    }.collectAsStateWithLifecycle(initialValue = null)
    val isFavorite = librarySong?.let { rememberEffectiveLiked(it.song) } == true

    val viewCountText =
        viewCounts[songItem.id]?.let { count ->
            formatCompactCount(count.toLong())
        }
    val subtitle =
        joinByBullet(
            songItem.artists.joinToString { it.name },
            viewCountText,
        )

    @Composable
    fun rowContent(rowModifier: Modifier) {
        MusicPlayTrackRow(
            title = songItem.title,
            subtitle = subtitle,
            thumbnailUrl = songItem.thumbnail,
            durationMs = (songItem.duration ?: 0) * 1000L,
            isExplicit = songItem.explicit,
            onClick = { actions.onSongClick(song) },
            onLongClick = { actions.onSongLongClick(song) },
            onMenuClick = { actions.onSongMenu(songItem) },
            enabled = !hideExplicit || !songItem.explicit,
            isActive = activeMediaId == songItem.id,
            isPlaying = isPlaying,
            isSelected = song.isSelected && selection,
            isLiked = isFavorite,
            onToggleLike = { actions.onSongToggleLike(songItem) },
            modifier = rowModifier,
        )
    }

    if (swipeEnabled) {
        SwipeToSongBox(
            mediaItem = songItem.toMediaItem(),
            modifier = modifier.fillMaxWidth().animateItem(),
        ) {
            rowContent(Modifier)
        }
    } else {
        rowContent(modifier.animateItem())
    }
}

fun LazyListScope.onlinePlaylistLoadingMoreItem() {
    item(key = ONLINE_PLAYLIST_KEY_LOADING_MORE, contentType = CONTENT_TYPE_ONLINE_PLAYLIST_LOADING_MORE) {
        ShimmerHost { repeat(2) { ListItemPlaceHolder() } }
    }
}

fun LazyListScope.onlinePlaylistErrorItem(
    error: String?,
    onRetry: () -> Unit,
) {
    val isPrivatePlaylist = error?.contains("PLAYLIST_PRIVATE") == true
    item(key = ONLINE_PLAYLIST_KEY_ERROR, contentType = CONTENT_TYPE_ONLINE_PLAYLIST_ERROR) {
        if (isPrivatePlaylist) {
            MusicPlayEmptyState(
                title = stringResource(R.string.playlist_private_title),
                subtitle = stringResource(R.string.playlist_private_desc),
                mood = MusicPlayMood.Oops,
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text =
                        if (error != null) {
                            stringResource(R.string.error_unknown)
                        } else {
                            stringResource(R.string.playlist_not_found)
                        },
                    style = MaterialTheme.typography.titleLarge,
                    color =
                        if (error != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text =
                        if (error != null) {
                            error
                        } else {
                            stringResource(R.string.playlist_not_found_desc)
                        },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (error != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    MusicPlayButton(
                        onClick = onRetry,
                        variant = MusicPlayButtonVariant.Primary,
                    ) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }
        }
    }
}

@Composable
fun OnlinePlaylistScrollbar(
    scrollState: LazyListState,
    headerItems: Int,
    modifier: Modifier = Modifier,
) {
    DraggableScrollbar(
        modifier = modifier,
        scrollState = scrollState,
        headerItems = headerItems,
    )
}
