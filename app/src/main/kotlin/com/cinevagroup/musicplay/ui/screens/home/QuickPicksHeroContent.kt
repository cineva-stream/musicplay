/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.home

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import com.cinevagroup.musicplay.LocalAnimationsDisabled
import com.cinevagroup.musicplay.db.entities.Album
import com.cinevagroup.musicplay.db.entities.Artist
import com.cinevagroup.musicplay.db.entities.LocalItem
import com.cinevagroup.musicplay.db.entities.Playlist
import com.cinevagroup.musicplay.db.entities.Song
import com.cinevagroup.musicplay.extensions.toMediaItem
import com.cinevagroup.musicplay.extensions.togglePlayPause
import com.cinevagroup.musicplay.innertube.models.AlbumItem
import com.cinevagroup.musicplay.innertube.models.ArtistItem
import com.cinevagroup.musicplay.innertube.models.PlaylistItem
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.innertube.models.WatchEndpoint
import com.cinevagroup.musicplay.innertube.models.YTItem
import com.cinevagroup.musicplay.models.MediaMetadata
import com.cinevagroup.musicplay.models.SimilarRecommendation
import com.cinevagroup.musicplay.models.toMediaMetadata
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.playback.queues.ListQueue
import com.cinevagroup.musicplay.playback.queues.YouTubeQueue
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.carousel.HeroCarousel
import com.cinevagroup.musicplay.ui.component.carousel.HeroItem
import com.cinevagroup.musicplay.ui.component.carousel.HeroRollEffects
import com.cinevagroup.musicplay.ui.component.carousel.HeroRollPhase
import com.cinevagroup.musicplay.ui.component.carousel.buildHeroCarouselItems
import com.cinevagroup.musicplay.ui.component.carousel.rememberHeroRollController
import com.cinevagroup.musicplay.ui.haptics.rememberMusicPlayHaptics
import com.cinevagroup.musicplay.ui.menu.AlbumMenu
import com.cinevagroup.musicplay.ui.menu.ArtistMenu
import com.cinevagroup.musicplay.ui.menu.PlaylistMenu
import com.cinevagroup.musicplay.ui.menu.SongMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeAlbumMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeArtistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubePlaylistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeSongMenu
import com.cinevagroup.musicplay.ui.screens.recap.RecapHomeEntrySummary
import com.cinevagroup.musicplay.ui.utils.LocalAppContentObscured
import com.cinevagroup.musicplay.ui.utils.LocalPlayerIsExpanded

@Composable
internal fun QuickPicksHeroContent(
    distinctQuickPicks: List<Song>,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    modifier: Modifier = Modifier,
    heroCarouselRichCards: Boolean = true,
    keepListening: List<LocalItem> = emptyList(),
    forgottenFavorites: List<Song> = emptyList(),
    similarRecommendations: List<SimilarRecommendation> = emptyList(),
    accountPlaylists: List<PlaylistItem> = emptyList(),
    activeRecapSummary: RecapHomeEntrySummary? = null,
    onOpenRecap: (Int) -> Unit = {},
    scope: CoroutineScope = rememberCoroutineScope(),
) {
    val haptics = rememberMusicPlayHaptics()
    val animationsDisabled = LocalAnimationsDisabled.current
    val isPlayerExpanded = LocalPlayerIsExpanded.current
    val isAppObscured by LocalAppContentObscured.current

    val lifecycleOwner = LocalLifecycleOwner.current
    var isLifecycleResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isLifecycleResumed = event.targetState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }
    var isSectionInViewport by remember { mutableStateOf(true) }

    val isCarouselActive = isLifecycleResumed && !isPlayerExpanded && !isAppObscured && isSectionInViewport

    val heroItems = remember(distinctQuickPicks) {
        distinctQuickPicks.map { song ->
            HeroItem(
                id = song.id,
                title = song.song.title,
                artist = song.artists.joinToString(", ") { it.name },
                thumbnailUrl = song.song.thumbnailUrl,
            )
        }
    }
    val displayItems = remember(
        heroCarouselRichCards,
        distinctQuickPicks,
        heroItems.size,
        keepListening,
        forgottenFavorites,
        similarRecommendations,
        accountPlaylists,
        activeRecapSummary,
    ) {
        buildHeroCarouselItems(
            richCardsEnabled = heroCarouselRichCards,
            quickPicks = distinctQuickPicks,
            rollCandidatesCount = heroItems.size,
            keepListening = keepListening,
            forgottenFavorites = forgottenFavorites,
            similarRecommendations = similarRecommendations,
            accountPlaylists = accountPlaylists,
            activeRecapSummary = activeRecapSummary,
        )
    }
    val songMap = remember(distinctQuickPicks) {
        distinctQuickPicks.associateBy { it.id }
    }

    val rollController = rememberHeroRollController()

    HeroRollEffects(
        controller = rollController,
        items = heroItems,
        isCarouselActive = isCarouselActive,
        animationsDisabled = animationsDisabled,
    )

    fun playSong(song: Song, toggleIfCurrent: Boolean = true) {
        if (song.id == mediaMetadata()?.id) {
            if (toggleIfCurrent) {
                playerConnection.player.togglePlayPause()
            } else if (!playerConnection.player.playWhenReady) {
                playerConnection.player.play()
            }
        } else {
            playerConnection.playQueue(
                if (song.song.isLocal) {
                    ListQueue(items = listOf(song.toMediaItem()))
                } else {
                    YouTubeQueue.radio(song.toMediaMetadata())
                }
            )
        }
    }

    fun playTrack(id: String, toggleIfCurrent: Boolean = true) {
        val song = songMap[id] ?: return
        playSong(song, toggleIfCurrent)
    }

    val currentPlayTrack by rememberUpdatedState(::playTrack)

    LaunchedEffect(rollController) {
        var lastHandledToken = rollController.state.completionToken
        snapshotFlow { rollController.state.completionToken }
            .collect { token ->
                if (token > lastHandledToken) {
                    lastHandledToken = token
                    val winner = rollController.state.result
                    if (rollController.state.phase == HeroRollPhase.Landed && winner != null) {
                        currentPlayTrack(winner.id, false)
                    }
                }
            }
    }

    fun showSongMenu(song: Song) {
        haptics.longPress()
        menuState.show {
            SongMenu(
                originalSong = song,
                navController = navController,
                onDismiss = menuState::dismiss,
            )
        }
    }

    fun showTrackMenu(id: String) {
        val song = songMap[id] ?: return
        showSongMenu(song)
    }

    fun onLocalItemClick(item: LocalItem) {
        when (item) {
            is Song -> playSong(item)
            is Album -> navController.navigate("album/${item.id}")
            is Artist -> navController.navigate("artist/${item.id}")
            is Playlist -> navController.navigate("local_playlist/${item.id}")
        }
    }

    fun onLocalItemLongClick(item: LocalItem) {
        when (item) {
            is Song -> showSongMenu(item)
            is Album -> {
                haptics.longPress()
                menuState.show {
                    AlbumMenu(
                        originalAlbum = item,
                        navController = navController,
                        onDismiss = menuState::dismiss,
                    )
                }
            }
            is Artist -> {
                haptics.longPress()
                menuState.show {
                    ArtistMenu(
                        originalArtist = item,
                        coroutineScope = scope,
                        onDismiss = menuState::dismiss,
                    )
                }
            }
            is Playlist -> {
                haptics.longPress()
                menuState.show {
                    PlaylistMenu(
                        playlist = item,
                        coroutineScope = scope,
                        onDismiss = menuState::dismiss,
                    )
                }
            }
        }
    }

    fun onYtItemClick(item: YTItem) {
        when (item) {
            is SongItem -> {
                if (item.id == mediaMetadata()?.id) {
                    playerConnection.player.togglePlayPause()
                } else {
                    playerConnection.playQueue(
                        YouTubeQueue(
                            item.endpoint ?: WatchEndpoint(videoId = item.id),
                            item.toMediaMetadata(),
                        ),
                    )
                }
            }
            is AlbumItem -> navController.navigate("album/${item.id}")
            is ArtistItem -> navController.navigate("artist/${item.id}")
            is PlaylistItem -> navController.navigate("online_playlist/${item.id}")
        }
    }

    fun onYtItemLongClick(item: YTItem) {
        haptics.longPress()
        menuState.show {
            when (item) {
                is SongItem -> YouTubeSongMenu(
                    song = item,
                    navController = navController,
                    onDismiss = menuState::dismiss,
                )
                is AlbumItem -> YouTubeAlbumMenu(
                    albumItem = item,
                    navController = navController,
                    onDismiss = menuState::dismiss,
                )
                is ArtistItem -> YouTubeArtistMenu(
                    artist = item,
                    onDismiss = menuState::dismiss,
                )
                is PlaylistItem -> YouTubePlaylistMenu(
                    playlist = item,
                    coroutineScope = scope,
                    onDismiss = menuState::dismiss,
                )
            }
        }
    }

    fun onPlaylistClick(playlist: PlaylistItem) {
        val playEndpoint = playlist.playEndpoint
        if (playEndpoint != null) {
            playerConnection.playQueue(YouTubeQueue.playlist(playEndpoint))
        } else {
            navController.navigate("online_playlist/${playlist.id}")
        }
    }

    fun onPlaylistLongClick(playlist: PlaylistItem) {
        haptics.longPress()
        menuState.show {
            YouTubePlaylistMenu(
                playlist = playlist,
                coroutineScope = scope,
                onDismiss = menuState::dismiss,
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coordinates ->
                val bounds = coordinates.boundsInWindow()
                val visible = bounds.bottom > 0 && bounds.top < screenHeightPx
                if (isSectionInViewport != visible) {
                    isSectionInViewport = visible
                }
            }
    ) {
        val heroHeight = HomeLayoutConfig.heroCarouselHeight(maxWidth)

        HeroCarousel(
            displayItems = displayItems,
            rollState = rollController.state,
            mediaMetadata = mediaMetadata,
            isPlaying = isPlaying,
            isCarouselActive = isCarouselActive,
            onTrackClick = ::playTrack,
            onTrackLongClick = ::showTrackMenu,
            onLocalItemClick = ::onLocalItemClick,
            onLocalItemLongClick = ::onLocalItemLongClick,
            onYtItemClick = ::onYtItemClick,
            onYtItemLongClick = ::onYtItemLongClick,
            onPlaylistClick = ::onPlaylistClick,
            onPlaylistLongClick = ::onPlaylistLongClick,
            onOpenRecap = onOpenRecap,
            onRoll = { rollController.roll(isCarouselActive, animationsDisabled) },
            modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight),
        )
    }
}
