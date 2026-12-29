/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.playlist.spotify

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.component.LocalArtworkAccentColor
import com.cinevagroup.musicplay.ui.component.MusicPlayPlayActionButton
import com.cinevagroup.musicplay.ui.component.rememberArtworkPlayButtonColors
import com.cinevagroup.musicplay.ui.settings.SettingsAnimations
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow

@Composable
internal fun SpotifyPlaylistControls(
    hasTracks: Boolean,
    isCollectionPlaying: Boolean = false,
    isRefreshing: Boolean = false,
    onReload: () -> Unit,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val syncLabel = stringResource(R.string.spotify_reload_playlist)
    val shuffleLabel = stringResource(R.string.shuffle)
    val rotationAngle =
        if (isRefreshing) {
            val infiniteTransition = rememberInfiniteTransition(label = "playlistRefresh")
            val angle by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "playlistRefreshAngle",
            )
            angle
        } else {
            0f
        }

    val musicPlayColors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val actionButtonShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = 24f)
    val artworkAccent = LocalArtworkAccentColor.current?.value
    val (playBg, playFg) = rememberArtworkPlayButtonColors()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(48.dp)
                    .musicPlayClickable(
                        pressedScale = SettingsAnimations.PressScale,
                        onClick = onReload,
                    )
                    .musicPlayHardShadow(
                        shape = actionButtonShape,
                        enabled = tokens.hardShadowEnabled,
                        offsetX = 2.dp,
                        offsetY = 2.dp,
                    )
                    .musicPlayGlassCard(
                        shape = actionButtonShape,
                        backgroundColor = musicPlayColors.artworkGlassBackground,
                        borderColor = musicPlayColors.artworkGlassBorder,
                    )
                    .clip(actionButtonShape)
                    .semantics(mergeDescendants = true) {
                        contentDescription = syncLabel
                        role = Role.Button
                    },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.sync),
                contentDescription = null,
                tint = if (isRefreshing) (artworkAccent ?: MaterialTheme.colorScheme.primary) else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier =
                    Modifier
                        .size(SettingsDimensions.RowIconInnerSize)
                        .graphicsLayer {
                            rotationZ = rotationAngle
                        },
            )
        }

        MusicPlayPlayActionButton(
            onClick = onPlay,
            containerColor = playBg,
            contentColor = playFg,
            isPlaying = isCollectionPlaying,
            enabled = hasTracks,
            modifier = Modifier.weight(1f),
        )

        Box(
            modifier =
                Modifier
                    .size(48.dp)
                    .musicPlayClickable(
                        pressedScale = SettingsAnimations.PressScale,
                        enabled = hasTracks,
                        onClick = onShuffle,
                    )
                    .musicPlayHardShadow(
                        shape = actionButtonShape,
                        enabled = tokens.hardShadowEnabled,
                        offsetX = 2.dp,
                        offsetY = 2.dp,
                    )
                    .musicPlayGlassCard(
                        shape = actionButtonShape,
                        backgroundColor = musicPlayColors.artworkGlassBackground,
                        borderColor = musicPlayColors.artworkGlassBorder,
                    )
                    .clip(actionButtonShape)
                    .semantics(mergeDescendants = true) {
                        contentDescription = shuffleLabel
                        role = Role.Button
                    },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.shuffle),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(SettingsDimensions.RowIconInnerSize),
            )
        }
    }
}
