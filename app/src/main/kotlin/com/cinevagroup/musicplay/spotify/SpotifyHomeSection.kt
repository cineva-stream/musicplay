/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.spotify

import androidx.compose.runtime.Immutable
import com.cinevagroup.musicplay.spotify.models.SpotifyAlbum
import com.cinevagroup.musicplay.spotify.models.SpotifyArtist
import com.cinevagroup.musicplay.spotify.models.SpotifyPlaylist
import com.cinevagroup.musicplay.spotify.models.SpotifyTrack

@Immutable
data class SpotifyHomeSection(
    val title: String,
    val type: SectionType,
    val tracks: List<SpotifyTrack> = emptyList(),
    val artists: List<SpotifyArtist> = emptyList(),
    val albums: List<SpotifyAlbum> = emptyList(),
    val playlists: List<SpotifyPlaylist> = emptyList()
)

enum class SectionType {
    TRACKS,
    TRACK_CARDS,
    ARTISTS,
    ALBUMS,
    PLAYLISTS
}
