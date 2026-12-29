/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.search

import com.cinevagroup.musicplay.data.repository.SettingsRepository
import com.cinevagroup.musicplay.repository.SearchHistoryRepository
import javax.inject.Inject

class AddSearchHistoryUseCase @Inject constructor(
    private val searchHistoryRepository: SearchHistoryRepository,
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(query: String) {
        if (query.isNotEmpty() && !settingsRepository.isSearchHistoryPaused()) {
            searchHistoryRepository.insertSearchHistory(query)
        }
    }
}
