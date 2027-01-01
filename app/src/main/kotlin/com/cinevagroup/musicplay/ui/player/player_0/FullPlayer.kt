/*
 * MusicPlay (2026) | Original work by Cineva Group
 * https://github.com/cineva-stream/MusicPlay
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.player.player_0

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.StateFlow
import com.cinevagroup.musicplay.constants.ShowInlineLyricsKey
import com.cinevagroup.musicplay.ui.component.LikeBurstState
import com.cinevagroup.musicplay.ui.player.player_0.buttons.PlayerAction
import com.cinevagroup.musicplay.ui.player.player_0.full.FullPlayerCoverSlot
import com.cinevagroup.musicplay.ui.player.player_0.full.FullPlayerToolbarSlot
import com.cinevagroup.musicplay.ui.player.player_0.sett.PlayerMenuScreen
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.state.PlayerUiState
import com.cinevagroup.musicplay.ui.state.UpdateState
import com.cinevagroup.musicplay.utils.rememberPreference

@Composable
fun FullPlayer(
    state: PlayerUiState,
    playbackProgress: StateFlow<Long>,
    canvasState: PlayerCanvasState = rememberPlayerCanvasState(state.trackUrl, state.title, state.artist),
    slideOffset: () -> Float,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onSeekStarted: () -> Unit,
    onBackgroundStyleChanged: (Boolean) -> Unit,
    updateState: UpdateState,
    onOpenSettingsMenu: (PlayerMenuScreen) -> Unit,
    onOpenQueue: () -> Unit = {},
    lyricsFractionProvider: () -> Float = { if (state.isLyricsVisible) 1f else 0f },
    queueFractionProvider: () -> Float = { 0f },
    isVisible: Boolean = true,
    likeBurst: LikeBurstState? = null,
    onBadgeClick: () -> Unit = {},
    onMoreButtonBoundsChanged: (Rect) -> Unit = {},
) {
    val motionState = rememberFullPlayerMotionState(
        state = state,
        slideOffset = slideOffset,
        lyricsFractionProvider = lyricsFractionProvider,
        queueFractionProvider = queueFractionProvider,
    )

    val localDensity = LocalDensity.current
    val capsuleHeaderHeightPx = with(localDensity) { CapsuleDefaults.totalHeaderHeight().roundToPx().toFloat() }
    val (showInlineLyrics) = rememberPreference(ShowInlineLyricsKey, defaultValue = true)
    val isInlineLyricsInteractive by remember {
        derivedStateOf { queueFractionProvider() < 0.30f }
    }

    var rootCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var rootHeightPx by remember { mutableFloatStateOf(0f) }
    var safeWidthPx by remember { mutableFloatStateOf(0f) }
    var toolbarTopInRoot by remember { mutableFloatStateOf(0f) }
    var toolbarBottomInRoot by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { rootHeightPx = it.height.toFloat() }
            .onGloballyPositioned { rootCoordinates = it }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            PlayerLayout(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { safeWidthPx = it.width.toFloat() }
                    .graphicsLayer {
                        val lyricsFraction = lyricsFractionProvider()
                        alpha = (1f - lyricsFraction).coerceIn(0f, 1f)
                    },
                toolbar = {
                    FullPlayerToolbarSlot(
                        state = state,
                        updateState = updateState,
                        rootCoordinates = rootCoordinates,
                        queueFractionProvider = queueFractionProvider,
                        onCollapseClick = onCollapseClick,
                        onBackgroundStyleChanged = onBackgroundStyleChanged,
                        onOpenSettingsMenu = onOpenSettingsMenu,
                        onAction = onAction,
                        onPositionedInRoot = { top, bottom ->
                            toolbarTopInRoot = top
                            toolbarBottomInRoot = bottom
                        },
                        onMoreButtonBoundsChanged = onMoreButtonBoundsChanged,
                    )
                },
                cover = {
                    FullPlayerCoverSlot(
                        state = state,
                        canvasState = canvasState,
                        motionState = motionState,
                        rootCoordinates = rootCoordinates,
                        rootHeightPx = rootHeightPx,
                        safeWidthPx = safeWidthPx,
                        capsuleHeaderHeightPx = capsuleHeaderHeightPx,
                        toolbarTopInRoot = toolbarTopInRoot,
                        slideOffset = slideOffset,
                        queueFractionProvider = queueFractionProvider,
                        lyricsFractionProvider = lyricsFractionProvider,
                        onAction = onAction,
                        likeBurst = likeBurst,
                    )
                },
                controls = {
                    FullPlayerControlsGroup(
                        state = state,
                        playbackProgress = playbackProgress,
                        slideOffset = slideOffset,
                        controlsOffsetY = { motionState.controlsOffsetY },
                        queueFractionProvider = queueFractionProvider,
                        onAction = onAction,
                        onSeek = onSeek,
                        onSeekStarted = onSeekStarted,
                        onOpenSettingsMenu = onOpenSettingsMenu,
                        onOpenQueue = onOpenQueue,
                        isVisible = isVisible,
                        likeBurst = likeBurst,
                        rootHeightPx = rootHeightPx,
                        capsuleHeaderHeightPx = capsuleHeaderHeightPx,
                        toolbarBottomInRootPx = toolbarBottomInRoot,
                        rootCoordinates = rootCoordinates,
                        onBadgeClick = onBadgeClick,
                        onMoreButtonBoundsChanged = onMoreButtonBoundsChanged,
                    )
                },
                inlineLyrics = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = SettingsDimensions.PlayerControlsHorizontalPadding)
                            .widthIn(max = 420.dp)
                            .graphicsLayer {
                                val q = queueFractionProvider().coerceIn(0f, 1f)
                                val p = (q / 0.30f).coerceIn(0f, 1f)
                                alpha = 1f - p
                                translationY = motionState.controlsOffsetY.toPx() - p * 12.dp.toPx()
                            },
                    ) {
                        PlayerInlineLyricsStrip(
                            trackId = state.trackUrl,
                            playbackProgress = playbackProgress,
                            isPlaying = state.isPlaying,
                            lyricsSyncOffset = state.lyricsSyncOffset,
                            visible = showInlineLyrics,
                            enabled = isInlineLyricsInteractive,
                            onOpenLyrics = { onAction(PlayerAction.Lyrics) },
                        )
                    }
                },
            )
        }
    }
}
