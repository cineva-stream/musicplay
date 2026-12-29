/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.db.entities.Song
import com.cinevagroup.musicplay.ui.component.MusicPlayPixelPlayButton
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalAccentFontFamily
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.MusicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow

fun LazyListScope.shortcutsSection(
    likedSongsCount: Int,
    downloadedSongsCount: Int,
    cachedSongsCount: Int,
    localSongsCount: Int,
    onOpenLiked: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenCache: () -> Unit,
    onOpenLocal: () -> Unit,
) {
    item(key = "shortcuts_grid") {
        val tokens = LocalMusicPlayDesignTokens.current
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.sectionSpacingDp.dp),
            verticalArrangement = Arrangement.spacedBy(tokens.cardSpacingDp.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(tokens.cardSpacingDp.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ShortcutCard(
                    title = stringResource(R.string.liked_songs),
                    count = likedSongsCount,
                    iconRes = R.drawable.favorite,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    iconColor = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                    transformKey = "playlist-liked",
                    onClick = onOpenLiked,
                )

                ShortcutCard(
                    title = stringResource(R.string.offline_shortcut),
                    count = downloadedSongsCount,
                    iconRes = R.drawable.offline,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    iconColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                    transformKey = "playlist-downloaded",
                    onClick = onOpenDownloads,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(tokens.cardSpacingDp.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ShortcutCard(
                    title = stringResource(R.string.cached),
                    count = cachedSongsCount,
                    iconRes = R.drawable.cached,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    iconColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                    transformKey = "playlist-cached",
                    onClick = onOpenCache,
                )

                ShortcutCard(
                    title = stringResource(R.string.local_files),
                    count = localSongsCount,
                    iconRes = R.drawable.snippet_folder,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    iconColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenLocal,
                )
            }
        }
    }
}

fun LazyListScope.recentlyPlayedSection(
    recentSongs: List<Song>,
    onPlayRecent: (Song) -> Unit,
) {
    if (recentSongs.isNotEmpty()) {
        item(key = "recently_played") {
            val tokens = LocalMusicPlayDesignTokens.current
            val cardRadius = (tokens.cornerRadiusDp * (SettingsDimensions.SegmentedCornerLarge.value / 16f)).coerceAtMost(32f)
            val cardShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = cardRadius)
            val coverRadius = (tokens.cornerRadiusDp * (SettingsDimensions.GlassCornerRadius.value / 16f)).coerceAtMost(32f)
            val coverShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = coverRadius)
            val badgeShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = 14f)
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.recently_played),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    fontFamily = LocalAccentFontFamily.current,
                    modifier = Modifier.padding(horizontal = tokens.sectionSpacingDp.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = tokens.sectionSpacingDp.dp),
                    horizontalArrangement = Arrangement.spacedBy(tokens.cardSpacingDp.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(recentSongs) { song ->
                        Column(
                            modifier =
                                Modifier
                                    .width(124.dp)
                                    .musicPlayClickable {
                                        onPlayRecent(song)
                                    }
                                    .musicPlayHardShadow(shape = cardShape, enabled = tokens.hardShadowEnabled)
                                    .musicPlayGlassCard(
                                        shape = cardShape,
                                        position = MusicPlaySegmentPosition.Single,
                                    )
                                    .clip(cardShape)
                                    .padding(6.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(coverShape)
                                        .musicPlayCoverBorder(coverShape, tokens),
                            ) {
                                AsyncImage(
                                    model = song.song.thumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                MusicPlayPixelPlayButton(
                                    iconPainter = painterResource(id = R.drawable.play),
                                    contentDescription = null,
                                    size = 28.dp,
                                    iconSize = 14.dp,
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    standardShape = badgeShape,
                                    cornerRadiusFactor = 0.6f,
                                    maxCornerRadiusDp = 8f,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(8.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = song.song.title,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = song.artists.joinToString(", ") { it.name },
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
