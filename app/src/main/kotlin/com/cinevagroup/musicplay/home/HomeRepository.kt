/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.home

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import com.cinevagroup.musicplay.constants.DisableBlurKey
import com.cinevagroup.musicplay.constants.HeroCarouselRichCardsKey
import com.cinevagroup.musicplay.constants.QuickPicksDisplayMode
import com.cinevagroup.musicplay.constants.QuickPicksDisplayModeKey
import com.cinevagroup.musicplay.constants.ShowHomeCategoryChipsKey
import com.cinevagroup.musicplay.extensions.toEnum
import com.cinevagroup.musicplay.innertube.YouTube
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.utils.dataStore
import javax.inject.Inject

class HomeRepository
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        val showCategoryChips: Flow<Boolean> =
            context.dataStore.data
                .map { preferences -> preferences[ShowHomeCategoryChipsKey] ?: true }
                .distinctUntilChanged()

        val quickPicksDisplayMode: Flow<QuickPicksDisplayMode> =
            context.dataStore.data
                .map { preferences ->
                    preferences[QuickPicksDisplayModeKey].toEnum(QuickPicksDisplayMode.HERO)
                }.distinctUntilChanged()

        val showTonalBackdrop: Flow<Boolean> =
            context.dataStore.data
                .map { preferences -> preferences[DisableBlurKey] != true }
                .distinctUntilChanged()

        val heroCarouselRichCards: Flow<Boolean> =
            context.dataStore.data
                .map { preferences -> preferences[HeroCarouselRichCardsKey] ?: true }
                .distinctUntilChanged()

        suspend fun loadPlaylistPreview(
            playlistId: String,
            limit: Int,
        ): Result<List<SongItem>> {
            val result = YouTube.playlist(playlistId)
            result.exceptionOrNull()?.let { throwable ->
                if (throwable is CancellationException) throw throwable
            }
            return result.map { page -> page.songs.take(limit.coerceAtLeast(0)) }
        }
    }
