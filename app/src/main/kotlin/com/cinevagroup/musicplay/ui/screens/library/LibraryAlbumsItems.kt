/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.library

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import com.cinevagroup.musicplay.ui.main.LocalDatabase
import com.cinevagroup.musicplay.ui.main.LocalPlayerConnection
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.db.entities.Album
import com.cinevagroup.musicplay.playback.queues.LocalAlbumRadio
import com.cinevagroup.musicplay.ui.component.LibraryEmptyState
import com.cinevagroup.musicplay.ui.component.LocalMenuState
import com.cinevagroup.musicplay.ui.component.MusicPlayPixelPlayButton
import com.cinevagroup.musicplay.ui.haptics.rememberMusicPlayHaptics
import com.cinevagroup.musicplay.ui.menu.AlbumMenu
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.settings.SettingsAnimations
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.MusicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayCombinedClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow

@Composable
fun AlbumGridItem(
    album: Album,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val cardRadius = (tokens.cornerRadiusDp * (SettingsDimensions.SegmentedCornerLarge.value / 16f)).coerceAtMost(32f)
    val cardShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = cardRadius)
    val playShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = 12f)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .containerTransformSource(
                    key = "album-${album.id}",
                    cornerRadius = cardRadius.dp,
                    coverUrl = album.album.thumbnailUrl,
                )
                .musicPlayCombinedClickable(
                    pressedScale = SettingsAnimations.PressScale,
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .musicPlayHardShadow(shape = cardShape, enabled = tokens.hardShadowEnabled)
                .musicPlayGlassCard(
                    shape = cardShape,
                    position = MusicPlaySegmentPosition.Single,
                )
                .clip(cardShape)
                .padding(SettingsDimensions.SpaceS),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(cardShape)
                    .musicPlayCoverBorder(cardShape, tokens),
        ) {
            AsyncImage(
                model = album.album.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            MusicPlayPixelPlayButton(
                iconPainter = painterResource(id = R.drawable.play),
                contentDescription = null,
                size = 28.dp,
                iconSize = if (tokens.pixelCornersEnabled) 14.dp else 12.dp,
                containerColor = MaterialTheme.colorScheme.primary,
                standardShape = playShape,
                cornerRadiusFactor = 0.6f,
                maxCornerRadiusDp = 8f,
                onClick = onPlayClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = album.album.title,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = album.artists.joinToString(", ") { it.name },
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AlbumGridItem(
    album: Album,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberMusicPlayHaptics()
    val menuState = LocalMenuState.current
    val coroutineScope = rememberCoroutineScope()
    val database = LocalDatabase.current
    val playerConnection = LocalPlayerConnection.current

    AlbumGridItem(
        album = album,
        onClick = { navController.navigate("album/${album.id}") },
        onLongClick = {
            haptics.longPress()
            menuState.show {
                AlbumMenu(
                    originalAlbum = album,
                    navController = navController,
                    onDismiss = menuState::dismiss,
                )
            }
        },
        onPlayClick = {
            coroutineScope.launch {
                database.albumWithSongs(album.id).firstOrNull()?.let { albumWithSongs ->
                    playerConnection?.playQueue(LocalAlbumRadio(albumWithSongs))
                }
            }
        },
        modifier = modifier,
    )
}

@Composable
fun AlbumListRow(
    album: Album,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val musicPlayColors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val cardRadius = (tokens.cornerRadiusDp * (SettingsDimensions.SegmentedCornerLarge.value / 16f)).coerceAtMost(32f)
    val cardShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = cardRadius)
    val coverRadius = (tokens.cornerRadiusDp * (SettingsDimensions.LibrarySmallRadius.value / 16f)).coerceAtMost(32f)
    val coverShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = coverRadius)

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .containerTransformSource(
                    key = "album-${album.id}",
                    cornerRadius = cardRadius.dp,
                    coverUrl = album.album.thumbnailUrl,
                )
                .musicPlayCombinedClickable(
                    pressedScale = SettingsAnimations.PressScale,
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .musicPlayHardShadow(shape = cardShape, enabled = tokens.hardShadowEnabled)
                .musicPlayGlassCard(
                    shape = cardShape,
                    backgroundColor = musicPlayColors.glassBackground,
                    borderColor = musicPlayColors.glassBorder,
                    position = MusicPlaySegmentPosition.Single,
                )
                .clip(cardShape)
                .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = album.album.thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .size(56.dp)
                    .clip(coverShape)
                    .musicPlayCoverBorder(coverShape, tokens),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = album.album.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = album.artists.joinToString(", ") { it.name },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (tokens.pixelCornersEnabled) {
            MusicPlayPixelPlayButton(
                iconPainter = painterResource(id = R.drawable.play),
                contentDescription = stringResource(R.string.play),
                size = SettingsDimensions.LibraryChipHeight,
                iconSize = 18.dp,
                containerColor = MaterialTheme.colorScheme.primary,
                onClick = onPlayClick,
            )
        } else {
            IconButton(
                onClick = onPlayClick,
                colors =
                    IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                modifier = Modifier.size(SettingsDimensions.LibraryChipHeight),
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

@Composable
fun AlbumListRow(
    album: Album,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberMusicPlayHaptics()
    val menuState = LocalMenuState.current
    val coroutineScope = rememberCoroutineScope()
    val database = LocalDatabase.current
    val playerConnection = LocalPlayerConnection.current

    AlbumListRow(
        album = album,
        onClick = { navController.navigate("album/${album.id}") },
        onLongClick = {
            haptics.longPress()
            menuState.show {
                AlbumMenu(
                    originalAlbum = album,
                    navController = navController,
                    onDismiss = menuState::dismiss,
                )
            }
        },
        onPlayClick = {
            coroutineScope.launch {
                database.albumWithSongs(album.id).firstOrNull()?.let { albumWithSongs ->
                    playerConnection?.playQueue(LocalAlbumRadio(albumWithSongs))
                }
            }
        },
        modifier = modifier,
    )
}

@Composable
fun AlbumsEmptySection(modifier: Modifier = Modifier) {
    LibraryEmptyState(
        iconRes = R.drawable.album,
        titleRes = R.string.no_results_found,
        subtitleRes = R.string.library_albums_subtitle,
        modifier = modifier.padding(vertical = 24.dp),
    )
}
