/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.player.host

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.cinevagroup.musicplay.LocalAnimationsDisabled
import com.cinevagroup.musicplay.constants.NavigationBarAnimationSpec
import com.cinevagroup.musicplay.constants.NavigationBarHeight
import com.cinevagroup.musicplay.constants.NavigationBarMaxWidth
import com.cinevagroup.musicplay.ui.theme.TestThemeWrapper
import com.cinevagroup.musicplay.ui.theme.ThemePreviews
import kotlin.math.roundToInt

object PlayerDockDefaults {
    val MaxWidth: Dp = NavigationBarMaxWidth
    val HorizontalPadding: Dp = 16.dp
    val SlotGap: Dp = 8.dp
    val SoloCornerRadius: Dp = 28.dp
    val DockedCornerRadius: Dp = 28.dp
}

private val DockMorphSpring = spring<Float>(
    dampingRatio = 0.84f,
    stiffness = 300f,
)

@Composable
fun PlayerDockContainer(
    modifier: Modifier = Modifier,
    isPillVisible: Boolean = false,
    isBarVisible: Boolean = true,
    isNavExpanded: Boolean = true,
    barHeight: Dp = NavigationBarHeight,
    @Suppress("UNUSED_PARAMETER") scrollVisibilityFactor: Float = 1f,
    miniPlayerSlot: @Composable (
        pillShape: RoundedCornerShape,
        expandProgressProvider: () -> Float,
        expandedWidth: Dp,
    ) -> Unit = { _, _, _ -> },
    barSlot: @Composable (
        barShape: RoundedCornerShape,
        expandProgressProvider: () -> Float,
        expandedWidth: Dp,
    ) -> Unit = { _, _, _ -> },
) {
    val animationsDisabled = LocalAnimationsDisabled.current
    val morphSpec = if (animationsDisabled) snap() else DockMorphSpring

    val pillVisState = animateFloatAsState(
        targetValue = if (isPillVisible) 1f else 0f,
        animationSpec = morphSpec,
        label = "DockPillVisibility",
    )
    val barVisState = animateFloatAsState(
        targetValue = if (isBarVisible) 1f else 0f,
        animationSpec = morphSpec,
        label = "DockBarVisibility",
    )
    val navExpandState = animateFloatAsState(
        targetValue = if (isNavExpanded) 1f else 0f,
        animationSpec = morphSpec,
        label = "DockNavExpand",
    )

    val junctionRadius by animateDpAsState(
        targetValue = if (isPillVisible && isBarVisible) {
            PlayerDockDefaults.DockedCornerRadius
        } else {
            PlayerDockDefaults.SoloCornerRadius
        },
        animationSpec = if (animationsDisabled) snap() else NavigationBarAnimationSpec,
        label = "DockJunctionRadius",
    )

    val pillShape = remember(junctionRadius) {
        RoundedCornerShape(junctionRadius)
    }

    val barShape = remember(junctionRadius) {
        RoundedCornerShape(junctionRadius)
    }

    val isPillMounted by remember(isPillVisible, pillVisState) {
        derivedStateOf { isPillVisible || pillVisState.value > 0.01f }
    }
    val isBarMounted by remember(isBarVisible, barVisState) {
        derivedStateOf { isBarVisible || barVisState.value > 0.01f }
    }

    val pillExpandProgressProvider: () -> Float = remember(navExpandState, barVisState) {
        { lerp(1f, 1f - navExpandState.value, barVisState.value).coerceIn(0f, 1f) }
    }
    val barExpandProgressProvider: () -> Float = remember(navExpandState, pillVisState) {
        { lerp(1f, navExpandState.value, pillVisState.value).coerceIn(0f, 1f) }
    }

    if (!isPillMounted && !isBarMounted) return

    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .widthIn(max = PlayerDockDefaults.MaxWidth)
            .fillMaxWidth()
            .padding(horizontal = PlayerDockDefaults.HorizontalPadding)
            .height(barHeight),
    ) {
        val totalWidth = maxWidth
        val gap = PlayerDockDefaults.SlotGap
        val splitSpace = (totalWidth - gap).coerceAtLeast(barHeight * 2)
        val splitExpandedWidth = (splitSpace - barHeight).coerceAtLeast(barHeight)

        val pillExpandedWidth = if (isBarVisible) splitExpandedWidth else totalWidth
        val barExpandedWidth = if (isPillVisible) splitExpandedWidth else totalWidth

        val totalWidthPx = with(density) { totalWidth.toPx() }
        val barHeightPx = with(density) { barHeight.toPx() }
        val splitSpacePx = with(density) { splitSpace.toPx() }
        val splitExpandedPx = with(density) { splitExpandedWidth.toPx() }
        val targetHeightPx = barHeightPx.roundToInt().coerceAtLeast(0)

        if (isPillMounted) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .layout { measurable, constraints ->
                        val pillVis = pillVisState.value.coerceIn(0f, 1f)
                        val barVis = barVisState.value.coerceIn(0f, 1f)
                        val navExpand = navExpandState.value.coerceIn(0f, 1f)

                        val pillSplitPx = lerp(splitExpandedPx, barHeightPx, navExpand)
                        val widthPx = (lerp(totalWidthPx, pillSplitPx, barVis) * pillVis)
                            .roundToInt()
                            .coerceIn(0, constraints.maxWidth)
                        if (widthPx <= 1 || targetHeightPx <= 0) {
                            return@layout layout(0, 0) {}
                        }
                        val placeable = measurable.measure(
                            constraints.copy(
                                minWidth = widthPx,
                                maxWidth = widthPx,
                                minHeight = targetHeightPx,
                                maxHeight = targetHeightPx,
                            ),
                        )
                        // Pinned to the left edge so miniplayer expands smoothly to the right.
                        layout(widthPx, targetHeightPx) {
                            placeable.placeRelative(0, 0)
                        }
                    }
                    .graphicsLayer {
                        val pillVis = pillVisState.value.coerceIn(0f, 1f)
                        alpha = (pillVis * 1.4f).coerceIn(0f, 1f)
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                miniPlayerSlot(pillShape, pillExpandProgressProvider, pillExpandedWidth)
            }
        }

        if (isBarMounted) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .layout { measurable, constraints ->
                        val pillVis = pillVisState.value.coerceIn(0f, 1f)
                        val barVis = barVisState.value.coerceIn(0f, 1f)
                        val navExpand = navExpandState.value.coerceIn(0f, 1f)

                        val pillSplitPx = lerp(splitExpandedPx, barHeightPx, navExpand)
                        val barSplitPx = (splitSpacePx - pillSplitPx).coerceAtLeast(0f)
                        val widthPx = (lerp(totalWidthPx, barSplitPx, pillVis) * barVis)
                            .roundToInt()
                            .coerceIn(0, constraints.maxWidth)
                        if (widthPx <= 1 || targetHeightPx <= 0) {
                            return@layout layout(0, 0) {}
                        }
                        val placeable = measurable.measure(
                            constraints.copy(
                                minWidth = widthPx,
                                maxWidth = widthPx,
                                minHeight = targetHeightPx,
                                maxHeight = targetHeightPx,
                            ),
                        )
                        // Pinned to the right edge so bottom nav expands smoothly to the left.
                        layout(widthPx, targetHeightPx) {
                            placeable.placeRelative(0, 0)
                        }
                    }
                    .graphicsLayer {
                        val barVis = barVisState.value.coerceIn(0f, 1f)
                        alpha = (barVis * 1.4f).coerceIn(0f, 1f)
                    },
                contentAlignment = Alignment.CenterEnd,
            ) {
                barSlot(barShape, barExpandProgressProvider, barExpandedWidth)
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PlayerDockContainerPreview() {
    TestThemeWrapper {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            PlayerDockContainer(
                isPillVisible = true,
                isBarVisible = true,
                isNavExpanded = true,
                miniPlayerSlot = { pillShape, _, _ ->
                    Box(
                        modifier = Modifier
                            .height(56.dp)
                            .fillMaxWidth()
                            .clip(pillShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = "Mini")
                    }
                },
                barSlot = { barShape, _, _ ->
                    Box(
                        modifier = Modifier
                            .height(56.dp)
                            .fillMaxWidth()
                            .clip(barShape)
                            .background(MaterialTheme.colorScheme.surfaceContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = "Nav Slot")
                    }
                },
            )
        }
    }
}
