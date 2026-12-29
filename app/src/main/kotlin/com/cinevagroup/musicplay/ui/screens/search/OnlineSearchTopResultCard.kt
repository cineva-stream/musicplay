/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import kotlinx.coroutines.CoroutineScope
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.extensions.togglePlayPause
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
import com.cinevagroup.musicplay.ui.component.ItemExplicitBadge
import com.cinevagroup.musicplay.ui.component.ItemThumbnail
import com.cinevagroup.musicplay.ui.component.LocalMenuState
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.MusicPlayPixelPlayButton
import com.cinevagroup.musicplay.ui.menu.YouTubeAlbumMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeArtistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubePlaylistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubeSongMenu
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.MusicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayArtistShape
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelClippedCover
import com.cinevagroup.musicplay.ui.utils.resize
import com.cinevagroup.musicplay.utils.joinByBullet
import com.cinevagroup.musicplay.utils.makeTimeString

@Composable
internal fun OnlineSearchTopResultCard(
    item: YTItem,
    navController: NavController,
    playerConnection: PlayerConnection,
    isPlaying: Boolean,
    mediaMetadata: MediaMetadata?,
    coroutineScope: CoroutineScope,
    modifier: Modifier = Modifier,
    menuState: MenuState = LocalMenuState.current,
) {
    val context = LocalContext.current
    val isArtist = item is ArtistItem
    val hasThumbnail = !item.thumbnail.isNullOrBlank()

    val blurredBackgroundRequest =
        remember(context, item.thumbnail) {
            val thumbnailUrl = item.thumbnail?.resize(256, 256)
            ImageRequest
                .Builder(context)
                .data(thumbnailUrl)
                .size(256, 256)
                .allowHardware(true)
                .build()
        }

    val longClick: () -> Unit = {
        menuState.show {
            when (item) {
                is SongItem -> {
                    YouTubeSongMenu(
                        song = item,
                        navController = navController,
                        onDismiss = menuState::dismiss,
                    )
                }

                is AlbumItem -> {
                    YouTubeAlbumMenu(
                        albumItem = item,
                        navController = navController,
                        onDismiss = menuState::dismiss,
                    )
                }

                is ArtistItem -> {
                    YouTubeArtistMenu(
                        artist = item,
                        onDismiss = menuState::dismiss,
                    )
                }

                is PlaylistItem -> {
                    YouTubePlaylistMenu(
                        playlist = item,
                        coroutineScope = coroutineScope,
                        onDismiss = menuState::dismiss,
                    )
                }
            }
        }
    }

    val onClick: () -> Unit = {
        when (item) {
            is SongItem -> {
                if (item.id == mediaMetadata?.id) {
                    playerConnection.player.togglePlayPause()
                } else {
                    playerConnection.playQueue(YouTubeQueue.radio(item.toMediaMetadata()))
                }
            }

            is AlbumItem -> {
                navController.navigate("album/${item.id}")
            }

            is ArtistItem -> {
                navController.navigate("artist/${item.id}")
            }

            is PlaylistItem -> {
                navController.navigate("online_playlist/${item.id}")
            }
        }
    }

    val onQuickPlay: () -> Unit = {
        when (item) {
            is SongItem -> {
                if (item.id == mediaMetadata?.id) {
                    playerConnection.player.togglePlayPause()
                } else {
                    playerConnection.playQueue(YouTubeQueue.radio(item.toMediaMetadata()))
                }
            }

            is AlbumItem -> {
                playerConnection.playQueue(YouTubeQueue(WatchEndpoint(playlistId = item.playlistId)))
            }

            is ArtistItem -> {
                item.playEndpoint?.let { playerConnection.playQueue(YouTubeQueue(it)) }
                    ?: item.shuffleEndpoint?.let { playerConnection.playQueue(YouTubeQueue(it)) }
                    ?: item.radioEndpoint?.let { playerConnection.playQueue(YouTubeQueue(it)) }
                    ?: onClick()
            }

            is PlaylistItem -> {
                item.playEndpoint?.let { playerConnection.playQueue(YouTubeQueue.playlist(it)) }
                    ?: item.shuffleEndpoint?.let { playerConnection.playQueue(YouTubeQueue.playlist(it)) }
                    ?: item.radioEndpoint?.let { playerConnection.playQueue(YouTubeQueue(it)) }
                    ?: onClick()
            }
        }
    }

    val subtitle =
        when (item) {
            is SongItem -> {
                joinByBullet(
                    item.artists.joinToString { it.name },
                    makeTimeString(item.duration?.times(1000L), context),
                    item.viewCountText,
                )
            }

            is AlbumItem -> {
                joinByBullet(item.artists?.joinToString { it.name }, item.year?.toString())
            }

            is ArtistItem -> null

            is PlaylistItem -> {
                joinByBullet(item.author?.name, item.songCountText)
            }
        }

    val isActive =
        when (item) {
            is SongItem -> mediaMetadata?.id == item.id
            is AlbumItem -> mediaMetadata?.album?.id == item.id
            else -> false
        }

    val typeLabel =
        stringResource(
            when (item) {
                is SongItem -> R.string.type_song
                is AlbumItem -> R.string.type_album
                is ArtistItem -> R.string.type_artist
                is PlaylistItem -> R.string.type_playlist
            },
        )

    val colors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val shadowPad = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp
    val cardRadiusDp = (tokens.cornerRadiusDp * (SettingsDimensions.SegmentedCornerLarge.value / 16f)).coerceAtMost(32f)
    val cardShape = rememberMusicPlayCardShape(
        tokens,
        radiusOverrideDp = cardRadiusDp,
    )
    val thumbShape = if (isArtist) rememberMusicPlayArtistShape(tokens) else rememberMusicPlayCardShape(tokens, radiusOverrideDp = 14f)
    val typeBadgeShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = 6f)

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    horizontal = SettingsDimensions.ScreenHorizontalPadding,
                    vertical = SettingsDimensions.SpaceXS,
                )
                .padding(end = shadowPad, bottom = shadowPad)
                .heightIn(min = 104.dp)
                .containerTransformSource(
                    key =
                        when (item) {
                            is AlbumItem -> "album-${item.id}"
                            is ArtistItem -> "artist-${item.id}"
                            is PlaylistItem -> "playlist-${item.id}"
                            else -> null
                        },
                    cornerRadius = SettingsDimensions.SegmentedCornerLarge,
                    coverUrl = item.thumbnail,
                )
                .musicPlayClickable(
                    pressedScale = 0.985f,
                    onClick = onClick,
                    onLongClick = longClick,
                )
                .musicPlayHardShadow(
                    shape = cardShape,
                    enabled = tokens.hardShadowEnabled,
                    offsetX = 2.dp,
                    offsetY = 2.dp,
                )
                .then(
                    if (tokens.pixelCornersEnabled) {
                        Modifier
                            .musicPlayPixelClippedCover(
                                cornerRadiusDp = cardRadiusDp,
                                tokens = tokens,
                            )
                            .background(colors.glassBackground.copy(alpha = 1f))
                    } else {
                        Modifier
                            .musicPlayGlassCard(
                                shape = cardShape,
                                backgroundColor = colors.glassBackground,
                                borderColor = colors.glassBorder,
                            )
                            .clip(cardShape)
                    },
                ),
    ) {
        if (hasThumbnail) {
            AsyncImage(
                model = blurredBackgroundRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .matchParentSize()
                        .blur(24.dp),
            )
        }
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = 0.48f)),
        )
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.35f),
                                Color.Black.copy(alpha = 0.72f),
                            ),
                        ),
                    ),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, top = 12.dp, end = 6.dp, bottom = 12.dp),
        ) {
            ItemThumbnail(
                thumbnailUrl = item.thumbnail,
                isActive = isActive,
                isPlaying = isPlaying,
                shape = thumbShape,
                useTrueClip = true,
                modifier = Modifier.size(66.dp),
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier =
                        Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = typeBadgeShape,
                            )
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = typeLabel.uppercase(),
                        style =
                            MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                            ),
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = item.title,
                    style =
                        MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank() || item.explicit) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (item.explicit) {
                            CompositionLocalProvider(
                                LocalContentColor provides Color.White.copy(alpha = 0.78f),
                            ) {
                                ItemExplicitBadge()
                            }
                        }
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                TopResultQuickPlayButton(
                    isPlaying = item is SongItem && isActive && isPlaying,
                    onClick = onQuickPlay,
                )
                IconButton(onClick = longClick) {
                    Icon(
                        painter = painterResource(R.drawable.more_vert),
                        contentDescription = null,
                        tint = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun TopResultQuickPlayButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val shape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = 24f)
    MusicPlayPixelPlayButton(
        iconPainter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
        contentDescription = stringResource(if (isPlaying) R.string.play_pause else R.string.play),
        size = TopResultQuickPlayButtonSize,
        iconSize = 26.dp,
        containerColor = MaterialTheme.colorScheme.primary,
        standardShape = shape,
        cornerRadiusDpOverride = 12f,
        hardShadowEnabled = tokens.hardShadowEnabled,
        onClick = onClick,
        modifier = modifier,
    )
}

private val TopResultQuickPlayButtonSize = 48.dp
