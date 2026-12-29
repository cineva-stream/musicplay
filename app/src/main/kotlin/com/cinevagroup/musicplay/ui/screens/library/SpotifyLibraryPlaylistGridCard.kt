/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.spotify.SpotifyMapper
import com.cinevagroup.musicplay.spotify.models.SpotifyPlaylist
import com.cinevagroup.musicplay.ui.component.MusicPlayPixelPlayButton
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.settings.SettingsAnimations
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalAccentFontFamily
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.MusicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.utils.resize

@Composable
fun SpotifyLibraryPlaylistGridCard(
    playlist: SpotifyPlaylist,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val musicPlayColors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val cardRadius = (tokens.cornerRadiusDp * (SettingsDimensions.SegmentedCornerLarge.value / 16f)).coerceAtMost(32f)
    val cardShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = cardRadius)
    val coverRadius = (tokens.cornerRadiusDp * (SettingsDimensions.LibrarySmallRadius.value / 16f)).coerceAtMost(32f)
    val coverShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = coverRadius)
    val playButtonShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = 16f)
    val thumbnailUrl = remember(playlist) { SpotifyMapper.getPlaylistThumbnail(playlist) }
    val coverSizePx = remember(density) { with(density) { 160.dp.roundToPx().coerceIn(160, 360) } }
    val imageRequest = remember(context, thumbnailUrl, coverSizePx) {
        ImageRequest.Builder(context)
            .data(thumbnailUrl?.resize(coverSizePx, coverSizePx))
            .size(coverSizePx, coverSizePx)
            .allowHardware(true)
            .build()
    }

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .containerTransformSource(
                    key = "playlist-${playlist.id}",
                    cornerRadius = cardRadius.dp,
                    coverUrl = thumbnailUrl,
                )
                .musicPlayClickable(
                    pressedScale = SettingsAnimations.PressScale,
                    onLongClick = onLongClick,
                    onClick = onClick,
                )
                .musicPlayHardShadow(shape = cardShape, enabled = tokens.hardShadowEnabled)
                .musicPlayGlassCard(
                    shape = cardShape,
                    backgroundColor = musicPlayColors.glassBackground,
                    borderColor = musicPlayColors.glassBorder,
                    position = MusicPlaySegmentPosition.Single,
                )
                .clip(cardShape)
                .padding(tokens.cardPaddingDp.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(coverShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .musicPlayCoverBorder(coverShape, tokens),
        ) {
            AsyncImage(
                model = imageRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            MusicPlayPixelPlayButton(
                iconPainter = painterResource(id = R.drawable.play),
                contentDescription = stringResource(R.string.play),
                size = 32.dp,
                iconSize = 16.dp,
                containerColor = MaterialTheme.colorScheme.primary,
                standardShape = playButtonShape,
                onClick = onPlay,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = playlist.name,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        val trackCount = playlist.tracks?.total ?: 0
        Text(
            text = pluralStringResource(R.plurals.n_track, trackCount, trackCount),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = LocalAccentFontFamily.current,
        )
    }
}
