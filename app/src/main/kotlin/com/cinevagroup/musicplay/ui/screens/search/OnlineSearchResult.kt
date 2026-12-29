/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.cinevagroup.musicplay.LocalPlayerAwareWindowInsets
import com.cinevagroup.musicplay.ui.main.LocalPlayerConnection
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.constants.OnlineSearchEngine
import com.cinevagroup.musicplay.constants.SpotifyConnectedKey
import com.cinevagroup.musicplay.innertube.SearchFilter.Companion.FILTER_ALBUM
import com.cinevagroup.musicplay.innertube.SearchFilter.Companion.FILTER_ARTIST
import com.cinevagroup.musicplay.innertube.SearchFilter.Companion.FILTER_COMMUNITY_PLAYLIST
import com.cinevagroup.musicplay.innertube.SearchFilter.Companion.FILTER_SONG
import com.cinevagroup.musicplay.innertube.models.YTItem
import com.cinevagroup.musicplay.innertube.pages.SearchSummary
import com.cinevagroup.musicplay.spotify.Spotify
import com.cinevagroup.musicplay.spotify.SpotifyPlaceholders
import com.cinevagroup.musicplay.spotify.spotifyAwareQueue
import com.cinevagroup.musicplay.spotify.toPlaceholderId
import com.cinevagroup.musicplay.spotify.toPlaceholderMetadata
import com.cinevagroup.musicplay.spotify.models.SpotifyAlbum
import com.cinevagroup.musicplay.spotify.models.SpotifyArtist
import com.cinevagroup.musicplay.spotify.models.SpotifyPlaylist
import com.cinevagroup.musicplay.spotify.models.SpotifyTrack
import com.cinevagroup.musicplay.ui.component.EmptyPlaceholder
import com.cinevagroup.musicplay.ui.component.LocalMenuState
import com.cinevagroup.musicplay.ui.component.shimmer.ListItemPlaceHolder
import com.cinevagroup.musicplay.ui.component.shimmer.ShimmerHost
import com.cinevagroup.musicplay.ui.menu.SpotifyAlbumMenu
import com.cinevagroup.musicplay.ui.menu.SpotifyArtistMenu
import com.cinevagroup.musicplay.ui.menu.SpotifyPlaylistMenu
import com.cinevagroup.musicplay.ui.menu.SpotifyTrackMenu
import com.cinevagroup.musicplay.ui.screens.search.OnlineSearchViewModel
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.MusicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.theme.musicPlaySegmentPosition
import com.cinevagroup.musicplay.utils.rememberPreference

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnlineSearchResult(
    navController: NavController,
    viewModel: OnlineSearchViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()

    val coroutineScope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()

    val searchFilter by viewModel.filter.collectAsStateWithLifecycle()
    val searchSort by viewModel.sort.collectAsStateWithLifecycle()
    val searchEngine by viewModel.searchEngine.collectAsStateWithLifecycle()
    val spotifyConnected by rememberPreference(SpotifyConnectedKey, false)
    val isSpotifyAuthenticated = spotifyConnected && Spotify.isAuthenticated()
    val spotifyResult by viewModel.spotifyResult.collectAsStateWithLifecycle()
    val isSpotifyLoading by viewModel.isSpotifyLoading.collectAsStateWithLifecycle()
    val spotifyError by viewModel.spotifyError.collectAsStateWithLifecycle()
    val searchSummary = viewModel.summaryPage
    val summaryError = viewModel.summaryError

    LaunchedEffect(viewModel) {
        viewModel.openArtistEvents.collect { artistId ->
            navController.navigate("artist/$artistId")
        }
    }
    val itemsPage by remember(searchFilter) {
        derivedStateOf {
            searchFilter?.value?.let {
                viewModel.viewStateMap[it]
            }
        }
    }
    val allModeSections =
        searchSummary
            ?.summaries
            .orEmpty()
            .mapNotNull { summary ->
                if (summary.isTopResults) {
                    summary.takeIf { it.items.isNotEmpty() }
                } else {
                    val sorted = viewModel.sortedItems(summary.items, searchSort)
                    sorted.takeIf { it.isNotEmpty() }?.let { summary.copy(items = it) }
                }
            }
    val isAllModeLoaded = searchSummary != null
    val activeFilterError = searchFilter?.let { viewModel.filterErrorMap[it.value] }

    LaunchedEffect(lazyListState) {
        snapshotFlow {
            lazyListState.layoutInfo.visibleItemsInfo.any { it.key == "loading" }
        }.collect { shouldLoadMore ->
            if (!shouldLoadMore) return@collect
            viewModel.loadMore()
        }
    }

    val ytItemContent: @Composable LazyItemScope.(YTItem, MusicPlaySegmentPosition) -> Unit = { item, position ->
        OnlineSearchItemRow(
            item = item,
            navController = navController,
            playerConnection = playerConnection,
            isPlaying = isPlaying,
            mediaMetadata = mediaMetadata,
            coroutineScope = coroutineScope,
            position = position,
            menuState = menuState,
        )
    }

    val spotifyTracks = spotifyResult?.tracks?.items.orEmpty()
    val spotifyAlbums = spotifyResult?.albums?.items.orEmpty()
    val spotifyArtists = spotifyResult?.artists?.items.orEmpty()
    val spotifyPlaylists = spotifyResult?.playlists?.items.orEmpty()
    val hasAnySpotifyResults =
        spotifyTracks.isNotEmpty() ||
            spotifyAlbums.isNotEmpty() ||
            spotifyArtists.isNotEmpty() ||
            spotifyPlaylists.isNotEmpty()

    val onSpotifyTrackClick: (SpotifyTrack, List<SpotifyTrack>) -> Unit = click@{ track, queueTracks ->
        val startId = track.toPlaceholderId() ?: return@click
        val items = queueTracks.mapNotNull { it.toPlaceholderMetadata() }
        SpotifyPlaceholders.register(items)
        val queueStart = items.indexOfFirst { it.id == startId }.takeIf { it >= 0 } ?: return@click

        val requestToken = playerConnection.beginPlayQueueRequest()
        playerConnection.playQueueIfCurrent(
            spotifyAwareQueue(
                title = viewModel.query,
                items = items,
                startIndex = queueStart,
            ),
            generation = requestToken,
        )
    }
    val onSpotifyTrackMenu: (SpotifyTrack, List<SpotifyTrack>) -> Unit = { track, queueTracks ->
        menuState.show {
            SpotifyTrackMenu(
                track = track,
                navController = navController,
                onPlay = { onSpotifyTrackClick(track, queueTracks) },
                onDismiss = menuState::dismiss,
            )
        }
    }
    val onSpotifyAlbumMenu: (SpotifyAlbum) -> Unit = { album ->
        menuState.show {
            SpotifyAlbumMenu(
                album = album,
                navController = navController,
                onOpen = { navController.navigate("spotify_album/${album.id}") },
                onDismiss = menuState::dismiss,
            )
        }
    }
    val onSpotifyArtistMenu: (SpotifyArtist) -> Unit = { artist ->
        menuState.show {
            SpotifyArtistMenu(
                artist = artist,
                navController = navController,
                onOpen = { viewModel.resolveSpotifyArtist(artist.name) },
                onDismiss = menuState::dismiss,
            )
        }
    }
    val onSpotifyPlaylistMenu: (SpotifyPlaylist) -> Unit = { playlist ->
        menuState.show {
            SpotifyPlaylistMenu(
                playlist = playlist,
                navController = navController,
                onOpen = { navController.navigate("spotify_playlist/${playlist.id}") },
                onDismiss = menuState::dismiss,
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        SearchFilterHeader(
            searchFilter = searchFilter,
            onFilterChange = {
                if (viewModel.filter.value != it) {
                    viewModel.filter.value = it
                }
                coroutineScope.launch {
                    lazyListState.animateScrollToItem(0)
                }
            },
            searchEngine = searchEngine,
            isSpotifyAuthenticated = isSpotifyAuthenticated,
            onSearchEngineChange = { engine ->
                if (viewModel.searchEngine.value != engine) {
                    viewModel.setSearchEngine(engine)
                    coroutineScope.launch {
                        lazyListState.animateScrollToItem(0)
                    }
                }
            },
        )

        LazyColumn(
            state = lazyListState,
            contentPadding =
                LocalPlayerAwareWindowInsets.current
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                    .add(WindowInsets(top = 8.dp))
                    .asPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SegmentGap),
            modifier = Modifier.weight(1f),
        ) {
            if (searchEngine == OnlineSearchEngine.SPOTIFY) {
                if (searchFilter == null) {
                    if (spotifyTracks.isNotEmpty()) {
                        val tracks = spotifyTracks.distinctBy { it.id }
                        item(key = "spotify_header_tracks", contentType = "section_header") {
                            OnlineSearchSectionHeader(
                                summary = SearchSummary(title = stringResource(R.string.filter_songs), items = emptyList()),
                            )
                        }
                        itemsIndexed(
                            items = tracks,
                            key = { _, track -> "spotify_all_track_${track.id}" },
                            contentType = { _, _ -> "spotify_search_track" },
                        ) { index, track ->
                            SpotifySearchTrackRow(
                                track = track,
                                isActive = mediaMetadata?.id == track.id,
                                isPlaying = isPlaying,
                                position = musicPlaySegmentPosition(index, tracks.size),
                                onClick = { onSpotifyTrackClick(track, spotifyTracks) },
                                onMenuClick = { onSpotifyTrackMenu(track, spotifyTracks) },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                    if (spotifyAlbums.isNotEmpty()) {
                        val albums = spotifyAlbums.distinctBy { it.id }
                        item(key = "spotify_header_albums", contentType = "section_header") {
                            OnlineSearchSectionHeader(
                                summary = SearchSummary(title = stringResource(R.string.filter_albums), items = emptyList()),
                            )
                        }
                        itemsIndexed(
                            items = albums,
                            key = { _, album -> "spotify_all_album_${album.id}" },
                            contentType = { _, _ -> "spotify_search_album" },
                        ) { index, album ->
                            SpotifySearchAlbumRow(
                                album = album,
                                position = musicPlaySegmentPosition(index, albums.size),
                                onClick = { navController.navigate("spotify_album/${album.id}") },
                                onMenuClick = { onSpotifyAlbumMenu(album) },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                    if (spotifyArtists.isNotEmpty()) {
                        val artists = spotifyArtists.distinctBy { it.id }
                        item(key = "spotify_header_artists", contentType = "section_header") {
                            OnlineSearchSectionHeader(
                                summary = SearchSummary(title = stringResource(R.string.filter_artists), items = emptyList()),
                            )
                        }
                        itemsIndexed(
                            items = artists,
                            key = { _, artist -> "spotify_all_artist_${artist.id}" },
                            contentType = { _, _ -> "spotify_search_artist" },
                        ) { index, artist ->
                            SpotifySearchArtistRow(
                                artist = artist,
                                position = musicPlaySegmentPosition(index, artists.size),
                                onClick = { viewModel.resolveSpotifyArtist(artist.name) },
                                onMenuClick = { onSpotifyArtistMenu(artist) },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                    if (spotifyPlaylists.isNotEmpty()) {
                        val playlists = spotifyPlaylists.distinctBy { it.id }
                        item(key = "spotify_header_playlists", contentType = "section_header") {
                            OnlineSearchSectionHeader(
                                summary = SearchSummary(title = stringResource(R.string.filter_playlists), items = emptyList()),
                            )
                        }
                        itemsIndexed(
                            items = playlists,
                            key = { _, playlist -> "spotify_all_playlist_${playlist.id}" },
                            contentType = { _, _ -> "spotify_search_playlist" },
                        ) { index, playlist ->
                            SpotifySearchPlaylistRow(
                                playlist = playlist,
                                position = musicPlaySegmentPosition(index, playlists.size),
                                onClick = { navController.navigate("spotify_playlist/${playlist.id}") },
                                onMenuClick = { onSpotifyPlaylistMenu(playlist) },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }

                    spotifyError?.takeIf { !hasAnySpotifyResults }?.let { error ->
                        item(key = "error_spotify_all", contentType = "error") {
                            OnlineSearchErrorBlock(error = error, onRetry = viewModel::retry)
                        }
                    }
                    if (!hasAnySpotifyResults && !isSpotifyLoading && spotifyError == null) {
                        item(key = "empty_spotify_all", contentType = "empty") {
                            OnlineSearchEmptyBlock()
                        }
                    }
                } else {
                    when (searchFilter) {
                        FILTER_SONG -> {
                            val tracks = spotifyTracks.distinctBy { it.id }
                            itemsIndexed(
                                items = tracks,
                                key = { _, track -> "spotify_filtered_track_${track.id}" },
                                contentType = { _, _ -> "spotify_search_track" },
                            ) { index, track ->
                                SpotifySearchTrackRow(
                                    track = track,
                                    isActive = mediaMetadata?.id == track.id,
                                    isPlaying = isPlaying,
                                    position = musicPlaySegmentPosition(index, tracks.size),
                                    onClick = { onSpotifyTrackClick(track, spotifyTracks) },
                                    onMenuClick = { onSpotifyTrackMenu(track, spotifyTracks) },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }

                        FILTER_ALBUM -> {
                            val albums = spotifyAlbums.distinctBy { it.id }
                            itemsIndexed(
                                items = albums,
                                key = { _, album -> "spotify_filtered_album_${album.id}" },
                                contentType = { _, _ -> "spotify_search_album" },
                            ) { index, album ->
                                SpotifySearchAlbumRow(
                                    album = album,
                                    position = musicPlaySegmentPosition(index, albums.size),
                                    onClick = { navController.navigate("spotify_album/${album.id}") },
                                    onMenuClick = { onSpotifyAlbumMenu(album) },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }

                        FILTER_ARTIST -> {
                            val artists = spotifyArtists.distinctBy { it.id }
                            itemsIndexed(
                                items = artists,
                                key = { _, artist -> "spotify_filtered_artist_${artist.id}" },
                                contentType = { _, _ -> "spotify_search_artist" },
                            ) { index, artist ->
                                SpotifySearchArtistRow(
                                    artist = artist,
                                    position = musicPlaySegmentPosition(index, artists.size),
                                    onClick = { viewModel.resolveSpotifyArtist(artist.name) },
                                    onMenuClick = { onSpotifyArtistMenu(artist) },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }

                        FILTER_COMMUNITY_PLAYLIST -> {
                            val playlists = spotifyPlaylists.distinctBy { it.id }
                            itemsIndexed(
                                items = playlists,
                                key = { _, playlist -> "spotify_filtered_playlist_${playlist.id}" },
                                contentType = { _, _ -> "spotify_search_playlist" },
                            ) { index, playlist ->
                                SpotifySearchPlaylistRow(
                                    playlist = playlist,
                                    position = musicPlaySegmentPosition(index, playlists.size),
                                    onClick = { navController.navigate("spotify_playlist/${playlist.id}") },
                                    onMenuClick = { onSpotifyPlaylistMenu(playlist) },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }

                        else -> Unit
                    }

                    val hasFilteredSpotifyItems =
                        when (searchFilter) {
                            FILTER_SONG -> spotifyTracks.isNotEmpty()
                            FILTER_ALBUM -> spotifyAlbums.isNotEmpty()
                            FILTER_ARTIST -> spotifyArtists.isNotEmpty()
                            FILTER_COMMUNITY_PLAYLIST -> spotifyPlaylists.isNotEmpty()
                            else -> false
                        }
                    spotifyError?.takeIf { !hasAnySpotifyResults }?.let { error ->
                        item(key = "error_spotify_filtered", contentType = "error") {
                            OnlineSearchErrorBlock(error = error, onRetry = viewModel::retry)
                        }
                    }
                    if (!hasFilteredSpotifyItems && !isSpotifyLoading && spotifyError == null) {
                        item(key = "empty_spotify_filtered", contentType = "empty") {
                            OnlineSearchEmptyBlock()
                        }
                    }
                }

                if (isSpotifyLoading && !hasAnySpotifyResults && spotifyError == null) {
                    item(key = "initial_loading_spotify", contentType = "loading") {
                        ShimmerHost {
                            repeat(8) {
                                ListItemPlaceHolder()
                            }
                        }
                    }
                }
            } else {
                if (searchFilter == null) {
                    allModeSections.forEachIndexed { index, summary ->
                        val sectionItems = viewModel.sortedItems(summary.items, searchSort)
                        val isTopResults = summary.isTopResults
                        val rowCount =
                            if (isTopResults) {
                                (sectionItems.size - 1).coerceAtLeast(0)
                            } else {
                                sectionItems.size
                            }

                        item(
                            key = "section_header_${summary.title}_$index",
                            contentType = "section_header",
                        ) {
                            OnlineSearchSectionHeader(summary = summary)
                        }

                        itemsIndexed(
                            items = sectionItems,
                            key = { itemIndex, item -> "${summary.title}/${item.id}/$itemIndex" },
                            contentType = { itemIndex, _ ->
                                if (isTopResults && itemIndex == 0) "top_result_card" else "search_result"
                            },
                        ) { itemIndex, item ->
                            if (isTopResults && itemIndex == 0) {
                                OnlineSearchTopResultCard(
                                    item = item,
                                    navController = navController,
                                    playerConnection = playerConnection,
                                    isPlaying = isPlaying,
                                    mediaMetadata = mediaMetadata,
                                    coroutineScope = coroutineScope,
                                    menuState = menuState,
                                    modifier = Modifier.animateItem(),
                                )
                            } else {
                                val rowIndex = if (isTopResults) itemIndex - 1 else itemIndex
                                ytItemContent(item, musicPlaySegmentPosition(rowIndex, rowCount))
                            }
                        }
                    }

                    if (allModeSections.isEmpty() && summaryError != null) {
                        item(key = "error_all", contentType = "error") {
                            OnlineSearchErrorBlock(error = summaryError, onRetry = viewModel::retry)
                        }
                    } else if (allModeSections.isEmpty() && isAllModeLoaded) {
                        item(key = "empty_all", contentType = "empty") {
                            OnlineSearchEmptyBlock()
                        }
                    }
                } else {
                    val filteredItems = viewModel.sortedItems(itemsPage?.items.orEmpty().distinctBy { it.id }, searchSort)
                    itemsIndexed(
                        items = filteredItems,
                        key = { _, item -> "filtered_${item.id}" },
                        contentType = { _, _ -> "search_result" },
                    ) { index, item ->
                        ytItemContent(item, musicPlaySegmentPosition(index, filteredItems.size))
                    }

                    if (itemsPage?.continuation != null) {
                        item(key = "loading", contentType = "loading") {
                            OnlineSearchLoadingBlock()
                        }
                    }

                    if (itemsPage?.items?.isEmpty() == true) {
                        item(key = "empty_filtered", contentType = "empty") {
                            OnlineSearchEmptyBlock()
                        }
                    }
                    if (itemsPage == null && activeFilterError != null) {
                        item(key = "error_filtered", contentType = "error") {
                            OnlineSearchErrorBlock(error = activeFilterError, onRetry = viewModel::retry)
                        }
                    }
                }

                if ((searchFilter == null && allModeSections.isEmpty() && !isAllModeLoaded && summaryError == null) ||
                    (searchFilter != null && itemsPage == null && activeFilterError == null)
                ) {
                    item(key = "initial_loading", contentType = "loading") {
                        ShimmerHost {
                            repeat(8) {
                                ListItemPlaceHolder()
                            }
                        }
                    }
                }
            }
        }
    }
}
