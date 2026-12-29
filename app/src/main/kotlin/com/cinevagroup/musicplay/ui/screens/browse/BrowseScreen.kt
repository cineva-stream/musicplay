/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.browse

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import com.cinevagroup.musicplay.ui.component.MusicPlayButton
import com.cinevagroup.musicplay.ui.component.MusicPlayButtonVariant
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.cinevagroup.musicplay.LocalPlayerAwareWindowInsets
import com.cinevagroup.musicplay.ui.main.LocalPlayerConnection
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.constants.GridThumbnailHeight
import com.cinevagroup.musicplay.constants.HomeShelfThumbnailCornerRadius
import com.cinevagroup.musicplay.innertube.models.AlbumItem
import com.cinevagroup.musicplay.innertube.models.ArtistItem
import com.cinevagroup.musicplay.innertube.models.PlaylistItem
import com.cinevagroup.musicplay.ui.component.IconButton
import com.cinevagroup.musicplay.ui.component.LocalMenuState
import com.cinevagroup.musicplay.ui.component.MusicPlayEmptyState
import com.cinevagroup.musicplay.ui.component.MusicPlayMood
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.component.YouTubeGridItem
import com.cinevagroup.musicplay.ui.component.shimmer.GridItemPlaceHolder
import com.cinevagroup.musicplay.ui.component.shimmer.ShimmerHost
import com.cinevagroup.musicplay.ui.menu.YouTubeAlbumMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeArtistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubePlaylistMenu
import com.cinevagroup.musicplay.ui.theme.musicPlayCombinedClickable
import com.cinevagroup.musicplay.ui.utils.backToMain
import com.cinevagroup.musicplay.ui.screens.browse.BrowseViewModel
import com.cinevagroup.musicplay.ui.screens.browse.YouTubeBrowseUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    browseId: String?,
    viewModel: BrowseViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val playerConnection = LocalPlayerConnection.current
    val isPlaying = playerConnection?.isPlaying?.collectAsStateWithLifecycle()?.value ?: false
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection)) {
        when (val state = uiState) {
            YouTubeBrowseUiState.Loading -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = GridThumbnailHeight + 24.dp),
                    contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(8, key = { "loading-$it" }) {
                        ShimmerHost { GridItemPlaceHolder(fillMaxWidth = true) }
                    }
                }
            }
            is YouTubeBrowseUiState.Success -> {
                val contentItems = state.result.items.flatMap { it.items }.distinctBy { it.id }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = GridThumbnailHeight + 24.dp),
                    contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(contentItems, key = { it.id }) { item ->
                        YouTubeGridItem(
                            item = item,
                            isPlaying = isPlaying,
                            fillMaxWidth = true,
                            thumbnailCornerRadius = HomeShelfThumbnailCornerRadius,
                            coroutineScope = coroutineScope,
                            modifier = Modifier
                                .containerTransformSource(
                                    key =
                                        when (item) {
                                            is AlbumItem -> "album-${item.id}"
                                            is ArtistItem -> "artist-${item.id}"
                                            is PlaylistItem -> "playlist-${item.id}"
                                            else -> null
                                        },
                                    coverUrl = item.thumbnail,
                                )
                                .musicPlayCombinedClickable(
                                pressedScale = 0.96f,
                                onClick = {
                                    when (item) {
                                        is AlbumItem -> navController.navigate("album/${item.id}")
                                        is PlaylistItem -> navController.navigate("online_playlist/${item.id}")
                                        is ArtistItem -> navController.navigate("artist/${item.id}")
                                        else -> Unit
                                    }
                                },
                                onLongClick = {
                                    menuState.show {
                                        when (item) {
                                            is AlbumItem -> YouTubeAlbumMenu(
                                                albumItem = item,
                                                navController = navController,
                                                onDismiss = menuState::dismiss,
                                            )
                                            is PlaylistItem -> YouTubePlaylistMenu(
                                                playlist = item,
                                                coroutineScope = coroutineScope,
                                                onDismiss = menuState::dismiss,
                                            )
                                            is ArtistItem -> YouTubeArtistMenu(
                                                artist = item,
                                                onDismiss = menuState::dismiss,
                                            )
                                            else -> Unit
                                        }
                                    }
                                },
                            ),
                        )
                    }
                }
            }
            YouTubeBrowseUiState.Empty -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(LocalPlayerAwareWindowInsets.current.asPaddingValues()),
                contentAlignment = Alignment.Center,
            ) {
                MusicPlayEmptyState(
                    title = stringResource(R.string.no_results_found),
                    mood = MusicPlayMood.Oops,
                    action = {
                        MusicPlayButton(
                            onClick = viewModel::retry,
                            variant = MusicPlayButtonVariant.Primary,
                        ) {
                            Text(stringResource(R.string.retry))
                        }
                    },
                )
            }
            is YouTubeBrowseUiState.Error -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(LocalPlayerAwareWindowInsets.current.asPaddingValues()),
                contentAlignment = Alignment.Center,
            ) {
                MusicPlayEmptyState(
                    title = stringResource(state.messageResId),
                    mood = MusicPlayMood.Oops,
                    action = {
                        MusicPlayButton(
                            onClick = viewModel::retry,
                            variant = MusicPlayButtonVariant.Primary,
                        ) {
                            Text(stringResource(R.string.retry))
                        }
                    },
                )
            }
        }

        TopAppBar(
            title = { Text((uiState as? YouTubeBrowseUiState.Success)?.result?.title.orEmpty()) },
            navigationIcon = {
                com.cinevagroup.musicplay.ui.component.MusicPlayBackButton(
                    onClick = navController::navigateUp,
                    onLongClick = navController::backToMain,
                    modifier = Modifier.padding(start = 8.dp),
                )
            },
            scrollBehavior = scrollBehavior,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}
