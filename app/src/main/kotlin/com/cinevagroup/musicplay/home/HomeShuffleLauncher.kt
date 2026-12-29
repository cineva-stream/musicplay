/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.home

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.cinevagroup.musicplay.db.MusicDatabase
import com.cinevagroup.musicplay.db.entities.Album
import com.cinevagroup.musicplay.db.entities.Artist
import com.cinevagroup.musicplay.db.entities.Playlist
import com.cinevagroup.musicplay.db.entities.Song
import com.cinevagroup.musicplay.extensions.toMediaItem
import com.cinevagroup.musicplay.innertube.models.AlbumItem
import com.cinevagroup.musicplay.innertube.models.ArtistItem
import com.cinevagroup.musicplay.innertube.models.PlaylistItem
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.models.toMediaMetadata
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.playback.queues.ListQueue
import com.cinevagroup.musicplay.playback.queues.LocalAlbumRadio
import com.cinevagroup.musicplay.playback.queues.YouTubeAlbumRadio
import com.cinevagroup.musicplay.playback.queues.YouTubeQueue
import kotlin.random.Random

internal fun launchHomeShuffle(
    coroutineScope: CoroutineScope,
    homeViewModel: HomeViewModel,
    playerConnection: PlayerConnection?,
    database: MusicDatabase?,
) {
    val localItems = homeViewModel.allLocalItems.value
    val ytItems = homeViewModel.allYtItems.value
    val useLocalSource =
        when {
            localItems.isNotEmpty() && ytItems.isNotEmpty() -> {
                Random.nextFloat() < 0.5f
            }

            localItems.isNotEmpty() -> {
                true
            }

            else -> {
                false
            }
        }

    coroutineScope.launch(Dispatchers.Main) {
        if (useLocalSource) {
            when (val luckyItem = localItems.random()) {
                is Song -> {
                    playerConnection?.playQueue(
                        if (luckyItem.song.isLocal) {
                            ListQueue(items = listOf(luckyItem.toMediaItem()))
                        } else {
                            YouTubeQueue.radio(luckyItem.toMediaMetadata())
                        },
                    )
                }

                is Album -> {
                    val albumWithSongs =
                        if (database != null) {
                            withContext(Dispatchers.IO) {
                                database.albumWithSongs(luckyItem.id).first()
                            }
                        } else {
                            null
                        }

                    albumWithSongs?.let {
                        playerConnection?.playQueue(LocalAlbumRadio(it))
                    }
                }

                is Artist, is Playlist -> {}
            }
        } else {
            when (val luckyItem = ytItems.random()) {
                is SongItem -> {
                    playerConnection?.playQueue(
                        YouTubeQueue.radio(luckyItem.toMediaMetadata()),
                    )
                }

                is AlbumItem -> {
                    playerConnection?.playQueue(
                        YouTubeAlbumRadio(luckyItem.playlistId),
                    )
                }

                is ArtistItem -> {
                    luckyItem.radioEndpoint?.let {
                        playerConnection?.playQueue(YouTubeQueue(it))
                    }
                }

                is PlaylistItem -> {
                    luckyItem.playEndpoint?.let {
                        playerConnection?.playQueue(YouTubeQueue.playlist(it))
                    }
                }
            }
        }
    }
}
