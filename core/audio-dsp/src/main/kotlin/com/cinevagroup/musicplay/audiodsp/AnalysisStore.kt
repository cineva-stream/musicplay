/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.audiodsp

import kotlinx.coroutines.flow.Flow

interface AnalysisStore {
    fun getCached(trackId: String): TrackAnalysisResult?
    val analysisEvents: Flow<Pair<String, TrackAnalysisResult>>
}
