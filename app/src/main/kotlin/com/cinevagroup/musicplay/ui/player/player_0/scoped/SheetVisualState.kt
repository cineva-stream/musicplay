/*
 * MusicPlay (2026) | Original work by Cineva Group
 * https://github.com/cineva-stream/MusicPlay
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.player.player_0.scoped

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.cinevagroup.musicplay.constants.FloatingToolbarHeight
import com.cinevagroup.musicplay.ui.state.PlayerSheetState

internal data class SheetVisualState(
    val currentBottomPadding: Dp,
    val baseBottomPadding: Dp,
    /** Провайдер для фазы отрисовки: читать внутри graphicsLayer, чтобы избежать рекомпозиции. */
    val playerContentAreaHeightPxProvider: () -> Float,
    /** Провайдер для фазы компоновки: читать внутри .offset { }, чтобы избежать рекомпозиции. */
    val visualSheetTranslationYProvider: () -> Float,
    val overallSheetTopCornerRadiusProvider: () -> Dp,
    val playerContentActualBottomRadiusProvider: () -> Dp,
    /** Провайдеры для фазы отрисовки: читать внутри graphicsLayer. */
    val currentHorizontalPaddingStartPxProvider: () -> Float,
    val currentHorizontalPaddingEndPxProvider: () -> Float,
)

@Composable
internal fun rememberSheetVisualState(
    showPlayerContentArea: Boolean,
    collapsedStateHorizontalPadding: Dp,
    predictiveBackCollapseProgress: Float,
    currentSheetContentState: PlayerSheetState,
    playerContentExpansionFraction: Animatable<Float, AnimationVector1D>,
    containerHeight: Dp,
    currentSheetTranslationY: Animatable<Float, AnimationVector1D>,
    sheetCollapsedTargetY: Float,
    isPlaying: Boolean,
    hasCurrentSong: Boolean,
    collapsedMiniHeight: Dp = FloatingToolbarHeight,
    collapsedHorizontalPaddingEnd: Dp = collapsedStateHorizontalPadding,
    collapsedCornerRadius: Dp = collapsedMiniHeight / 2,
): SheetVisualState {
    val density = LocalDensity.current

    val baseBottomPadding = remember(containerHeight, sheetCollapsedTargetY, density, collapsedMiniHeight) {
        val targetYDp = with(density) { sheetCollapsedTargetY.toDp() }
        (containerHeight - collapsedMiniHeight - targetYDp).coerceAtLeast(0.dp)
    }

    val currentBottomPadding = 0.dp

    val miniHeightPx = remember(density, collapsedMiniHeight) { with(density) { collapsedMiniHeight.toPx() } }
    val containerHeightPx = remember(containerHeight, density) { with(density) { containerHeight.toPx() } }
    val predictiveBackCollapseProgressState = rememberUpdatedState(predictiveBackCollapseProgress)

    val visualSheetTranslationYProvider: () -> Float = remember(
        currentSheetTranslationY,
        sheetCollapsedTargetY,
    ) {
        {
            val progress = predictiveBackCollapseProgressState.value
            currentSheetTranslationY.value * (1f - progress) + (sheetCollapsedTargetY * progress)
        }
    }

    val playerContentAreaHeightPxProvider: () -> Float = remember(
        showPlayerContentArea,
        playerContentExpansionFraction,
        predictiveBackCollapseProgress,
        miniHeightPx,
        containerHeightPx,
        visualSheetTranslationYProvider,
        sheetCollapsedTargetY,
    ) {
        {
            if (showPlayerContentArea) {
                val effectiveFraction = playerContentExpansionFraction.value * (1f - predictiveBackCollapseProgressState.value)
                val safeFraction = effectiveFraction.coerceIn(0f, 1f)
                val translationY = visualSheetTranslationYProvider()

                if (translationY <= sheetCollapsedTargetY) {
                    val targetBottom = androidx.compose.ui.util.lerp(
                        sheetCollapsedTargetY + miniHeightPx,
                        containerHeightPx,
                        safeFraction,
                    )
                    (targetBottom - translationY).coerceAtLeast(0f)
                } else {
                    androidx.compose.ui.util.lerp(miniHeightPx, containerHeightPx, safeFraction)
                }
            } else {
                0f
            }
        }
    }

    val overallSheetTopCornerRadiusProvider: () -> Dp = remember(
        showPlayerContentArea,
        playerContentExpansionFraction,
        predictiveBackCollapseProgress,
        collapsedCornerRadius,
    ) {
        {
            val expandedTarget = 0.dp
            val effectiveFraction = playerContentExpansionFraction.value * (1f - predictiveBackCollapseProgressState.value)
            val safeFraction = effectiveFraction.coerceIn(0f, 1f)

            if (showPlayerContentArea) {
                lerp(collapsedCornerRadius, expandedTarget, safeFraction)
            } else {
                collapsedCornerRadius
            }
        }
    }

    val isPlayingState = rememberUpdatedState(isPlaying)
    val hasCurrentSongState = rememberUpdatedState(hasCurrentSong)

    val playerContentActualBottomRadiusProvider: () -> Dp = remember(
        showPlayerContentArea,
        playerContentExpansionFraction,
        predictiveBackCollapseProgress,
        collapsedCornerRadius,
    ) {
        {
            val expandedTarget = 0.dp
            val effectiveFraction = playerContentExpansionFraction.value * (1f - predictiveBackCollapseProgressState.value)
            val safeFraction = effectiveFraction.coerceIn(0f, 1f)

            if (showPlayerContentArea) {
                lerp(collapsedCornerRadius, expandedTarget, safeFraction)
            } else {
                if (!isPlayingState.value || !hasCurrentSongState.value) {
                    collapsedCornerRadius
                } else {
                    collapsedCornerRadius
                }
            }
        }
    }

    val collapsedStateHorizontalPaddingStartPx = remember(collapsedStateHorizontalPadding, density) {
        with(density) { collapsedStateHorizontalPadding.toPx() }
    }
    val collapsedStateHorizontalPaddingEndPx = remember(collapsedHorizontalPaddingEnd, density) {
        with(density) { collapsedHorizontalPaddingEnd.toPx() }
    }

    val currentHorizontalPaddingStartPxProvider: () -> Float = remember(
        showPlayerContentArea,
        collapsedStateHorizontalPaddingStartPx,
        playerContentExpansionFraction,
        predictiveBackCollapseProgress,
    ) {
        {
            if (showPlayerContentArea) {
                val effectiveFraction = playerContentExpansionFraction.value * (1f - predictiveBackCollapseProgressState.value)
                val safeFraction = effectiveFraction.coerceIn(0f, 1f)
                androidx.compose.ui.util.lerp(collapsedStateHorizontalPaddingStartPx, 0f, safeFraction)
            } else {
                collapsedStateHorizontalPaddingStartPx
            }
        }
    }

    val currentHorizontalPaddingEndPxProvider: () -> Float = remember(
        showPlayerContentArea,
        collapsedStateHorizontalPaddingEndPx,
        playerContentExpansionFraction,
        predictiveBackCollapseProgress,
    ) {
        {
            if (showPlayerContentArea) {
                val effectiveFraction = playerContentExpansionFraction.value * (1f - predictiveBackCollapseProgressState.value)
                val safeFraction = effectiveFraction.coerceIn(0f, 1f)
                androidx.compose.ui.util.lerp(collapsedStateHorizontalPaddingEndPx, 0f, safeFraction)
            } else {
                collapsedStateHorizontalPaddingEndPx
            }
        }
    }

    return SheetVisualState(
        currentBottomPadding = currentBottomPadding,
        baseBottomPadding = baseBottomPadding,
        playerContentAreaHeightPxProvider = playerContentAreaHeightPxProvider,
        visualSheetTranslationYProvider = visualSheetTranslationYProvider,
        overallSheetTopCornerRadiusProvider = overallSheetTopCornerRadiusProvider,
        playerContentActualBottomRadiusProvider = playerContentActualBottomRadiusProvider,
        currentHorizontalPaddingStartPxProvider = currentHorizontalPaddingStartPxProvider,
        currentHorizontalPaddingEndPxProvider = currentHorizontalPaddingEndPxProvider,
    )
}
