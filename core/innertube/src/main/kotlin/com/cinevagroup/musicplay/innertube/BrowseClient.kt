/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.innertube

import com.cinevagroup.musicplay.innertube.browse.BrowseAlbumOps
import com.cinevagroup.musicplay.innertube.browse.BrowseArtistOps
import com.cinevagroup.musicplay.innertube.browse.BrowseChartItemConverter
import com.cinevagroup.musicplay.innertube.browse.BrowseChartsOps
import com.cinevagroup.musicplay.innertube.browse.BrowseFeedOps
import com.cinevagroup.musicplay.innertube.browse.BrowseGenericOps
import com.cinevagroup.musicplay.innertube.browse.BrowseLibraryOps
import com.cinevagroup.musicplay.innertube.browse.BrowsePlaylistOps
import com.cinevagroup.musicplay.innertube.browse.BrowseTwoRowItemConverter
import com.cinevagroup.musicplay.innertube.models.AlbumItem
import com.cinevagroup.musicplay.innertube.models.BrowseEndpoint
import com.cinevagroup.musicplay.innertube.models.MusicResponsiveListItemRenderer
import com.cinevagroup.musicplay.innertube.models.MusicTwoRowItemRenderer
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.innertube.models.YTItem
import com.cinevagroup.musicplay.innertube.pages.AlbumPage
import com.cinevagroup.musicplay.innertube.pages.ArtistItemsContinuationPage
import com.cinevagroup.musicplay.innertube.pages.ArtistItemsPage
import com.cinevagroup.musicplay.innertube.pages.ArtistPage
import com.cinevagroup.musicplay.innertube.pages.BrowseResult
import com.cinevagroup.musicplay.innertube.pages.ChartsPage
import com.cinevagroup.musicplay.innertube.pages.ExplorePage
import com.cinevagroup.musicplay.innertube.pages.HistoryPage
import com.cinevagroup.musicplay.innertube.pages.HomePage
import com.cinevagroup.musicplay.innertube.pages.LibraryContinuationPage
import com.cinevagroup.musicplay.innertube.pages.LibraryPage
import com.cinevagroup.musicplay.innertube.pages.MoodAndGenres
import com.cinevagroup.musicplay.innertube.pages.PlaylistContinuationPage
import com.cinevagroup.musicplay.innertube.pages.PlaylistPage

object BrowseClient {
    var traceLogger: ((String) -> Unit)? = null

    suspend fun album(browseId: String, withSongs: Boolean = true): Result<AlbumPage> =
        BrowseAlbumOps.album(browseId, withSongs)

    suspend fun albumSongs(playlistId: String, album: AlbumItem? = null): Result<List<SongItem>> =
        BrowseAlbumOps.albumSongs(playlistId, album)

    suspend fun artist(browseId: String): Result<ArtistPage> =
        BrowseArtistOps.artist(browseId)

    suspend fun artistItems(endpoint: BrowseEndpoint): Result<ArtistItemsPage> =
        BrowseArtistOps.artistItems(endpoint)

    suspend fun artistItemsContinuation(continuation: String): Result<ArtistItemsContinuationPage> =
        BrowseArtistOps.artistItemsContinuation(continuation)

    suspend fun playlist(playlistId: String): Result<PlaylistPage> =
        BrowsePlaylistOps.playlist(playlistId)

    suspend fun playlistContinuation(continuation: String, playlistId: String? = null): Result<PlaylistContinuationPage> =
        BrowsePlaylistOps.playlistContinuation(continuation, playlistId)

    suspend fun home(continuation: String? = null, params: String? = null): Result<HomePage> =
        BrowseFeedOps.home(continuation, params)

    suspend fun explore(): Result<ExplorePage> = BrowseFeedOps.explore()

    suspend fun newReleaseAlbums(): Result<List<AlbumItem>> = BrowseFeedOps.newReleaseAlbums()

    suspend fun moodAndGenres(): Result<List<MoodAndGenres>> = BrowseFeedOps.moodAndGenres()

    suspend fun browse(browseId: String, params: String? = null): Result<BrowseResult> =
        BrowseGenericOps.browse(browseId, params)

    suspend fun library(browseId: String, tabIndex: Int = 0): Result<LibraryPage> =
        BrowseLibraryOps.library(browseId, tabIndex)

    suspend fun libraryContinuation(continuation: String): Result<LibraryContinuationPage> =
        BrowseLibraryOps.libraryContinuation(continuation)

    suspend fun libraryRecentActivity(): Result<LibraryPage> =
        BrowseLibraryOps.libraryRecentActivity()

    suspend fun getChartsPage(continuation: String? = null): Result<ChartsPage> =
        BrowseChartsOps.getChartsPage(continuation)

    suspend fun musicHistory(): Result<HistoryPage> = BrowseLibraryOps.musicHistory()

    internal fun convertToChartItem(renderer: MusicResponsiveListItemRenderer): YTItem? =
        BrowseChartItemConverter.convertToChartItem(renderer)

    internal fun convertMusicTwoRowItem(renderer: MusicTwoRowItemRenderer): YTItem? =
        BrowseTwoRowItemConverter.convertMusicTwoRowItem(renderer)
}
