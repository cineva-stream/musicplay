/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.spotify

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import com.cinevagroup.musicplay.spotify.api.SpotifyAlbumApi
import com.cinevagroup.musicplay.spotify.api.SpotifyArtistApi
import com.cinevagroup.musicplay.spotify.api.SpotifyFeedApi
import com.cinevagroup.musicplay.spotify.api.SpotifyLibraryQueryApi
import com.cinevagroup.musicplay.spotify.api.SpotifySpclientMetadata
import com.cinevagroup.musicplay.spotify.models.SpotifyAlbum
import com.cinevagroup.musicplay.spotify.models.SpotifyArtist
import com.cinevagroup.musicplay.spotify.models.SpotifyHomeFeed
import com.cinevagroup.musicplay.spotify.models.SpotifyPaging
import com.cinevagroup.musicplay.spotify.models.SpotifyRecentlyPlayed
import com.cinevagroup.musicplay.spotify.models.SpotifyRecommendations
import com.cinevagroup.musicplay.spotify.models.SpotifySavedTrack
import com.cinevagroup.musicplay.spotify.models.SpotifyTrack
import com.cinevagroup.musicplay.spotify.models.SpotifyUser

object SpotifyLibraryApi {
    suspend fun me(): Result<SpotifyUser> = SpotifyLibraryQueryApi.me()
    suspend fun myArtists(limit: Int = 50, offset: Int = 0): Result<SpotifyPaging<SpotifyArtist>> =
        SpotifyLibraryQueryApi.myArtists(limit, offset)
    suspend fun likedSongs(limit: Int = 50, offset: Int = 0): Result<SpotifyPaging<SpotifySavedTrack>> =
        SpotifyLibraryQueryApi.likedSongs(limit, offset)
    suspend fun addToLibrary(uris: List<String>): Result<Unit> = SpotifyLibraryQueryApi.addToLibrary(uris)
    suspend fun removeFromLibrary(uris: List<String>): Result<Unit> = SpotifyLibraryQueryApi.removeFromLibrary(uris)
    suspend fun recentlyPlayed(limit: Int = 20): Result<SpotifyRecentlyPlayed> =
        SpotifyLibraryQueryApi.recentlyPlayed(limit)
    suspend fun topTracks(timeRange: String = "medium_term", limit: Int = 50, offset: Int = 0): Result<SpotifyPaging<SpotifyTrack>> =
        SpotifyLibraryQueryApi.topTracks(timeRange, limit, offset)
    suspend fun topArtists(timeRange: String = "medium_term", limit: Int = 50, offset: Int = 0): Result<SpotifyPaging<SpotifyArtist>> =
        SpotifyLibraryQueryApi.topArtists(timeRange, limit, offset)
    suspend fun recommendations(
        seedTrackIds: List<String> = emptyList(),
        seedArtistIds: List<String> = emptyList(),
        seedGenres: List<String> = emptyList(),
        limit: Int = 50,
    ): Result<SpotifyRecommendations> = SpotifyFeedApi.recommendations(seedTrackIds, seedArtistIds, seedGenres, limit)
    suspend fun newReleases(limit: Int = 20, offset: Int = 0): Result<NewReleasesResponse> =
        SpotifyFeedApi.newReleases(limit, offset)
    suspend fun home(
        sectionItemsLimit: Int = 10,
        timeZone: String = java.util.TimeZone.getDefault().id,
    ): Result<SpotifyHomeFeed> = SpotifyFeedApi.home(sectionItemsLimit, timeZone)
    suspend fun album(albumId: String): Result<SpotifyAlbum> = SpotifyAlbumApi.album(albumId)
    suspend fun artist(artistId: String): Result<SpotifyArtist> = SpotifyArtistApi.artist(artistId)
    suspend fun artistTopTracks(artistId: String, market: String = "US"): Result<ArtistTopTracksResponse> =
        SpotifyArtistApi.artistTopTracks(artistId, market)
    suspend fun artistRelatedArtists(artistId: String): Result<List<SpotifyArtist>> =
        SpotifyArtistApi.artistRelatedArtists(artistId)
    suspend fun relatedArtists(artistId: String): Result<RelatedArtistsResponse> =
        SpotifyArtistApi.relatedArtists(artistId)

    suspend fun track(trackId: String): Result<SpotifyTrack?> =
        try {
            val cleanId = trackId.substringAfterLast(':').trim()
            if (cleanId.isEmpty()) {
                Result.success(null)
            } else {
                val uri = SpotifySpclientMetadata.canonicalMusicUri("spotify:track:$cleanId") ?: "spotify:track:$cleanId"
                Result.success(SpotifySpclientMetadata.hydrateTracks(listOf(uri))[uri])
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Result.failure(t)
        }
}

@Serializable
data class ArtistTopTracksResponse(val tracks: List<SpotifyTrack> = emptyList())

@Serializable
data class RelatedArtistsResponse(val artists: List<SpotifyArtist> = emptyList())

@Serializable
data class NewReleasesResponse(val albums: SpotifyPaging<SpotifyAlbum>? = null)
