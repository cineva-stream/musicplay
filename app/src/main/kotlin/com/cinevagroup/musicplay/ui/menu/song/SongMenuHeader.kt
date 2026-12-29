/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.menu.song

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.component.musicPlayFavoritePainter
import com.cinevagroup.musicplay.constants.LikeSource
import com.cinevagroup.musicplay.constants.SpotifySyncLikesKey
import com.cinevagroup.musicplay.db.MusicDatabase
import com.cinevagroup.musicplay.db.entities.Song
import com.cinevagroup.musicplay.download.FlacDownloader
import com.cinevagroup.musicplay.extensions.toMediaItem
import com.cinevagroup.musicplay.playback.ExoDownloadService
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.ui.component.MusicPlayIconButton
import com.cinevagroup.musicplay.ui.component.MusicPlayTrackRow
import com.cinevagroup.musicplay.ui.menu.MenuSecondaryTileGrid
import com.cinevagroup.musicplay.ui.menu.MenuSecondaryTileItem
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.utils.LikeSourceResolver
import com.cinevagroup.musicplay.utils.SyncUtils
import com.cinevagroup.musicplay.utils.rememberPreference
import com.cinevagroup.musicplay.utils.shareLocalAudio

@Composable
internal fun SongMenuHeader(
    song: Song,
    likeSource: LikeSource,
    isLiked: Boolean,
    database: MusicDatabase,
    syncUtils: SyncUtils,
) {
    val (syncSpotifyLikes) = rememberPreference(SpotifySyncLikesKey, false)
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
        MusicPlayTrackRow(
            song = song,
            showBadges = false,
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            trailingContent = {
                MusicPlayIconButton(
                    onClick = {
                        val s = song.song.localToggleLike(likeSource, syncSpotifyLikes)
                        database.query {
                            update(s)
                        }
                        val spotifyId = if (LikeSourceResolver.isSpotifyId(s.id, s.isLocal)) s.id else null
                        syncUtils.likeSong(s, likeSource, spotifyId)
                    },
                ) {
                    Icon(
                        painter = musicPlayFavoritePainter(isLiked = isLiked),
                        tint = if (isLiked) MaterialTheme.colorScheme.error else LocalContentColor.current,
                        contentDescription = null,
                    )
                }
            },
        )
    }
}

@Composable
internal fun SongMenuBentoTileGrid(
    song: Song,
    isLocalSong: Boolean,
    download: Download?,
    playerConnection: PlayerConnection,
    context: Context,
    onDismiss: () -> Unit,
    onShowChoosePlaylistDialog: () -> Unit,
) {
    val addToQueueText = stringResource(R.string.add_to_queue)
    val addToPlaylistText = stringResource(R.string.add_to_playlist)
    val shareText = stringResource(R.string.share)
    val downloadText = when (download?.state) {
        Download.STATE_COMPLETED -> stringResource(R.string.remove_download)
        Download.STATE_QUEUED, Download.STATE_DOWNLOADING -> stringResource(R.string.downloading)
        else -> stringResource(R.string.action_download)
    }

    val tileItems =
        remember(
            song,
            isLocalSong,
            download?.state,
            addToQueueText,
            addToPlaylistText,
            downloadText,
            shareText,
            context,
            onDismiss,
            playerConnection,
            onShowChoosePlaylistDialog,
        ) {
            listOf(
                MenuSecondaryTileItem(
                    iconResId = R.drawable.queue_music,
                    text = addToQueueText,
                    onClick = {
                        onDismiss()
                        playerConnection.addToQueue(song.toMediaItem())
                    },
                ),
                MenuSecondaryTileItem(
                    iconResId = R.drawable.playlist_add,
                    text = addToPlaylistText,
                    onClick = onShowChoosePlaylistDialog,
                ),
                MenuSecondaryTileItem(
                    iconResId = if (download?.state == Download.STATE_COMPLETED) R.drawable.offline else R.drawable.download,
                    text = downloadText,
                    enabled = !isLocalSong,
                    isLoading = !isLocalSong && (download?.state == Download.STATE_QUEUED || download?.state == Download.STATE_DOWNLOADING),
                    isError = !isLocalSong && download?.state == Download.STATE_COMPLETED,
                    onClick = {
                        when (download?.state) {
                            Download.STATE_COMPLETED,
                            Download.STATE_QUEUED,
                            Download.STATE_DOWNLOADING,
                            -> {
                                DownloadService.sendRemoveDownload(
                                    context,
                                    ExoDownloadService::class.java,
                                    song.id,
                                    false,
                                )
                                FlacDownloader.deleteFlac(
                                    context,
                                    song.id,
                                    song.song.title,
                                    song.artists.mapNotNull { it.name.takeIf(String::isNotBlank) }.joinToString(", "),
                                    song.song.albumName.orEmpty(),
                                )
                            }

                            else -> {
                                val downloadRequest =
                                    DownloadRequest
                                        .Builder(song.id, song.id.toUri())
                                        .setCustomCacheKey(song.id)
                                        .setData(song.song.title.toByteArray())
                                        .build()
                                DownloadService.sendAddDownload(
                                    context,
                                    ExoDownloadService::class.java,
                                    downloadRequest,
                                    false,
                                )
                            }
                        }
                    },
                ),
                MenuSecondaryTileItem(
                    iconResId = R.drawable.ic_share,
                    text = shareText,
                    onClick = {
                        onDismiss()
                        if (isLocalSong) {
                            shareLocalAudio(context, song.id, song.format?.mimeType)
                        } else {
                            val intent =
                                Intent().apply {
                                    action = Intent.ACTION_SEND
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "https://music.youtube.com/watch?v=${song.id}",
                                    )
                                }
                            context.startActivity(Intent.createChooser(intent, null))
                        }
                    },
                ),
            )
        }

    MenuSecondaryTileGrid(items = tileItems)
}
