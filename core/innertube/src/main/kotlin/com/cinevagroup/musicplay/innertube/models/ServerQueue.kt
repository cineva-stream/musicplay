/*
 * MusicPlay (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.cinevagroup.musicplay.innertube.models

data class ServerQueue(
    val tracks: List<SongItem>,
    val currentIndex: Int,
    val watchedAtEpochSeconds: Long?,
)
