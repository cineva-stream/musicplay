/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.spotify

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import com.cinevagroup.musicplay.spotify.parser.SpotifyHomeParser
import com.cinevagroup.musicplay.spotify.parser.SpotifyPlaylistParser
import com.cinevagroup.musicplay.spotify.parser.SpotifyTrackParser
import com.cinevagroup.musicplay.spotify.models.SpotifyAlbum
import com.cinevagroup.musicplay.spotify.models.SpotifyArtist
import com.cinevagroup.musicplay.spotify.models.SpotifyHomeFeedItem
import com.cinevagroup.musicplay.spotify.models.SpotifyHomeFeedSection
import com.cinevagroup.musicplay.spotify.models.SpotifyImage
import com.cinevagroup.musicplay.spotify.models.SpotifyLibraryFolder
import com.cinevagroup.musicplay.spotify.models.SpotifyPlaylist
import com.cinevagroup.musicplay.spotify.models.SpotifySimpleAlbum
import com.cinevagroup.musicplay.spotify.models.SpotifySimpleArtist
import com.cinevagroup.musicplay.spotify.models.SpotifyTrack

internal object SpotifyParsers {
    fun parseGqlImage(source: JsonObject): SpotifyImage? = SpotifyTrackParser.parseGqlImage(source)

    fun parseGqlImages(sources: JsonArray?): List<SpotifyImage> = SpotifyTrackParser.parseGqlImages(sources)

    fun parseGqlSimpleArtist(artistObj: JsonObject): SpotifySimpleArtist? =
        SpotifyTrackParser.parseGqlSimpleArtist(artistObj)

    fun parseGqlTrack(
        trackData: JsonObject,
        albumOverride: SpotifySimpleAlbum? = null,
        uriOverride: String? = null,
    ): SpotifyTrack = SpotifyTrackParser.parseGqlTrack(trackData, albumOverride, uriOverride)

    fun parseGqlTrackDurationMs(trackData: JsonObject): Int =
        SpotifyTrackParser.parseGqlTrackDurationMs(trackData)

    fun parseGqlPlaylistImages(imagesObj: JsonObject?): List<SpotifyImage> =
        SpotifyPlaylistParser.parseGqlPlaylistImages(imagesObj)

    fun parsePlaylistWrapper(wrapper: JsonObject): SpotifyPlaylist? =
        SpotifyPlaylistParser.parsePlaylistWrapper(wrapper)

    fun parsePlaylistTrackCount(data: JsonObject): Int? =
        SpotifyPlaylistParser.parsePlaylistTrackCount(data)

    fun parseFolderWrapper(wrapper: JsonObject): SpotifyLibraryFolder? =
        SpotifyPlaylistParser.parseFolderWrapper(wrapper)

    fun parseGqlSearchAlbum(data: JsonObject): SpotifyAlbum =
        SpotifyHomeParser.parseGqlSearchAlbum(data)

    fun parseGqlSearchArtist(data: JsonObject): SpotifyArtist =
        SpotifyHomeParser.parseGqlSearchArtist(data)

    fun parseGqlSearchPlaylist(data: JsonObject): SpotifyPlaylist =
        SpotifyPlaylistParser.parseGqlSearchPlaylist(data)

    fun parseHomeSection(sectionObj: JsonObject): SpotifyHomeFeedSection? =
        SpotifyHomeParser.parseHomeSection(sectionObj)

    fun parseHomeItem(itemObj: JsonObject): SpotifyHomeFeedItem? =
        SpotifyHomeParser.parseHomeItem(itemObj)

    fun parseHomePlaylist(data: JsonObject): SpotifyHomeFeedItem.Playlist? =
        SpotifyHomeParser.parseHomePlaylist(data)

    fun parseHomeAlbum(data: JsonObject): SpotifyHomeFeedItem.Album? =
        SpotifyHomeParser.parseHomeAlbum(data)

    fun parseHomeArtist(data: JsonObject): SpotifyHomeFeedItem.Artist? =
        SpotifyHomeParser.parseHomeArtist(data)
}
