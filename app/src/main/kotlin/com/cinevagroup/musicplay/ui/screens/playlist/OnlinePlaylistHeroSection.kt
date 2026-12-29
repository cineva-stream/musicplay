/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.cinevagroup.musicplay.ui.screens.playlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.component.musicPlayFavoritePainter
import com.cinevagroup.musicplay.innertube.models.PlaylistItem
import com.cinevagroup.musicplay.ui.component.LocalArtworkAccentColor
import com.cinevagroup.musicplay.ui.component.MusicPlayHeroHeaderContainer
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
import com.cinevagroup.musicplay.ui.utils.HeaderDownloadProgressIndicator
import com.cinevagroup.musicplay.ui.utils.HeaderDownloadState

@Composable
fun OnlinePlaylistHeroSection(
    playlist: PlaylistItem,
    isBookmarked: Boolean,
    downloadState: HeaderDownloadState,
    systemBarsTopPadding: Dp,
    actions: OnlinePlaylistActions,
    headerProgress: () -> Float,
    disableBlur: Boolean = false,
    isCollectionPlaying: Boolean = false,
    onPlayClick: () -> Unit = actions.onPlay,
    modifier: Modifier = Modifier,
) {
    MusicPlayHeroHeaderContainer(
        systemBarsTopPadding = systemBarsTopPadding,
        headerProgress = headerProgress,
        thumbnailUrl = playlist.thumbnail,
        disableBlur = disableBlur,
        modifier = modifier,
    ) {
        Text(
            text = playlist.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp),
        )

        playlist.author?.let { artist ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text =
                    buildAnnotatedString {
                        withStyle(
                            style =
                                MaterialTheme.typography.titleMedium
                                    .copy(
                                        fontWeight = FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.primary,
                                    ).toSpanStyle(),
                        ) {
                            if (artist.id != null) {
                                val link =
                                    LinkAnnotation.Clickable(artist.id!!) {
                                        actions.onArtistClick(artist.id!!)
                                    }
                                withLink(link) { append(artist.name) }
                            } else {
                                append(artist.name)
                            }
                        }
                    },
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }

        playlist.songCountText?.let { songCountText ->
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MetadataChip(
                    icon = R.drawable.music_note,
                    text = songCountText,
                    useRollingAccent = true,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
        }

        playlist.description?.let { desc ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
                val hasLike = playlist.id != "LM"
                val shuffleLabel = stringResource(R.string.shuffle)
                val radioLabel = stringResource(R.string.radio)
                val likeLabel = stringResource(R.string.liked)
                val downloadLabel = stringResource(R.string.download)
                val musicPlayColors = LocalMusicPlayColors.current
                val tokens = LocalMusicPlayDesignTokens.current
                val actionButtonShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = 24f)
                val artworkAccent = LocalArtworkAccentColor.current?.value
                val (playBg, playFg) = rememberArtworkPlayButtonColors()

                if (hasLike) {
                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .musicPlayClickable(
                                    pressedScale = SettingsAnimations.PressScale,
                                    onClick = actions.onLike,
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
                                    contentDescription = likeLabel
                                    role = Role.Button
                                },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = musicPlayFavoritePainter(isLiked = isBookmarked),
                            contentDescription = null,
                            tint =
                                if (isBookmarked) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            modifier = Modifier.size(SettingsDimensions.RowIconInnerSize),
                        )
                    }
                } else if (playlist.radioEndpoint != null) {
                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .musicPlayClickable(
                                    pressedScale = SettingsAnimations.PressScale,
                                    onClick = actions.onRadio,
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
                                    contentDescription = radioLabel
                                    role = Role.Button
                                },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.radio),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(SettingsDimensions.RowIconInnerSize),
                        )
                    }
                }

                playlist.playEndpoint?.let {
                    MusicPlayPlayActionButton(
                        onClick = onPlayClick,
                        containerColor = playBg,
                        contentColor = playFg,
                        isPlaying = isCollectionPlaying,
                        modifier = Modifier.weight(1f),
                    )
                }

                playlist.shuffleEndpoint?.let {
                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .musicPlayClickable(
                                    pressedScale = SettingsAnimations.PressScale,
                                    onClick = actions.onShuffle,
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

                Box(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .musicPlayClickable(
                                pressedScale = SettingsAnimations.PressScale,
                                onClick = actions.onDownload,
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
                                contentDescription = downloadLabel
                                role = Role.Button
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    val state = downloadState
                    when (state) {
                        HeaderDownloadState.Completed -> {
                            Icon(
                                painter = painterResource(R.drawable.offline),
                                contentDescription = null,
                                tint = artworkAccent ?: MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(SettingsDimensions.RowIconInnerSize),
                            )
                        }

                        is HeaderDownloadState.Partial -> {
                            HeaderDownloadProgressIndicator(progress = state.progress)
                        }

                        HeaderDownloadState.None -> {
                            Icon(
                                painter = painterResource(R.drawable.download),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(SettingsDimensions.RowIconInnerSize),
                            )
                        }
                    }
                }
        }
    }
}
