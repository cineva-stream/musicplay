/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.album

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.spotify.SpotifyMapper
import com.cinevagroup.musicplay.spotify.models.SpotifyAlbum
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
import com.cinevagroup.musicplay.ui.utils.resize

@Composable
internal fun SpotifyAlbumHeader(
    album: SpotifyAlbum,
    tracksCount: Int,
    systemBarsTopPadding: Dp,
    headerProgress: () -> Float,
    disableBlur: Boolean = false,
    isCollectionPlaying: Boolean = false,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumbnailUrl = remember(album) { SpotifyMapper.getAlbumThumbnail(album)?.resize(544, 544) }
    val artists = remember(album.artists) { album.artists.joinToString { it.name } }
    val shuffleLabel = stringResource(R.string.shuffle)

    MusicPlayHeroHeaderContainer(
        systemBarsTopPadding = systemBarsTopPadding,
        headerProgress = headerProgress,
        thumbnailUrl = thumbnailUrl,
        disableBlur = disableBlur,
        modifier = modifier,
    ) {
        Text(
            text = album.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp),
        )

        if (artists.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = artists,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val total = if (album.totalTracks > 0) album.totalTracks else tracksCount
            MetadataChip(icon = R.drawable.music_note, text = pluralStringResource(R.plurals.n_song, total, total))
            album.releaseDate?.takeIf(String::isNotBlank)?.let { date ->
                MetadataChip(icon = R.drawable.calendar_today, text = date)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val (playBg, playFg) = rememberArtworkPlayButtonColors(enabled = tracksCount > 0)
        val musicPlayColors = LocalMusicPlayColors.current
        val tokens = LocalMusicPlayDesignTokens.current
        val buttonShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = 24f)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
                MusicPlayPlayActionButton(
                    onClick = onPlayAll,
                    containerColor = playBg,
                    contentColor = playFg,
                    isPlaying = isCollectionPlaying,
                    enabled = tracksCount > 0,
                    modifier = Modifier.weight(1f),
                )

                Box(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .musicPlayClickable(
                                pressedScale = SettingsAnimations.PressScale,
                                enabled = tracksCount > 0,
                                onClick = onShuffle,
                            )
                            .musicPlayHardShadow(
                                shape = buttonShape,
                                enabled = tokens.hardShadowEnabled,
                                offsetX = 2.dp,
                                offsetY = 2.dp,
                            )
                            .musicPlayGlassCard(
                                shape = buttonShape,
                                backgroundColor = musicPlayColors.artworkGlassBackground,
                                borderColor = musicPlayColors.artworkGlassBorder,
                            )
                            .clip(buttonShape)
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
}
