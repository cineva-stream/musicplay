/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.cinevagroup.musicplay.db.MusicDatabase
import com.cinevagroup.musicplay.db.entities.SearchHistory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchHistoryRepository @Inject constructor(
    private val database: MusicDatabase,
) {
    suspend fun insertSearchHistory(query: String) = withContext(Dispatchers.IO) {
        database.query {
            insert(SearchHistory(query = query))
        }
    }
}
