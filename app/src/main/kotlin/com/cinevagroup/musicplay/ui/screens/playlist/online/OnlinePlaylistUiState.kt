/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.playlist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.cinevagroup.musicplay.db.entities.Playlist
import com.cinevagroup.musicplay.innertube.models.PlaylistItem
import com.cinevagroup.musicplay.innertube.models.SongItem

@Composable
fun rememberOnlinePlaylistUiState(
    playlist: PlaylistItem?,
    songs: List<SongItem>,
    viewCounts: Map<String, Int>,
    isLoading: Boolean,
    isRefreshing: Boolean,
    isLoadingMore: Boolean,
    error: String?,
    dbPlaylist: Playlist?,
    hasContinuation: Boolean,
): OnlinePlaylistUiState {
    val isBookmarked = dbPlaylist?.playlist?.bookmarkedAt != null
    return remember(
        playlist,
        songs,
        viewCounts,
        isLoading,
        isRefreshing,
        isLoadingMore,
        error,
        isBookmarked,
        hasContinuation,
    ) {
        OnlinePlaylistUiState(
            playlist = playlist,
            songs = songs,
            viewCounts = viewCounts,
            isLoading = isLoading,
            isRefreshing = isRefreshing,
            isLoadingMore = isLoadingMore,
            error = error,
            isBookmarked = isBookmarked,
            hasContinuation = hasContinuation,
        )
    }
}
