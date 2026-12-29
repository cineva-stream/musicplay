/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.player.host

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import com.cinevagroup.musicplay.constants.FloatingToolbarHeight
import com.cinevagroup.musicplay.ui.PlayerViewModel
import com.cinevagroup.musicplay.ui.component.FloatingNavigationToolbar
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
    pureBlack: Boolean = false,
    glassState: GlassState? = null,
    blurNavBar: Boolean = true,
    blurRadius: Float = SettingsDimensions.BlurRadiusDefault,
    navVisibleHeight: Dp = FloatingToolbarHeight,
    floatingToolbarBottomPadding: Dp = YdsInsets.floatingToolbarBottomPadding(),
    scrollVisibilityFactor: Float = 1f,
    navSlideDistance: Dp = PlayerDockGeometry.navigationBarBottomOffset(
        floatingToolbarBottomPadding = floatingToolbarBottomPadding,
        navigationBarHeight = navVisibleHeight,
    ),
    dropState: MiniPlayerDropState = rememberMiniPlayerDropState(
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
) {
    if (useRail) return

    val coroutineScope = rememberCoroutineScope()

    val navigationSlideOffset = rememberNavigationSlideOffset(
        navSlideDistance = navSlideDistance,
        bottomNavigationBarHeight = bottomNavigationBarHeight,
        navVisibleHeight = navVisibleHeight,
        playerExpansionAnimatable = playerExpansionAnimatable,
    )

    val playerState by playerViewModel.uiState.collectAsStateWithLifecycle()
    val isMiniPlayerActive by remember(playerViewModel) {
        playerViewModel.uiState
            .map { it.trackUrl.isNotEmpty() }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = false)

    var isNavExpanded by remember { mutableStateOf(false) }
    var isMiniPlayerWide by remember { mutableStateOf(false) }

    val isHorizontalMode = isMiniPlayerActive && !isNavExpanded && !isMiniPlayerWide

    val expansionFraction = playerExpansionAnimatable.value
    val isFullyCollapsed = expansionFraction < 0.05f

    PlayerDockContainer(
        modifier = modifier
            .align(Alignment.BottomCenter)
            .zIndex(if (isPlayerExpandedForZIndex) 0f else 1f),
        isPillVisible = isMiniPlayerActive,
        isBarVisible = dropState.isDocked,
        isHorizontalDock = isHorizontalMode && isFullyCollapsed,
        barHeight = navSlideDistance,
        scrollVisibilityFactor = scrollVisibilityFactor,
        miniPlayerSlot = { _ ->
            if (isHorizontalMode && isFullyCollapsed) {
                CircleMiniPlayer(
                    state = playerState,
                    playbackProgress = playerViewModel.playbackProgress,
                    onClick = {
                        isMiniPlayerWide = true
                    },
                )
            } else {
                MiniPlayerContentInternal(
                    state = playerState,
                    expansionFractionProvider = { playerExpansionAnimatable.value },
                    playbackProgress = playerViewModel.playbackProgress,
                    onAction = playerViewModel::handleAction,
                    onMediaAreaClick = {
                        if (!isMiniPlayerWide) {
                            isMiniPlayerWide = true
                        } else {
                            coroutineScope.launch {
                                playerExpansionAnimatable.animateTo(1f)
                            }
                        }
                    },
                )
            }
        },
        barSlot = { barShape ->
            if (isHorizontalMode && isFullyCollapsed) {
                Box(
                    modifier = Modifier
                        .width(54.dp)
                        .height(navSlideDistance),
                ) {
                    FloatingNavigationToolbar(
                        items = navigationItems,
                        pureBlack = pureBlack,
                        capsuleShape = barShape,
                        glassState = glassState,
                        blurNavBar = blurNavBar,
                        blurRadius = blurRadius,
                        isCollapsedCircle = true,
                        onExpandClick = {
                            isNavExpanded = true
                        },
                        isSelected = { false },
                        onItemClick = { _, _ -> },
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(navSlideDistance)
                        .offset { navigationSlideOffset.value },
                ) {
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
                    )
                }
            }
        },
    )
}
