/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.album

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.cinevagroup.musicplay.ui.component.glass.GlassState
import com.cinevagroup.musicplay.ui.component.glass.glassRoot
import com.cinevagroup.musicplay.ui.component.glass.rememberGlassState
import com.cinevagroup.musicplay.ui.main.LocalDatabase
import com.cinevagroup.musicplay.ui.main.LocalDownloadUtil
import com.cinevagroup.musicplay.LocalPlayerAwareWindowInsets
import com.cinevagroup.musicplay.ui.main.LocalPlayerConnection
import com.cinevagroup.musicplay.constants.DisableBlurKey
import com.cinevagroup.musicplay.constants.HideExplicitKey
import com.cinevagroup.musicplay.extensions.togglePlayPause
import com.cinevagroup.musicplay.ui.component.ImmersiveArtworkTokens
import com.cinevagroup.musicplay.ui.component.LocalMenuState
import com.cinevagroup.musicplay.ui.component.ProvideArtworkSurface
import com.cinevagroup.musicplay.ui.component.artworkBackground
import com.cinevagroup.musicplay.ui.component.rememberArtworkBackground
import com.cinevagroup.musicplay.ui.component.rememberRevealSeenState
import com.cinevagroup.musicplay.ui.menu.SongMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeAlbumMenu
import com.cinevagroup.musicplay.ui.navigation.containerTransformCover
import com.cinevagroup.musicplay.ui.scaffold.HeaderGlassBackdrop
import com.cinevagroup.musicplay.ui.scaffold.rememberHeaderScrollProgress
import com.cinevagroup.musicplay.ui.screens.album.AlbumEffects
import com.cinevagroup.musicplay.ui.screens.album.AlbumSelectionTopBarActions
import com.cinevagroup.musicplay.ui.screens.album.AlbumTopBarNavigationIcon
import com.cinevagroup.musicplay.ui.screens.album.AlbumTopBarTitle
import com.cinevagroup.musicplay.ui.screens.album.albumHeaderSection
import com.cinevagroup.musicplay.ui.screens.album.albumOtherVersionsSection
import com.cinevagroup.musicplay.ui.screens.album.albumSongsSection
import com.cinevagroup.musicplay.ui.screens.album.albumStatePlaceholders
import com.cinevagroup.musicplay.ui.screens.album.rememberAlbumActions
import com.cinevagroup.musicplay.ui.screens.album.rememberAlbumDownloadUiState
import com.cinevagroup.musicplay.ui.screens.album.rememberAlbumSelectionState
import com.cinevagroup.musicplay.ui.screens.album.rememberAlbumUiState
import com.cinevagroup.musicplay.utils.rememberPreference
import com.cinevagroup.musicplay.ui.screens.album.AlbumViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: AlbumViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val menuState = LocalMenuState.current
    val database = LocalDatabase.current
    val downloadUtil = LocalDownloadUtil.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val scope = rememberCoroutineScope()

    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()
    val queueOriginRoute by playerConnection.queueOriginRoute.collectAsStateWithLifecycle()

    val albumWithSongs by viewModel.albumWithSongs.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val otherVersions by viewModel.otherVersions.collectAsStateWithLifecycle()
    val hideExplicit by rememberPreference(key = HideExplicitKey, defaultValue = false)
    val (disableBlur) = rememberPreference(DisableBlurKey, false)

    val systemBarsTopPadding = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()
    val lazyListState = rememberLazyListState()

    val screenUiState = rememberAlbumUiState(albumWithSongs, uiState, otherVersions)
    val selectionState = rememberAlbumSelectionState(screenUiState.albumWithSongs, hideExplicit)
    val downloadUiState = rememberAlbumDownloadUiState()
    val glassState = rememberGlassState()
    val revealSeenState = rememberRevealSeenState()

    AlbumEffects(
        albumWithSongs = screenUiState.albumWithSongs,
        downloadUtil = downloadUtil,
        downloadUiState = downloadUiState,
    )

    val actions =
        rememberAlbumActions(
            albumWithSongs = screenUiState.albumWithSongs,
            downloadUiState = downloadUiState,
            playerConnection = playerConnection,
            database = database,
            menuState = menuState,
            navController = navController,
            context = context,
        )

    val currentAlbumWithSongs = screenUiState.albumWithSongs
    val hasHeader = currentAlbumWithSongs != null && currentAlbumWithSongs.songs.isNotEmpty()
    val hasArtworkBackdrop = hasHeader && !currentAlbumWithSongs.album.thumbnailUrl.isNullOrBlank()

    val headerProgress = rememberHeaderScrollProgress(
        lazyListState = lazyListState,
        hasCollapsibleHeader = hasArtworkBackdrop,
        collapseDistance = ImmersiveArtworkTokens.BackdropHeight,
        standardThreshold = 48.dp,
    )

    val playerAwareInsets = LocalPlayerAwareWindowInsets.current
    val contentInsets = if (hasArtworkBackdrop) {
        playerAwareInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
    } else {
        playerAwareInsets
    }
    val contentPadding = contentInsets.asPaddingValues()

    val showTopBarTitle by remember { derivedStateOf { lazyListState.firstVisibleItemIndex > 0 } }
    val fallbackCover = remember(viewModel.albumId) { containerTransformCover("album-${viewModel.albumId}") }
    val artworkBackground = rememberArtworkBackground(currentAlbumWithSongs?.album?.thumbnailUrl ?: fallbackCover)

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .artworkBackground(artworkBackground),
    ) {
        ProvideArtworkSurface(artworkBackground) {
            LazyColumn(
                state = lazyListState,
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize().glassRoot(glassState),
            ) {
                if (currentAlbumWithSongs != null && currentAlbumWithSongs.songs.isNotEmpty()) {
                    val isCurrentAlbum =
                        mediaMetadata?.album?.id == currentAlbumWithSongs.album.id ||
                            queueOriginRoute == "album/${currentAlbumWithSongs.album.id}"
                    albumHeaderSection(
                        albumWithSongs = currentAlbumWithSongs,
                        songCount = selectionState.wrappedSongs.size,
                        downloadState = downloadUiState.downloadState,
                        systemBarsTopPadding = systemBarsTopPadding,
                        actions = actions,
                        headerProgress = headerProgress,
                        disableBlur = disableBlur,
                        onArtistClick = { artistId -> navController.navigate("artist/$artistId") },
                        isCollectionPlaying = isCurrentAlbum && isPlaying,
                        onPlayClick = {
                            if (isCurrentAlbum) {
                                playerConnection.player.togglePlayPause()
                            } else {
                                actions.onPlay()
                            }
                        },
                    )

                    albumSongsSection(
                        wrappedSongs = selectionState.wrappedSongs,
                        selection = selectionState.selection,
                        onSelectionChange = { selectionState.selection = it },
                        activeMediaId = mediaMetadata?.id,
                        isPlaying = isPlaying,
                        onSongClick = actions.onSongClick,
                        onTogglePlayPause = { playerConnection.player.togglePlayPause() },
                        onSongMenu = { song ->
                            menuState.show {
                                SongMenu(
                                    originalSong = song,
                                    navController = navController,
                                    onDismiss = menuState::dismiss,
                                )
                            }
                        },
                    )

                    albumOtherVersionsSection(
                        otherVersions = screenUiState.otherVersions,
                        activeAlbumId = mediaMetadata?.album?.id,
                        isPlaying = isPlaying,
                        coroutineScope = scope,
                        onAlbumClick = { albumId -> navController.navigate("album/$albumId") },
                        onAlbumLongClick = { albumItem ->
                            menuState.show {
                                YouTubeAlbumMenu(
                                    albumItem = albumItem,
                                    navController = navController,
                                    onDismiss = menuState::dismiss,
                                )
                            }
                        },
                        revealSeenState = revealSeenState,
                    )
                } else {
                    albumStatePlaceholders(
                        uiState = screenUiState.uiState,
                        topPadding = 16.dp,
                        onRetry = { viewModel.retry() },
                    )
                }
            }

            HeaderGlassBackdrop(
                progress = headerProgress,
                hasCollapsibleHeader = hasArtworkBackdrop,
                glassState = glassState,
                alwaysShowFallback = true,
                modifier = Modifier.align(Alignment.TopCenter),
            )

            TopAppBar(
                modifier = Modifier.align(Alignment.TopCenter),
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                scrollBehavior = null,
                title = {
                    AlbumTopBarTitle(
                        selection = selectionState.selection,
                        selectedCount = selectionState.selectedCount,
                        title = screenUiState.albumWithSongs?.album?.title.orEmpty(),
                        showTitle = showTopBarTitle,
                    )
                },
                navigationIcon = {
                    AlbumTopBarNavigationIcon(
                        selectionState = selectionState,
                        navController = navController,
                    )
                },
                actions = {
                    if (selectionState.selection) {
                        AlbumSelectionTopBarActions(
                            selectionState = selectionState,
                            menuState = menuState,
                        )
                    }
                },
            )
        }
    }
}
