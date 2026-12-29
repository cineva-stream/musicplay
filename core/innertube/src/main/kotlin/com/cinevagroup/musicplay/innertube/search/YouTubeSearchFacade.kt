/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.innertube.search

import com.cinevagroup.musicplay.innertube.SearchFilter
import com.cinevagroup.musicplay.innertube.models.SearchSuggestions
import com.cinevagroup.musicplay.innertube.models.YouTubeLocale
import com.cinevagroup.musicplay.innertube.pages.SearchResult
import com.cinevagroup.musicplay.innertube.pages.SearchSummaryPage

interface YouTubeSearchFacade {
    suspend fun searchSuggestions(query: String): Result<SearchSuggestions>

    suspend fun searchSummary(
        query: String,
        useAccountContext: Boolean = true,
    ): Result<SearchSummaryPage>

    suspend fun search(
        query: String,
        filter: SearchFilter? = null,
        useAccountContext: Boolean = true,
        localeOverride: YouTubeLocale? = null,
    ): Result<SearchResult>

    suspend fun searchContinuation(
        continuation: String,
        useAccountContext: Boolean = true,
    ): Result<SearchResult>
}
