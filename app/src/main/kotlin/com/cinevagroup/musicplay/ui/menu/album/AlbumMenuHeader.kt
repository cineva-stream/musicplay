/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.menu.album

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.offline.Download.STATE_COMPLETED
import androidx.media3.exoplayer.offline.Download.STATE_DOWNLOADING
import androidx.media3.exoplayer.offline.Download.STATE_QUEUED
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.component.musicPlayFavoritePainter
import com.cinevagroup.musicplay.db.entities.Album
import com.cinevagroup.musicplay.db.entities.Song
import com.cinevagroup.musicplay.extensions.toMediaItem
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.ui.component.AlbumListItem
import com.cinevagroup.musicplay.ui.component.MusicPlayIconButton
import com.cinevagroup.musicplay.ui.menu.MenuSecondaryTileGrid
import com.cinevagroup.musicplay.ui.menu.MenuSecondaryTileItem
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard

@Composable
internal fun AlbumMenuHeader(
    album: Album,
    onToggleBookmark: () -> Unit,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val headerShape = rememberMusicPlayCardShape(
        tokens = tokens,
        radiusOverrideDp = (tokens.cornerRadiusDp * (28f / 16f)).coerceAtMost(32f),
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .musicPlayGlassCard(shape = headerShape),
    ) {
        AlbumListItem(
            album = album,
            showLikedIcon = false,
            badges = {},
            trailingContent = {
                MusicPlayIconButton(onClick = onToggleBookmark) {
                    Icon(
                        painter = musicPlayFavoritePainter(isLiked = album.album.bookmarkedAt != null),
                        tint = if (album.album.bookmarkedAt != null) MaterialTheme.colorScheme.error else LocalContentColor.current,
                        contentDescription = null,
                    )
                }
            },
        )
    }
}

@Composable
internal fun AlbumMenuBentoTileGrid(
    album: Album,
    songs: List<Song>,
    isLocalAlbum: Boolean,
    downloadState: Int,
    playerConnection: PlayerConnection,
    context: Context,
    onAddToPlaylist: () -> Unit,
    onRemoveDownload: () -> Unit,
    onDownload: () -> Unit,
    onDismiss: () -> Unit,
) {
    val addToQueueText = stringResource(R.string.add_to_queue)
    val addToPlaylistText = stringResource(R.string.add_to_playlist)
    val shareText = stringResource(R.string.share)
    val downloadText = when (downloadState) {
        STATE_COMPLETED -> stringResource(R.string.remove_download)
        STATE_QUEUED, STATE_DOWNLOADING -> stringResource(R.string.downloading)
        else -> stringResource(R.string.action_download)
    }

    val tileItems =
        remember(
            album,
            songs,
            isLocalAlbum,
            downloadState,
            addToQueueText,
            addToPlaylistText,
            downloadText,
            shareText,
            playerConnection,
            context,
            onAddToPlaylist,
            onRemoveDownload,
            onDownload,
            onDismiss,
        ) {
            listOf(
                MenuSecondaryTileItem(
                    iconResId = R.drawable.queue_music,
                    text = addToQueueText,
                    onClick = {
                        onDismiss()
                        playerConnection.addToQueue(songs.map(Song::toMediaItem))
                    },
                ),
                MenuSecondaryTileItem(
                    iconResId = R.drawable.playlist_add,
                    text = addToPlaylistText,
                    onClick = onAddToPlaylist,
                ),
                MenuSecondaryTileItem(
                    iconResId = if (downloadState == STATE_COMPLETED) R.drawable.offline else R.drawable.download,
                    text = downloadText,
                    enabled = !isLocalAlbum,
                    isLoading = !isLocalAlbum && (downloadState == STATE_QUEUED || downloadState == STATE_DOWNLOADING),
                    isError = !isLocalAlbum && downloadState == STATE_COMPLETED,
                    onClick = {
                        when (downloadState) {
                            STATE_COMPLETED, STATE_QUEUED, STATE_DOWNLOADING -> onRemoveDownload()
                            else -> onDownload()
                        }
                    },
                ),
                MenuSecondaryTileItem(
                    iconResId = R.drawable.ic_share,
                    text = shareText,
                    enabled = !isLocalAlbum,
                    onClick = {
                        onDismiss()
                        val intent =
                            Intent().apply {
                                action = Intent.ACTION_SEND
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "https://music.youtube.com/playlist?list=${album.album.playlistId}",
                                )
                            }
                        context.startActivity(Intent.createChooser(intent, null))
                    },
                ),
            )
        }

    MenuSecondaryTileGrid(items = tileItems)
}
