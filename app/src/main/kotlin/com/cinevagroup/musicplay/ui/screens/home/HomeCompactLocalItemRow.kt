/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import kotlinx.coroutines.CoroutineScope
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.constants.MusicPlayThumbnailCornerRadius
import com.cinevagroup.musicplay.db.entities.Album
import com.cinevagroup.musicplay.db.entities.Artist
import com.cinevagroup.musicplay.db.entities.LocalItem
import com.cinevagroup.musicplay.db.entities.Playlist
import com.cinevagroup.musicplay.db.entities.Song
import com.cinevagroup.musicplay.models.MediaMetadata
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.PlayingIndicator
import com.cinevagroup.musicplay.ui.haptics.rememberMusicPlayHaptics
import com.cinevagroup.musicplay.ui.menu.AlbumMenu
import com.cinevagroup.musicplay.ui.menu.ArtistMenu
import com.cinevagroup.musicplay.ui.menu.PlaylistMenu
import com.cinevagroup.musicplay.ui.menu.SongMenu
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.screens.settings.components.segmentedSettingsItemShape
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlaySurfaceColor
import com.cinevagroup.musicplay.ui.theme.MusicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayArtistShape
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayPixelActiveSurfaceColor
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelClippedCover

@Composable
internal fun HomeCompactLocalItemRow(
    item: LocalItem,
    index: Int,
    count: Int,
    position: MusicPlaySegmentPosition,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    menuState: MenuState,
    scope: CoroutineScope,
    modifier: Modifier = Modifier,
) {
    val colors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val shape = segmentedSettingsItemShape(index, count)
    val artistShape = rememberMusicPlayArtistShape(tokens)
    val cardThumbnailShape = rememberMusicPlayCardShape(
        tokens = tokens,
        radiusOverrideDp = (tokens.cornerRadiusDp * 0.75f).coerceAtMost(32f),
    )
    val haptics = rememberMusicPlayHaptics()
    val currentMetadata = mediaMetadata()
    val isActive =
        when (item) {
            is Album -> item.id == currentMetadata?.album?.id
            is Artist -> currentMetadata?.artists?.any { it.id == item.id } == true
            else -> false
        }
    val isPlayingNow = isPlaying()
    val thumbnailUrl =
        when (item) {
            is Album -> item.album.thumbnailUrl
            is Artist -> item.artist.thumbnailUrl
            is Playlist -> item.thumbnails.firstOrNull()
            is Song -> item.song.thumbnailUrl
        }
    val subtitle =
        when (item) {
            is Album -> item.artists.joinToString { it.name }
            is Artist -> pluralStringResource(R.plurals.n_track, item.songCount, item.songCount)
            is Playlist -> pluralStringResource(R.plurals.n_track, item.songCount, item.songCount)
            is Song -> item.artists.joinToString { it.name }
        }
    val thumbnailShape =
        if (item is Artist) {
            artistShape
        } else {
            cardThumbnailShape
        }
    val anchorModifier =
        when (item) {
            is Album ->
                Modifier.containerTransformSource(
                    key = "album-${item.id}",
                    cornerRadius = MusicPlayThumbnailCornerRadius,
                    coverUrl = item.album.thumbnailUrl,
                )
            is Artist ->
                Modifier.containerTransformSource(
                    key = "artist-${item.id}",
                    coverUrl = item.artist.thumbnailUrl,
                    isCircle = true,
                )
            else -> Modifier
        }
    val onClick: () -> Unit =
        when (item) {
            is Album -> { { navController.navigate("album/${item.id}") } }
            is Artist -> { { navController.navigate("artist/${item.id}") } }
            is Playlist -> {
                {
                    val browseId = item.playlist.browseId
                    navController.navigate(
                        if (browseId != null) "online_playlist/$browseId" else "local_playlist/${item.id}",
                    )
                }
            }
            is Song -> { {} }
        }
    val onLongClick: () -> Unit = {
        haptics.longPress()
        menuState.show {
            when (item) {
                is Album ->
                    AlbumMenu(
                        originalAlbum = item,
                        navController = navController,
                        onDismiss = menuState::dismiss,
                    )
                is Artist ->
                    ArtistMenu(
                        originalArtist = item,
                        coroutineScope = scope,
                        onDismiss = menuState::dismiss,
                    )
                is Playlist ->
                    PlaylistMenu(
                        playlist = item,
                        coroutineScope = scope,
                        onDismiss = menuState::dismiss,
                    )
                is Song ->
                    SongMenu(
                        originalSong = item,
                        navController = navController,
                        onDismiss = menuState::dismiss,
                    )
            }
        }
    }

    val activePixelBg = if (isActive && tokens.pixelCornersEnabled) rememberMusicPlayPixelActiveSurfaceColor() else null
    val resolvedRowSurfaceColor = if (tokens.pixelCornersEnabled) {
        activePixelBg ?: MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        LocalMusicPlaySurfaceColor.current
    }

    Box(
        modifier =
            modifier
                .musicPlayClickable(
                    pressedScale = 0.97f,
                    onLongClick = onLongClick,
                    onClick = onClick,
                )
                .musicPlayHardShadow(
                    shape = shape,
                    enabled = tokens.hardShadowEnabled,
                    offsetX = 2.dp,
                    offsetY = 2.dp,
                    segmentPosition = position,
                )
                .musicPlayGlassCard(
                    shape = shape,
                    backgroundColor =
                        when {
                            activePixelBg != null -> activePixelBg
                            isActive -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            else -> colors.glassBackground
                        },
                    borderColor =
                        if (isActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            colors.glassBorder
                        },
                    position = position,
                )
                .clip(shape)
                .padding(horizontal = tokens.cardPaddingDp.dp, vertical = 8.dp),
    ) {
        CompositionLocalProvider(LocalMusicPlaySurfaceColor provides resolvedRowSurfaceColor) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(tokens.cardSpacingDp.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier
                        .size(52.dp)
                        .then(anchorModifier)
                        .then(
                            if (tokens.pixelCornersEnabled) {
                                Modifier.musicPlayPixelClippedCover(
                                    cornerRadiusDp = if (item is Artist) {
                                        tokens.artistCornerRadiusDp
                                    } else {
                                        (tokens.cornerRadiusDp * 0.75f).coerceAtMost(32f)
                                    },
                                    tokens = tokens,
                                )
                            } else {
                                Modifier
                                    .clip(thumbnailShape)
                                    .musicPlayCoverBorder(thumbnailShape, tokens)
                            },
                        ),
            ) {
                if (thumbnailUrl != null) {
                    AsyncImage(
                        model = thumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(52.dp),
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.music_note),
                        contentDescription = null,
                        tint = colors.glassBorder.copy(alpha = 0.8f),
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (isActive) {
                PlayingIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    isActive = isPlayingNow,
                    modifier = Modifier.height(16.dp),
                )
            }
        }
        }
    }
}
