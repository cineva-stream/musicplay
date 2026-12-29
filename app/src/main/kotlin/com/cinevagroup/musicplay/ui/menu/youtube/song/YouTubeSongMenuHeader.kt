/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.menu.youtube.song

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.LocalMarqueeEnabled
import coil3.compose.AsyncImage
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.component.musicPlayFavoritePainter
import com.cinevagroup.musicplay.constants.LikeSource
import com.cinevagroup.musicplay.constants.ListThumbnailSize
import com.cinevagroup.musicplay.constants.ThumbnailCornerRadius
import com.cinevagroup.musicplay.db.MusicDatabase
import com.cinevagroup.musicplay.db.entities.Song
import com.cinevagroup.musicplay.db.entities.SongEntity
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.models.toMediaMetadata
import com.cinevagroup.musicplay.ui.component.MusicPlayIconButton
import com.cinevagroup.musicplay.ui.component.rememberEffectiveLiked
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.utils.SyncUtils
import com.cinevagroup.musicplay.utils.joinByBullet
import com.cinevagroup.musicplay.utils.makeTimeString

@Composable
internal fun YouTubeSongMenuHeader(
    song: SongItem,
    librarySong: Song?,
    database: MusicDatabase,
    syncUtils: SyncUtils,
) {
    val context = LocalContext.current
    val tokens = LocalMusicPlayDesignTokens.current
    val headerShape = rememberMusicPlayCardShape(
        tokens = tokens,
        radiusOverrideDp = (tokens.cornerRadiusDp * (28f / 16f)).coerceAtMost(32f),
    )
    val thumbShape = rememberMusicPlayCardShape(
        tokens = tokens,
        radiusOverrideDp = (tokens.cornerRadiusDp * (ThumbnailCornerRadius.value / 16f)).coerceAtMost(32f),
    )
    val isLiked = librarySong?.let { rememberEffectiveLiked(it.song) } == true
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .musicPlayGlassCard(shape = headerShape),
    ) {
        ListItem(
            headlineContent = {
                Text(
                    text = song.title,
                    modifier = if (LocalMarqueeEnabled.current) Modifier.basicMarquee() else Modifier,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            supportingContent = {
                Text(
                    text =
                        joinByBullet(
                            song.artists.joinToString { it.name },
                            song.duration?.let { makeTimeString(it * 1000L, context) },
                        ),
                )
            },
            leadingContent = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier
                            .size(ListThumbnailSize)
                            .clip(thumbShape)
                            .musicPlayCoverBorder(shape = thumbShape, tokens = tokens),
                ) {
                    AsyncImage(
                        model = song.thumbnail,
                        contentDescription = null,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(thumbShape),
                    )
                }
            },
            trailingContent = {
                MusicPlayIconButton(
                    onClick = {
                        database.transaction {
                            val updatedSong: SongEntity
                            if (librarySong == null) {
                                insert(song.toMediaMetadata()) { it.localToggleLike(LikeSource.YTM) }
                                updatedSong = song.toMediaMetadata().toSongEntity().let { it.localToggleLike(LikeSource.YTM) }
                            } else {
                                updatedSong = librarySong.song.localToggleLike(LikeSource.YTM)
                                update(updatedSong)
                            }
                            syncUtils.likeSong(updatedSong, LikeSource.YTM)
                        }
                    },
                ) {
                    Icon(
                        painter = musicPlayFavoritePainter(isLiked = isLiked),
                        tint = if (isLiked) MaterialTheme.colorScheme.error else LocalContentColor.current,
                        contentDescription = null,
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
    }
}
