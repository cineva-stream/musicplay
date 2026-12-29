/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import com.cinevagroup.musicplay.search.AddSearchHistoryUseCase

class SearchHistoryWriter(
    private val coroutineScope: CoroutineScope,
    private val addSearchHistoryUseCase: AddSearchHistoryUseCase?,
) {
    fun addSearchHistory(query: String) {
        coroutineScope.launch {
            addSearchHistoryUseCase?.invoke(query)
        }
    }
}
