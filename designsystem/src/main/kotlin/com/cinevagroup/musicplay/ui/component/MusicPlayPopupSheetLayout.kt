// MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License

package com.cinevagroup.musicplay.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.LocalAnimationLevel
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlaySurfaceColor

@Composable
internal fun MusicPlayPopupSheetScrim(
    progressProvider: () -> Float,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val alpha = (MusicPlaySheetTokens.ScrimMaxAlpha * progressProvider()).coerceIn(0f, 1f)
                if (alpha > 0f) {
                    drawRect(Color.Black.copy(alpha = alpha))
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
    )
}

@Composable
internal fun MusicPlayPopupSheetCard(
    containerColor: Color,
    contentColor: Color,
    showDragHandle: Boolean,
    isFront: Boolean,
    effectiveClosing: Boolean,
    depthAbove: Int,
    onCoveredStripTap: (() -> Unit)?,
    abovePresenceProvider: () -> Float,
    aboveHeightProvider: () -> Float,
    effectiveDepthAboveProvider: () -> Float,
    onFrameHeightChanged: ((Float) -> Unit)?,
    nestedScrollConnection: NestedScrollConnection,
    sheetDraggableState: DraggableState,
    onDragStarted: () -> Unit,
    onDragStopped: (Float) -> Unit,
    offsetAnimatable: Animatable<Float, AnimationVector1D>,
    dragOffsetFraction: MutableFloatState,
    isDragActive: MutableState<Boolean>,
    sheetHeightPx: MutableFloatState,
    extraClearancePx: Float,
    peekPx: Float,
    statusBarInsets: WindowInsets,
    navigationBarInsets: WindowInsets,
    imeInsets: WindowInsets,
    isUserDragging: MutableState<Boolean>,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val baseMusicPlayColors = LocalMusicPlayColors.current
        val resolvedContainerColor = if (containerColor.isSpecified) {
            containerColor
        } else {
            baseMusicPlayColors.sheetBackground
        }
        val resolvedContentColor = if (contentColor.isSpecified) {
            contentColor
        } else {
            baseMusicPlayColors.textPrimary
        }
        val sheetMusicPlayColors = remember(baseMusicPlayColors) {
            baseMusicPlayColors.copy(
                glassBackground = baseMusicPlayColors.sheetSurfaceElevated,
                cardBackgroundOpaque = baseMusicPlayColors.sheetSurfaceElevated,
            )
        }
        val tokens = LocalMusicPlayDesignTokens.current
        val scaledRadius = (tokens.cornerRadiusDp * (SettingsDimensions.BottomSheetCornerRadius.value / 16f)).coerceAtMost(32f).dp
        val sheetShape = remember(scaledRadius, tokens.pixelCornersEnabled) {
            if (tokens.pixelCornersEnabled) {
                RectangleShape
            } else {
                RoundedCornerShape(scaledRadius)
            }
        }
        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        val topGlowAlpha = if (isDark) 0.14f else 0.09f
        val primaryGlowColor = MaterialTheme.colorScheme.primary

        val sheetModifier = sheetCardModifier(
            statusBarInsets = statusBarInsets,
            navigationBarInsets = navigationBarInsets,
            imeInsets = imeInsets,
            sheetHeightPx = sheetHeightPx,
            extraClearancePx = extraClearancePx,
            peekPx = peekPx,
            offsetAnimatable = offsetAnimatable,
            dragOffsetFraction = dragOffsetFraction,
            isDragActive = isDragActive,
            abovePresenceProvider = abovePresenceProvider,
            aboveHeightProvider = aboveHeightProvider,
            effectiveDepthAboveProvider = effectiveDepthAboveProvider,
            onFrameHeightChanged = onFrameHeightChanged,
            isFront = isFront,
            isInteractive = isFront && !effectiveClosing,
            nestedScrollConnection = nestedScrollConnection,
            sheetDraggableState = sheetDraggableState,
            onDragStarted = onDragStarted,
            onDragStopped = onDragStopped,
            containerColor = resolvedContainerColor,
            sheetShape = sheetShape,
            primaryGlowColor = primaryGlowColor,
            topGlowAlpha = topGlowAlpha,
        )

        Box(modifier = sheetModifier) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .sheetBottomInsetLayout(navigationBarInsets, imeInsets)
                    .padding(
                        start = MusicPlaySheetTokens.ContentHorizontalPadding,
                        end = MusicPlaySheetTokens.ContentHorizontalPadding,
                        top = MusicPlaySheetTokens.ContentTopPadding,
                        bottom = MusicPlaySheetTokens.ContentBottomPadding,
                    ),
            ) {
                if (showDragHandle) {
                    SheetDragHandle(
                        color = baseMusicPlayColors.textSecondary.copy(alpha = 0.55f),
                        animationLevel = LocalAnimationLevel.current,
                        isUserDragging = isUserDragging,
                        offsetAnimatable = offsetAnimatable,
                        dragOffsetFraction = dragOffsetFraction,
                        isDragActive = isDragActive,
                        sheetHeightPx = sheetHeightPx,
                        extraClearancePx = extraClearancePx,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                }
                CompositionLocalProvider(
                    LocalMusicPlayColors provides sheetMusicPlayColors,
                    LocalContentColor provides resolvedContentColor,
                    LocalMusicPlaySurfaceColor provides resolvedContainerColor,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        content = content,
                    )
                }
            }

            if (!isFront && !effectiveClosing) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                )
            }

            if (depthAbove > 0 && onCoveredStripTap != null) {
                // The exposed tab dismisses the front sheet, not this one.
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(MusicPlaySheetTokens.StackPeekHeight)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onCoveredStripTap,
                        ),
                )
            }
        }
    }
}

// Bottom inset reserve inside the card, read in the layout phase only so
// IME frames relayout without recomposing the content.
internal fun Modifier.sheetBottomInsetLayout(
    navigationBarInsets: WindowInsets,
    imeInsets: WindowInsets,
): Modifier = layout { measurable, constraints ->
    val bottomInsetPx = navigationBarInsets.getBottom(this) + imeInsets.getBottom(this)
    if (constraints.maxHeight == Constraints.Infinity) {
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height + bottomInsetPx) {
            placeable.placeRelative(0, 0)
        }
    } else {
        val contentMaxHeightPx = (constraints.maxHeight - bottomInsetPx).coerceAtLeast(0)
        val placeable = measurable.measure(
            constraints.copy(
                minHeight = minOf(constraints.minHeight, contentMaxHeightPx),
                maxHeight = contentMaxHeightPx,
            ),
        )
        layout(placeable.width, placeable.height + bottomInsetPx) {
            placeable.placeRelative(0, 0)
        }
    }
}
