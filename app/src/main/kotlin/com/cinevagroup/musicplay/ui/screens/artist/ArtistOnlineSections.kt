/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.artist

import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import com.cinevagroup.musicplay.models.MediaMetadata
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import com.cinevagroup.musicplay.constants.CONTENT_TYPE_HEADER
import com.cinevagroup.musicplay.constants.CONTENT_TYPE_LIST
import com.cinevagroup.musicplay.constants.CONTENT_TYPE_SONG
import com.cinevagroup.musicplay.constants.SwipeToSongKey
import com.cinevagroup.musicplay.extensions.toMediaItem
import com.cinevagroup.musicplay.extensions.togglePlayPause
import com.cinevagroup.musicplay.innertube.models.AlbumItem
import com.cinevagroup.musicplay.innertube.models.ArtistItem
import com.cinevagroup.musicplay.innertube.models.BrowseEndpoint
import com.cinevagroup.musicplay.innertube.models.PlaylistItem
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.innertube.pages.ArtistPage
import com.cinevagroup.musicplay.innertube.pages.ArtistSectionLayout
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.NavigationTitle
import com.cinevagroup.musicplay.ui.component.RevealSeenState
import com.cinevagroup.musicplay.ui.component.SwipeToSongBox
import com.cinevagroup.musicplay.ui.component.YouTubeGridItem
import com.cinevagroup.musicplay.ui.component.MusicPlayTrackRow
import com.cinevagroup.musicplay.ui.component.revealOnAppear
import com.cinevagroup.musicplay.ui.haptics.MusicPlayHaptics
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.screens.home.HomeLayoutConfig
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.utils.rememberPreference
import timber.log.Timber

@OptIn(ExperimentalFoundationApi::class)
fun LazyListScope.artistOnlineSections(
    artistPage: ArtistPage?,
    artistId: String,
    navController: NavController,
    playerConnection: PlayerConnection,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    menuState: MenuState,
    haptics: MusicPlayHaptics,
    coroutineScope: CoroutineScope,
    revealSeenState: RevealSeenState,
) {
    artistPage?.sections?.fastForEach { section ->
        if (section.items.isNotEmpty()) {
            item(
                key = "youtube_section_header_${section.title}_${section.items.firstOrNull()?.id.orEmpty()}_${section.moreEndpoint?.browseId.orEmpty()}",
                contentType = CONTENT_TYPE_HEADER,
            ) {
                NavigationTitle(
                    title = section.title,
                    onClick =
                        section.moreEndpoint?.let { endpoint ->
                            {
                                val route = buildArtistItemsRoute(artistId, endpoint)
                                val safeRoute =
                                    "artist/${Uri.encode(artistId)}/items?browseId=${Uri.encode(endpoint.browseId)}" +
                                        if (endpoint.params.isNullOrBlank()) "" else "&params=<masked_len_${endpoint.params?.length}>"
                                Timber.tag("ArtistItemsTrace").d(
                                    "HeaderClick: sectionTitle=\"${section.title}\", browseId=${endpoint.browseId}, " +
                                        "paramsPresent=${!endpoint.params.isNullOrEmpty()}, paramsLength=${endpoint.params?.length ?: 0}, " +
                                        "safeRoute=$safeRoute"
                                )
                                navController.navigate(route)
                            }
                        },
                )
            }
        }

        if (section.layout == ArtistSectionLayout.LIST && section.items.all { it is SongItem }) {
            itemsIndexed(
                items = section.items.distinctBy { it.id },
                key = { index, song -> "youtube_song_${song.id}_$index" },
                contentType = { _, _ -> CONTENT_TYPE_SONG },
            ) { _, song ->
                val songItem = song as SongItem
                val swipeEnabled by rememberPreference(SwipeToSongKey, defaultValue = false)
                val openSongMenu = {
                    showYTItemMenu(
                        menuState = menuState,
                        item = songItem,
                        navController = navController,
                        coroutineScope = coroutineScope,
                    )
                }

                @Composable
                fun rowContent(rowModifier: Modifier) {
                    MusicPlayTrackRow(
                        title = songItem.title,
                        subtitle = songItem.artists.joinToString { it.name },
                        thumbnailUrl = songItem.thumbnail,
                        durationMs = (songItem.duration ?: 0) * 1000L,
                        isExplicit = songItem.explicit,
                        onClick = {
                            if (songItem.id == mediaMetadata?.id) {
                                playerConnection.player.togglePlayPause()
                            } else {
                                onYTItemClick(
                                    item = songItem,
                                    navController = navController,
                                    playerConnection = playerConnection,
                                )
                            }
                        },
                        onLongClick = {
                            haptics.longPress()
                            openSongMenu()
                        },
                        onMenuClick = openSongMenu,
                        isActive = songItem.isActive(mediaMetadata),
                        isPlaying = isPlaying,
                        modifier = rowModifier,
                    )
                }

                if (swipeEnabled) {
                    SwipeToSongBox(
                        mediaItem = songItem.toMediaItem(),
                        modifier = Modifier.animateItem(),
                    ) {
                        rowContent(Modifier)
                    }
                } else {
                    rowContent(Modifier.animateItem())
                }
            }
        } else {
            item(
                key = "youtube_section_grid_${section.title}_${section.items.firstOrNull()?.id.orEmpty()}_${section.moreEndpoint?.browseId.orEmpty()}",
                contentType = CONTENT_TYPE_LIST,
            ) {
                BoxWithConstraints {
                    val cardWidth = HomeLayoutConfig.cardWidth(maxWidth)
                    val artistSize = HomeLayoutConfig.artistSize(maxWidth)

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = HomeLayoutConfig.shelfHorizontalPadding),
                        horizontalArrangement = Arrangement.spacedBy(HomeLayoutConfig.shelfSpacing),
                    ) {
                        itemsIndexed(
                            items = section.items.distinctBy { it.id },
                            key = { _, it -> "youtube_${it.contentKey}" },
                            contentType = { _, it -> it.contentType },
                        ) { index, item ->
                            val itemHeight = if (item is ArtistItem) artistSize else cardWidth

                            YouTubeGridItem(
                                item = item,
                                isActive = item.isActive(mediaMetadata),
                                isPlaying = isPlaying,
                                fillMaxWidth = false,
                                thumbnailRatio = 1f,
                                thumbnailHeight = itemHeight,
                                useTrueClip = true,
                                coroutineScope = coroutineScope,
                                modifier =
                                    Modifier
                                        .revealOnAppear(
                                            key = "artist_${artistId}_${section.title}_${item.id}_$index",
                                            seenState = revealSeenState,
                                            delayMillis = minOf(index, 4) * 60,
                                        )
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
                                        .musicPlayClickable(
                                            pressedScale = 0.96f,
                                            onLongClick = {
                                                haptics.longPress()
                                                showYTItemMenu(
                                                    menuState = menuState,
                                                    item = item,
                                                    navController = navController,
                                                    coroutineScope = coroutineScope,
                                                )
                                            },
                                            onClick = {
                                                onYTItemClick(
                                                    item = item,
                                                    navController = navController,
                                                    playerConnection = playerConnection,
                                                )
                                            },
                                        ).animateItem(),
                            )
                        }
                    }
                }
            }
        }
    }
}

fun buildArtistItemsRoute(
    artistId: String,
    endpoint: BrowseEndpoint,
): String {
    val encodedArtistId = Uri.encode(artistId)
    val encodedBrowseId = Uri.encode(endpoint.browseId)
    val encodedParams =
        endpoint.params
            ?.takeIf { it.isNotBlank() }
            ?.let { Uri.encode(it) }

    return buildString {
        append("artist/")
        append(encodedArtistId)
        append("/items?browseId=")
        append(encodedBrowseId)
        if (encodedParams != null) {
            append("&params=")
            append(encodedParams)
        }
    }
}