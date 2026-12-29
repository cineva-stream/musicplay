/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.audiodsp

data class TrackAnalysisResult(
    val bpm: Double = 0.0,
    val mixInTime: Double = 0.0,
    val mixOutTime: Double = 0.0,
    val contentEndTime: Double = 0.0,
    val firstBeat: Double = 0.0,
    val rawJson: String = ""
)
