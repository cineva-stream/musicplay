/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.menu.youtube.playlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.component.musicPlayFavoritePainter
import com.cinevagroup.musicplay.db.MusicDatabase
import com.cinevagroup.musicplay.db.entities.Playlist
import com.cinevagroup.musicplay.db.entities.PlaylistEntity
import com.cinevagroup.musicplay.db.entities.PlaylistSongMap
import com.cinevagroup.musicplay.innertube.YouTube
import com.cinevagroup.musicplay.innertube.models.PlaylistItem
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.innertube.utils.completed
import com.cinevagroup.musicplay.models.toMediaMetadata
import com.cinevagroup.musicplay.ui.component.YouTubeListItem
import com.cinevagroup.musicplay.ui.component.MusicPlayIconButton
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard

@Composable
internal fun YouTubePlaylistMenuHeader(
    playlist: PlaylistItem,
    songs: List<SongItem>,
    dbPlaylist: Playlist?,
    database: MusicDatabase,
    coroutineScope: CoroutineScope,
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
        YouTubeListItem(
            item = playlist,
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            trailingContent = {
                if (playlist.id != "LM" && !playlist.isEditable) {
                    MusicPlayIconButton(
                        onClick = {
                            if (dbPlaylist?.playlist == null) {
                                coroutineScope.launch(Dispatchers.IO) {
                                    val fetchedSongs =
                                        songs.ifEmpty {
                                            YouTube
                                                .playlist(playlist.id)
                                                .completed()
                                                .getOrNull()
                                                ?.songs
                                                .orEmpty()
                                        }
                                    database.withTransaction {
                                        val existingPlaylist = playlistEntityByBrowseId(playlist.id)
                                        val targetPlaylistId =
                                            if (existingPlaylist == null) {
                                                val playlistEntity =
                                                    PlaylistEntity(
                                                        name = playlist.title,
                                                        browseId = playlist.id,
                                                        thumbnailUrl = playlist.thumbnail,
                                                        isEditable = false,
                                                        remoteSongCount =
                                                            playlist.songCountText?.let {
                                                                Regex("""\d+""").find(it)?.value?.toIntOrNull()
                                                            },
                                                        playEndpointParams = playlist.playEndpoint?.params,
                                                        shuffleEndpointParams = playlist.shuffleEndpoint?.params,
                                                        radioEndpointParams = playlist.radioEndpoint?.params,
                                                    ).toggleLike()
                                                insert(playlistEntity)
                                                playlistEntityByBrowseId(playlist.id)?.id ?: playlistEntity.id
                                            } else {
                                                val refreshedPlaylist =
                                                    existingPlaylist.copy(
                                                        name = playlist.title,
                                                        browseId = playlist.id,
                                                        thumbnailUrl = playlist.thumbnail,
                                                        isEditable = playlist.isEditable,
                                                        remoteSongCount =
                                                            playlist.songCountText?.let {
                                                                Regex("""\d+""").find(it)?.value?.toIntOrNull()
                                                            },
                                                        playEndpointParams = playlist.playEndpoint?.params,
                                                        shuffleEndpointParams = playlist.shuffleEndpoint?.params,
                                                        radioEndpointParams = playlist.radioEndpoint?.params,
                                                    )
                                                update(
                                                    if (existingPlaylist.bookmarkedAt == null) {
                                                        refreshedPlaylist.toggleLike()
                                                    } else {
                                                        refreshedPlaylist
                                                    },
                                                )
                                                existingPlaylist.id
                                            }
                                        if (fetchedSongs.isNotEmpty()) {
                                            clearPlaylist(targetPlaylistId)
                                            fetchedSongs.forEach { song -> insert(song.toMediaMetadata()) }
                                            fetchedSongs
                                                .mapIndexed { index, song ->
                                                    PlaylistSongMap(
                                                        songId = song.id,
                                                        playlistId = targetPlaylistId,
                                                        position = index,
                                                        setVideoId = song.setVideoId,
                                                    )
                                                }.forEach(::insert)
                                        }
                                    }
                                }
                            } else {
                                database.transaction {
                                    val currentPlaylist = dbPlaylist.playlist
                                    update(currentPlaylist, playlist)
                                    update(currentPlaylist.toggleLike())
                                }
                            }
                        },
                    ) {
                        Icon(
                            painter = musicPlayFavoritePainter(isLiked = dbPlaylist?.playlist?.bookmarkedAt != null),
                            tint =
                                if (dbPlaylist?.playlist?.bookmarkedAt != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    LocalContentColor.current
                                },
                            contentDescription = null,
                        )
                    }
                }
            },
        )
    }
}
