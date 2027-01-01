/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.drop
import com.cinevagroup.musicplay.ui.main.LocalPlayerConnection
import com.cinevagroup.musicplay.LocalPlayerAwareWindowInsets
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.extensions.togglePlayPause
import com.cinevagroup.musicplay.innertube.models.*
import com.cinevagroup.musicplay.models.toMediaMetadata
import com.cinevagroup.musicplay.playback.queues.YouTubeQueue
import com.cinevagroup.musicplay.ui.component.LocalMenuState
import com.cinevagroup.musicplay.ui.component.YouTubeListItem
import com.cinevagroup.musicplay.ui.component.MusicPlayEmptyState
import com.cinevagroup.musicplay.ui.component.MusicPlayMood
import com.cinevagroup.musicplay.ui.haptics.rememberMusicPlayHaptics
import com.cinevagroup.musicplay.ui.menu.*
import com.cinevagroup.musicplay.ui.screens.search.OnlineSearchSuggestionViewModel
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.musicPlaySegmentPosition

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnlineSearchScreen(
    query: String,
    onQueryChange: (TextFieldValue) -> Unit,
    navController: NavController,
    onSearch: (String) -> Unit,
    onDismiss: () -> Unit,
    pureBlack: Boolean,
    viewModel: OnlineSearchSuggestionViewModel = hiltViewModel(),
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val menuState = LocalMenuState.current
    val playerConnection = LocalPlayerConnection.current ?: return

    val haptics = rememberMusicPlayHaptics()
    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()

    val coroutineScope = rememberCoroutineScope()
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    val lazyListState = rememberLazyListState()

    LaunchedEffect(Unit) {
        snapshotFlow { lazyListState.firstVisibleItemScrollOffset }
            .drop(1)
            .collect {
                keyboardController?.hide()
            }
    }

    LaunchedEffect(query) {
        viewModel.updateQuery(query)
    }

    val distinctResultItems = remember(viewState.items) { viewState.items.distinctBy { it.id } }

    val onSearchResultClick: (YTItem) -> Unit =
        remember(mediaMetadata, playerConnection, navController, onDismiss) {
            { item ->
                when (item) {
                    is SongItem -> {
                        if (item.id == mediaMetadata?.id) {
                            playerConnection.player.togglePlayPause()
                        } else {
                            playerConnection.playQueue(
                                YouTubeQueue.radio(item.toMediaMetadata()),
                            )
                            onDismiss()
                        }
                    }

                    is AlbumItem -> {
                        navController.navigate("album/${item.id}")
                        onDismiss()
                    }

                    is ArtistItem -> {
                        navController.navigate("artist/${item.id}")
                        onDismiss()
                    }

                    is PlaylistItem -> {
                        navController.navigate("online_playlist/${item.id}")
                        onDismiss()
                    }
                }
            }
        }

    val onSearchResultMenuClick: (YTItem) -> Unit =
        remember(menuState, navController, coroutineScope, onDismiss) {
            { item ->
                menuState.show {
                    when (item) {
                        is SongItem -> {
                            YouTubeSongMenu(
                                song = item,
                                navController = navController,
                                onDismiss = {
                                    menuState.dismiss()
                                    onDismiss()
                                },
                            )
                        }

                        is AlbumItem -> {
                            YouTubeAlbumMenu(
                                albumItem = item,
                                navController = navController,
                                onDismiss = {
                                    menuState.dismiss()
                                    onDismiss()
                                },
                            )
                        }

                        is ArtistItem -> {
                            YouTubeArtistMenu(
                                artist = item,
                                onDismiss = {
                                    menuState.dismiss()
                                    onDismiss()
                                },
                            )
                        }

                        is PlaylistItem -> {
                            YouTubePlaylistMenu(
                                playlist = item,
                                coroutineScope = coroutineScope,
                                onDismiss = {
                                    menuState.dismiss()
                                    onDismiss()
                                },
                            )
                        }
                    }
                }
            }
        }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            state = lazyListState,
            contentPadding =
                PaddingValues(
                    top = 12.dp,
                    bottom =
                        LocalPlayerAwareWindowInsets.current
                            .only(WindowInsetsSides.Bottom)
                            .union(WindowInsets.ime.only(WindowInsetsSides.Bottom))
                            .asPaddingValues()
                            .calculateBottomPadding(),
                ),
            verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SegmentGap),
            modifier =
                Modifier
                    .widthIn(max = SearchContentMaxWidth)
                    .fillMaxSize(),
        ) {
            onlineSearchSuggestions(
                history = viewState.history,
                suggestions = viewState.suggestions,
                pureBlack = pureBlack,
                onSearch = onSearch,
                onDismiss = onDismiss,
                onDeleteHistory = viewModel::deleteHistory,
                onQueryChange = onQueryChange,
            )

            if (query.isBlank() && viewState.history.isEmpty() && viewState.items.isEmpty()) {
                item(
                    key = "online_search_empty",
                    contentType = "empty_state",
                ) {
                    MusicPlayEmptyState(
                        title = stringResource(R.string.search_yt_music),
                        mood = MusicPlayMood.Search,
                        lottieRawRes = R.raw.lottie_yt_music_search,
                        modifier = Modifier.fillParentMaxSize(),
                    )
                }
            }

            if (query.isNotBlank()) {
                if (viewState.items.isNotEmpty()) {
                    item(
                        key = "top_results_header",
                        contentType = "section_header",
                    ) {
                        SearchSectionHeader(
                            title = stringResource(R.string.top_results),
                            pureBlack = pureBlack,
                            modifier = Modifier.animateItem(),
                        )
                    }
                }

                itemsIndexed(
                    items = distinctResultItems,
                    key = { _, item -> "item_${item.id}" },
                    contentType = { _, item -> item::class },
                ) { index, item ->
                    val isActive =
                        when (item) {
                            is SongItem -> mediaMetadata?.id == item.id
                            is AlbumItem -> mediaMetadata?.album?.id == item.id
                            else -> false
                        }
                    OnlineSearchResultRow(
                        item = item,
                        isActive = isActive,
                        isPlaying = isPlaying,
                        position = musicPlaySegmentPosition(index, distinctResultItems.size),
                        onClick = { onSearchResultClick(item) },
                        onMenuClick = { onSearchResultMenuClick(item) },
                    )
                }
            }
        }
    }
}

private val SearchContentMaxWidth = 720.dp
