/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.component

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.spotify.SpotifyMapper
import com.cinevagroup.musicplay.spotify.models.SpotifyPlaylist
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.settings.SettingsAnimations
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.MusicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard

@Composable
fun SpotifyLibraryPlaylistListItem(
    playlist: SpotifyPlaylist,
    navController: NavController,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    position: MusicPlaySegmentPosition = MusicPlaySegmentPosition.Single,
    onLongClick: (() -> Unit)? = null,
    onMoreClick: (() -> Unit)? = null,
) {
    val thumbnailUrl = remember(playlist) { SpotifyMapper.getPlaylistThumbnail(playlist) }
    val musicPlayColors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val cardShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = SettingsDimensions.LibrarySheetRadius.value)
    val coverShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = SettingsDimensions.LibrarySmallRadius.value)

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .containerTransformSource(
                    key = "playlist-${playlist.id}",
                    cornerRadius = SettingsDimensions.LibrarySheetRadius,
                    coverUrl = thumbnailUrl,
                )
                .musicPlayClickable(
                    pressedScale = SettingsAnimations.PressScale,
                    onLongClick = onLongClick,
                    onClick = { navController.navigate("spotify_playlist/${playlist.id}") },
                )
                .musicPlayGlassCard(
                    shape = cardShape,
                    backgroundColor = musicPlayColors.glassBackground,
                    borderColor = musicPlayColors.glassBorder,
                    position = position,
                )
                .then(if (tokens.pixelCornersEnabled) Modifier else Modifier.clip(cardShape))
                .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .size(56.dp)
                    .then(if (tokens.pixelCornersEnabled) Modifier else Modifier.clip(coverShape))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .musicPlayCoverBorder(
                        shape = coverShape,
                        tokens = tokens,
                        cornerRadiusDp = SettingsDimensions.LibrarySmallRadius.value,
                    ),
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val trackCount = playlist.tracks?.total ?: 0
                Text(
                    text = pluralStringResource(R.plurals.n_track, trackCount, trackCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Box(
                    modifier =
                        Modifier
                            .height(20.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Spotify",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        if (tokens.pixelCornersEnabled) {
            MusicPlayPixelPlayButton(
                iconPainter = painterResource(id = R.drawable.play),
                contentDescription = stringResource(R.string.play),
                size = 36.dp,
                iconSize = 18.dp,
                containerColor = MaterialTheme.colorScheme.primary,
                cornerRadiusFactor = 0.7f,
                maxCornerRadiusDp = 10f,
                onClick = onPlay,
            )
        } else {
            IconButton(
                onClick = onPlay,
                colors =
                    IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.play),
                    contentDescription = stringResource(R.string.play),
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        val moreAction = onMoreClick ?: onLongClick
        IconButton(
            onClick = { moreAction?.invoke() },
            enabled = moreAction != null,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.more_vert),
                contentDescription = stringResource(R.string.more_options),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun SpotifyLikedSongsListCard(
    likedSongsTotal: Int,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    position: MusicPlaySegmentPosition = MusicPlaySegmentPosition.Single,
) {
    val musicPlayColors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val cardShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = SettingsDimensions.LibrarySheetRadius.value)
    val coverShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = SettingsDimensions.LibrarySmallRadius.value)

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .musicPlayClickable(
                    pressedScale = SettingsAnimations.PressScale,
                    onClick = onClick,
                )
                .musicPlayGlassCard(
                    shape = cardShape,
                    backgroundColor = musicPlayColors.glassBackground,
                    borderColor = musicPlayColors.glassBorder,
                    position = position,
                )
                .then(if (tokens.pixelCornersEnabled) Modifier else Modifier.clip(cardShape))
                .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(56.dp)
                    .then(if (tokens.pixelCornersEnabled) Modifier else Modifier.clip(coverShape))
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .musicPlayCoverBorder(
                        shape = coverShape,
                        tokens = tokens,
                        cornerRadiusDp = SettingsDimensions.LibrarySmallRadius.value,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = musicPlayFavoritePainter(isLiked = true),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = MaterialTheme.colorScheme.error,
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.spotify_liked_songs),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = pluralStringResource(R.plurals.n_track, likedSongsTotal, likedSongsTotal),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Box(
                    modifier =
                        Modifier
                            .height(20.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Spotify",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        if (tokens.pixelCornersEnabled) {
            MusicPlayPixelPlayButton(
                iconPainter = painterResource(id = R.drawable.play),
                contentDescription = stringResource(R.string.play),
                size = 36.dp,
                iconSize = 18.dp,
                containerColor = MaterialTheme.colorScheme.primary,
                cornerRadiusFactor = 0.7f,
                maxCornerRadiusDp = 10f,
                onClick = onPlay,
            )
        } else {
            IconButton(
                onClick = onPlay,
                colors =
                    IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.play),
                    contentDescription = stringResource(R.string.play),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
