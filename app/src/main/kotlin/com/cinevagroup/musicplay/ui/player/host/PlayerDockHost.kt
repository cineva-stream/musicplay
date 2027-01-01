/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.player.host

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import com.cinevagroup.musicplay.constants.FloatingToolbarHeight
import com.cinevagroup.musicplay.ui.PlayerViewModel
import com.cinevagroup.musicplay.ui.component.glass.GlassState
import com.cinevagroup.musicplay.ui.player.player_0.CircleMiniPlayer
import com.cinevagroup.musicplay.ui.player.player_0.MiniPlayerContentInternal
import com.cinevagroup.musicplay.ui.screens.Screens
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.YdsInsets

@Composable
internal fun BoxScope.PlayerDockHost(
    playerViewModel: PlayerViewModel,
    playerExpansionAnimatable: Animatable<Float, AnimationVector1D>,
    isPlayerExpandedForZIndex: Boolean,
    bottomNavigationBarHeight: Dp,
    useRail: Boolean,
    modifier: Modifier = Modifier,
    isBarVisibleTarget: Boolean = bottomNavigationBarHeight > 0.dp,
    isNavExpanded: Boolean = true,
    onNavExpandedChange: (Boolean) -> Unit = {},
    pureBlack: Boolean = false,
    glassState: GlassState? = null,
    blurNavBar: Boolean = true,
    blurRadius: Float = SettingsDimensions.BlurRadiusDefault,
    navVisibleHeight: Dp = FloatingToolbarHeight,
    floatingToolbarBottomPadding: Dp = YdsInsets.floatingToolbarBottomPadding(),
    scrollVisibilityFactor: Float = 1f,
    @Suppress("UNUSED_PARAMETER") navSlideDistance: Dp = PlayerDockGeometry.navigationBarBottomOffset(
        floatingToolbarBottomPadding = floatingToolbarBottomPadding,
        navigationBarHeight = navVisibleHeight,
    ),
    @Suppress("UNUSED_PARAMETER") dropState: MiniPlayerDropState = rememberMiniPlayerDropState(
        navSlideDistance = navSlideDistance,
        scrollVisibilityFactor = scrollVisibilityFactor,
        bottomNavigationBarHeight = bottomNavigationBarHeight,
    ),
    navigationItems: List<Screens> = Screens.MainScreens,
    shouldShowHomeShuffleButton: Boolean = false,
    onShuffleClick: (() -> Unit)? = null,
    navController: NavHostController,
    navBackStackEntry: NavBackStackEntry? = null,
    handlePrimaryNavigationClick: (Screens, Boolean) -> Unit = { _, _ -> },
    onSearchItemDoubleClick: () -> Unit = {},
    onExpandPlayerSheet: () -> Unit = {},
) {
    if (useRail) return

    val playerState by playerViewModel.uiState.collectAsStateWithLifecycle()
    val isMiniPlayerActive by remember(playerViewModel) {
        playerViewModel.uiState
            .map { it.trackUrl.isNotEmpty() }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = false)

    LaunchedEffect(isMiniPlayerActive) {
        if (!isMiniPlayerActive) {
            onNavExpandedChange(true)
        }
    }

    val isPillVisible = isMiniPlayerActive

    PlayerDockContainer(
        modifier = modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = floatingToolbarBottomPadding)
            .zIndex(if (isPlayerExpandedForZIndex) 0f else 1f)
            .graphicsLayer {
                val f = playerExpansionAnimatable.value.coerceIn(0f, 1f)
                val dockReveal = ((0.30f - f) / 0.24f).coerceIn(0f, 1f)
                alpha = dockReveal
                translationY = (1f - dockReveal) * 10.dp.toPx()
            },
        isPillVisible = isPillVisible,
        isBarVisible = isBarVisibleTarget,
        isNavExpanded = isNavExpanded,
        barHeight = navVisibleHeight,
        scrollVisibilityFactor = scrollVisibilityFactor,
        miniPlayerSlot = { pillShape, pillExpandProgressProvider, expandedWidth ->
            val isExpandedMounted by remember(pillExpandProgressProvider) {
                derivedStateOf { pillExpandProgressProvider() > 0.01f }
            }
            val isCircleMounted by remember(pillExpandProgressProvider) {
                derivedStateOf { pillExpandProgressProvider() < 0.99f }
            }
            val isExpandedInteractive by remember(pillExpandProgressProvider) {
                derivedStateOf { pillExpandProgressProvider() >= 0.5f }
            }
            val containerColor = if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(pillShape)
                    .background(containerColor),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (isExpandedMounted) {
                    Box(
                        modifier = Modifier
                            .layout { measurable, constraints ->
                                val targetWidthPx = expandedWidth.roundToPx().coerceAtLeast(constraints.maxWidth)
                                val placeable = measurable.measure(
                                    constraints.copy(minWidth = targetWidthPx, maxWidth = targetWidthPx),
                                )
                                layout(constraints.maxWidth, placeable.height) {
                                    // Anchor to the left edge so miniplayer content reveals smoothly to the right.
                                    placeable.placeRelative(0, 0)
                                }
                            }
                            .height(navVisibleHeight)
                            .graphicsLayer {
                                val p = pillExpandProgressProvider().coerceIn(0f, 1f)
                                val reveal = FastOutSlowInEasing.transform(((p - 0.12f) / 0.76f).coerceIn(0f, 1f))
                                alpha = reveal
                                translationX = -(1f - reveal) * 14.dp.toPx()
                            },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        MiniPlayerContentInternal(
                            state = playerState,
                            expansionFractionProvider = { playerExpansionAnimatable.value },
                            playbackProgress = playerViewModel.playbackProgress,
                            onAction = { action ->
                                if (isExpandedInteractive) {
                                    playerViewModel.handleAction(action)
                                }
                            },
                            onMediaAreaClick = {
                                if (isExpandedInteractive) {
                                    onExpandPlayerSheet()
                                }
                            },
                            backgroundColor = containerColor,
                            isVisible = isPillVisible,
                        )
                    }
                }
                if (isCircleMounted) {
                    Box(
                        modifier = Modifier
                            .size(navVisibleHeight)
                            .graphicsLayer {
                                val p = pillExpandProgressProvider().coerceIn(0f, 1f)
                                val circleAlpha = (1f - (p / 0.40f)).coerceIn(0f, 1f)
                                alpha = circleAlpha
                                val s = lerp(1f, 0.88f, 1f - circleAlpha)
                                scaleX = s
                                scaleY = s
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        CircleMiniPlayer(
                            state = playerState,
                            playbackProgress = playerViewModel.playbackProgress,
                            pureBlack = pureBlack,
                            containerColor = Color.Transparent,
                            effectiveBackgroundColor = containerColor,
                            enabled = !isExpandedInteractive,
                            isVisible = isPillVisible,
                            onClick = {
                                onNavExpandedChange(false)
                            },
                        )
                    }
                }
            }
        },
        barSlot = { barShape, barExpandProgressProvider, expandedWidth ->
            NavigationToolbarBridge(
                barShape = barShape,
                navigationItems = navigationItems,
                pureBlack = pureBlack,
                glassState = glassState,
                blurNavBar = blurNavBar,
                blurRadius = blurRadius,
                isMiniPlayerActive = isMiniPlayerActive,
                playerExpansionAnimatable = playerExpansionAnimatable,
                bottomNavigationBarHeight = bottomNavigationBarHeight,
                navVisibleHeight = navVisibleHeight,
                scrollVisibilityFactor = scrollVisibilityFactor,
                floatingToolbarBottomPadding = floatingToolbarBottomPadding,
                shouldShowHomeShuffleButton = shouldShowHomeShuffleButton,
                onShuffleClick = onShuffleClick,
                navController = navController,
                navBackStackEntry = navBackStackEntry,
                handlePrimaryNavigationClick = handlePrimaryNavigationClick,
                onSearchItemDoubleClick = onSearchItemDoubleClick,
                expandProgressProvider = barExpandProgressProvider,
                expandedContentWidth = expandedWidth,
                onExpandClick = { onNavExpandedChange(true) },
                modifier = Modifier.fillMaxSize(),
            )
        },
    )
}
