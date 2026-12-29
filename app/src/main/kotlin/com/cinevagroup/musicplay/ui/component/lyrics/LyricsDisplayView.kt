/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.component.lyrics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.db.entities.LyricsEntity.Companion.LYRICS_NOT_FOUND
import com.cinevagroup.musicplay.ui.component.MusicPlayMascot
import com.cinevagroup.musicplay.ui.component.MusicPlayMood
import com.cinevagroup.musicplay.ui.component.shimmer.ShimmerHost
import com.cinevagroup.musicplay.ui.component.shimmer.TextPlaceholder

@Composable
internal fun LyricsDisplayView(
    lyrics: String?,
    isSynced: Boolean,
    plainLyrics: PlainLyrics,
    listState: LazyListState,
    selectedLineKeySet: Set<String>,
    textColor: Color,
    normalTextStyle: TextStyle,
    onPlainLineClicked: (String) -> Unit,
    onPlainLinePressed: (String) -> Unit,
    isParsing: Boolean = false,
    musicPlayDocument: MusicPlayLyricsDocument = MusicPlayLyricsDocument(emptyList()),
    lyricsSessionKey: Any = musicPlayDocument,
    musicPlayPositionMsProvider: () -> Long = { 0L },
    musicPlayStyle: MusicPlayLyricsStyle = MusicPlayLyricsStyle(),
    autoScrollEnabled: Boolean = true,
    onMusicPlaySeek: (Long) -> Unit = {},
    onMusicPlayLineLongPress: ((MusicPlayLyricsLine) -> Unit)? = null,
    bottomOverlayPadding: Dp = 0.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize().padding(bottom = 12.dp),
    ) {
        when {
            lyrics == LYRICS_NOT_FOUND -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    MusicPlayMascot(
                        mood = MusicPlayMood.Thinking,
                        modifier = Modifier.size(120.dp),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.lyrics_not_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            lyrics == null || isParsing -> {
                ShimmerHost { repeat(6) { TextPlaceholder() } }
            }

            isSynced && musicPlayDocument.lines.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.lyrics_not_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            !isSynced && plainLyrics.items.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.lyrics_not_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            !isSynced -> {
                PlainLyricsView(
                    lines = plainLyrics,
                    listState = listState,
                    selectedLineKeys = selectedLineKeySet,
                    textColor = textColor,
                    textStyle = normalTextStyle,
                    onLineClicked = onPlainLineClicked,
                    onLinePressed = onPlainLinePressed,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                )
            }

            else -> {
                MusicPlayKaraokeView(
                    document = musicPlayDocument,
                    positionMsProvider = musicPlayPositionMsProvider,
                    sessionKey = lyricsSessionKey,
                    style = musicPlayStyle,
                    autoScrollEnabled = autoScrollEnabled,
                    resumeAutoscrollLabel = stringResource(R.string.resume_autoscroll),
                    writtenByFormat = stringResource(R.string.written_by),
                    bottomOverlayPadding = bottomOverlayPadding,
                    listState = listState,
                    onSeek = onMusicPlaySeek,
                    onLineLongPress = onMusicPlayLineLongPress,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                )
            }
        }
    }
}
