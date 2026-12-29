/*
 * MusicPlay (2026) | Original work by Cineva Group
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.component.lyrics

import androidx.compose.runtime.Immutable

@Immutable
data class MusicPlayLyricsWord(
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val isBackground: Boolean = false,
)

@Immutable
data class MusicPlayLyricsLine(
    val timeMs: Long,
    val endTimeMs: Long,
    val text: String,
    val words: List<MusicPlayLyricsWord> = emptyList(),
    val agent: String? = null,
    val isInstrumental: Boolean = false,
    val romanizedText: String? = null,
    val romanizedWords: List<MusicPlayLyricsWord> = emptyList(),
    val translationText: String? = null,
)

@Immutable
data class MusicPlayLyricsDocument(
    val lines: List<MusicPlayLyricsLine>,
    val songwriters: List<String> = emptyList(),
    val isWordSynced: Boolean = false,
)

enum class MusicPlayLyricsAlignment {
    Start,
    Center,
    End,
    AutoByAgent,
}
