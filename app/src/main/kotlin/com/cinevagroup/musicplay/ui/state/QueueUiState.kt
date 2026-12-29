/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.state

import androidx.media3.common.Timeline

data class QueueUiState(
    val queueWindows: List<Timeline.Window> = emptyList(),
    val currentWindowIndex: Int = -1,
    val title: String? = null,
    val originRoute: String? = null,
    val songCount: Int = 0,
    val queueDurationMs: Long = 0L,
)
