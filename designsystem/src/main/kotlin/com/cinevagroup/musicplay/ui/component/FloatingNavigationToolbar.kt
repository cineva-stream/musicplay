/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.cinevagroup.musicplay.constants.NavigationBarCornerRadius
import com.cinevagroup.musicplay.constants.NavigationBarHeight
import com.cinevagroup.musicplay.constants.NavigationBarHideMinScale
import com.cinevagroup.musicplay.constants.NavigationBarHideOffsetY
import com.cinevagroup.musicplay.constants.NavigationBarInnerPaddingHorizontal
import com.cinevagroup.musicplay.constants.NavigationBarOverflowPaddingHorizontal
import com.cinevagroup.musicplay.ui.component.glass.FrostedChromeGlass
import com.cinevagroup.musicplay.ui.component.glass.GlassState
import com.cinevagroup.musicplay.ui.component.glass.drawChromeOutline
import com.cinevagroup.musicplay.ui.haptics.LocalMusicPlayHaptics
import com.cinevagroup.musicplay.ui.screens.Screens
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.MusicPlayMotion
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface

internal const val ChromeGlassTintAlpha = 0.48f

internal object NavBarColors {
    @Composable
    fun container(pureBlack: Boolean) = if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainer

    @Composable
    fun iconActive(pureBlack: Boolean) = if (pureBlack) Color.White else MaterialTheme.colorScheme.primary

    @Composable
    fun iconInactive(pureBlack: Boolean) = if (pureBlack) Color.White.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
fun FloatingNavigationToolbar(
    items: List<Screens>,
    pureBlack: Boolean,
    modifier: Modifier = Modifier,
    capsuleShape: Shape = rememberMusicPlayCardShape(
        tokens = LocalMusicPlayDesignTokens.current,
        radiusOverrideDp = (LocalMusicPlayDesignTokens.current.cornerRadiusDp * (NavigationBarCornerRadius.value / 16f)).coerceAtMost(32f),
    ),
    glassState: GlassState? = null,
    @Suppress("UNUSED_PARAMETER") blurRadius: Float = SettingsDimensions.BlurRadiusDefault,
    showBorder: Boolean = true,
    blurEnabled: Boolean = true,
    blurNavBar: Boolean = true,
    visibilityFactor: Float = 1f,
    isObscured: Boolean = false,
    onShuffleClick: (() -> Unit)? = null,
    shuffleIconRes: Int? = null,
    shuffleContentDescription: String = "",
    onMusicRecognitionClick: (() -> Unit)? = null,
    musicRecognitionContentDescription: String = "",
    onMusicTogetherClick: (() -> Unit)? = null,
    isCollapsedCircle: Boolean = false,
    expandProgressProvider: (() -> Float)? = null,
    expandedContentWidth: Dp? = null,
    onExpandClick: () -> Unit = {},
    isSelected: (Screens) -> Boolean,
    onItemClick: (Screens, Boolean) -> Unit,
    onSearchItemDoubleClick: (() -> Unit)? = null,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val hasOverflow = false
    val containerColor = NavBarColors.container(pureBlack)
    val fallbackContainerColor = if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh
    val effectiveTintAlpha = if (tokens.bgEffectAlpha != 0.12f) {
        (ChromeGlassTintAlpha * (tokens.bgEffectAlpha / 0.12f)).coerceIn(0f, 0.95f)
    } else {
        ChromeGlassTintAlpha
    }
    val chromeOutlineAlpha = (tokens.surfaceBorderAlpha / 0.22f).coerceIn(0f, 1f)
    val pixelOuterRadiusDp = tokens.cornerRadiusDp.coerceAtMost(18f)
    val effectiveExpandProgress = remember(expandProgressProvider, isCollapsedCircle) {
        expandProgressProvider ?: { if (isCollapsedCircle) 0f else 1f }
    }
    val isExpandedMounted by remember(effectiveExpandProgress) {
        derivedStateOf { effectiveExpandProgress() > 0.01f }
    }
    val isCollapsedMounted by remember(effectiveExpandProgress) {
        derivedStateOf { effectiveExpandProgress() < 0.99f }
    }
    val isExpandedInteractive by remember(effectiveExpandProgress) {
        derivedStateOf { effectiveExpandProgress() >= 0.5f }
    }
    val isEffectivelyCircle by remember(effectiveExpandProgress, isCollapsedCircle) {
        derivedStateOf { isCollapsedCircle || effectiveExpandProgress() <= 0.02f }
    }
    val effectiveCapsuleShape = if (isEffectivelyCircle) {
        androidx.compose.foundation.shape.CircleShape
    } else if (tokens.pixelCornersEnabled) {
        rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = pixelOuterRadiusDp)
    } else {
        capsuleShape
    }

    val isGlassActive = glassState != null && blurNavBar && blurEnabled && !tokens.pixelCornersEnabled

    val shadowPaint = rememberNavigationShadowPaint()

    val animatedVisibilityFactor by animateFloatAsState(
        targetValue = visibilityFactor.coerceIn(0f, 1f),
        animationSpec = MusicPlayMotion.spatialStandardSpec(),
        label = "FloatingToolbarVisibility",
    )

    if (animatedVisibilityFactor <= 0.01f) return

    val haptics = LocalMusicPlayHaptics.current
    val accentColor = NavBarColors.iconActive(pureBlack)

    val gestureState = rememberNavigationBarGestureState(
        items = items,
        isSelected = isSelected,
        onItemClick = onItemClick,
    )

    val selectedIndex = items.indexOfFirst { isSelected(it) }

    androidx.compose.runtime.LaunchedEffect(
        selectedIndex,
        gestureState.selectorState.rowWidthPx,
        gestureState.isDragging,
    ) {
        if (
            selectedIndex >= 0 &&
            !gestureState.isDragging &&
            gestureState.selectorState.tabWidthPx > 0f
        ) {
            gestureState.selectorState.syncToTab(selectedIndex)
        }
    }

    Box(
        modifier = modifier
            .then(if (isObscured) Modifier.clearAndSetSemantics {} else Modifier)
            .graphicsLayer {
                val hideOffsetY = NavigationBarHideOffsetY.toPx() * (1f - animatedVisibilityFactor)
                translationY = hideOffsetY + gestureState.barTranslationYAnimatable.value
                translationX = gestureState.barTranslationXAnimatable.value

                val baseScale = lerp(NavigationBarHideMinScale, 1.0f, animatedVisibilityFactor)
                val scale = baseScale * gestureState.barScaleAnimatable.value
                scaleX = scale
                scaleY = scale
                alpha = animatedVisibilityFactor
            }
            .then(if (isCollapsedCircle) Modifier.size(NavigationBarHeight) else Modifier.fillMaxWidth().height(NavigationBarHeight))
            .then(
                if (tokens.hardShadowEnabled) {
                    Modifier.musicPlayHardShadow(shape = effectiveCapsuleShape, enabled = true)
                } else {
                    Modifier.navigationShapeShadow(effectiveCapsuleShape, shadowPaint)
                },
            )
            .then(
                if (tokens.pixelCornersEnabled) {
                    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                    val pixelBorderColor = if (showBorder) {
                        MaterialTheme.colorScheme.outlineVariant.copy(
                            alpha = tokens.surfaceBorderAlpha.coerceIn(0f, 1f),
                        )
                    } else {
                        Color.Unspecified
                    }
                    Modifier.musicPlayPixelSurface(
                        backgroundColor = fallbackContainerColor,
                        borderColor = pixelBorderColor,
                        borderWidth = tokens.borderWidthDp.dp,
                        cornerRadiusDp = pixelOuterRadiusDp,
                        topHighlightColor = Color.White.copy(alpha = if (isDark) 0.10f else 0.22f),
                        tokens = tokens,
                    )
                } else {
                    Modifier
                        .clip(effectiveCapsuleShape)
                        .then(
                            if (isGlassActive) {
                                Modifier
                            } else {
                                Modifier.background(fallbackContainerColor)
                            },
                        )
                        .then(
                            if (showBorder && tokens.borderWidthDp > 0f && tokens.surfaceBorderAlpha > 0f) {
                                Modifier.drawWithCache {
                                    val cornerRadiusPx = when (val outline = effectiveCapsuleShape.createOutline(size, layoutDirection, this)) {
                                        is Outline.Rounded -> outline.roundRect.topLeftCornerRadius.x
                                        else -> if (isCollapsedCircle) size.minDimension / 2f else NavigationBarCornerRadius.toPx()
                                    }
                                    onDrawWithContent {
                                        drawContent()
                                        drawChromeOutline(
                                            topLeft = Offset.Zero,
                                            size = size,
                                            cornerRadius = cornerRadiusPx,
                                            alpha = chromeOutlineAlpha,
                                        )
                                    }
                                }
                            } else {
                                Modifier
                            },
                        )
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isGlassActive && !isObscured) {
            FrostedChromeGlass(
                state = glassState,
                pureBlack = pureBlack,
                tintColor = containerColor,
                tintAlpha = effectiveTintAlpha,
                foundationColor = containerColor,
                modifier = Modifier.matchParentSize(),
            )
        }
        if (isExpandedMounted) {
            val contentLayoutModifier = if (expandedContentWidth != null) {
                Modifier.layout { measurable, constraints ->
                    val targetWidthPx = expandedContentWidth.roundToPx().coerceAtLeast(constraints.maxWidth)
                    val placeable = measurable.measure(
                        constraints.copy(minWidth = targetWidthPx, maxWidth = targetWidthPx),
                    )
                    layout(constraints.maxWidth, placeable.height) {
                        // Anchor icons to the right edge so the capsule sweeps smoothly open to the left.
                        placeable.placeRelative(constraints.maxWidth - targetWidthPx, 0)
                    }
                }
            } else {
                Modifier.fillMaxSize()
            }
            Box(
                modifier = contentLayoutModifier
                    .height(NavigationBarHeight)
                    .graphicsLayer {
                        val p = effectiveExpandProgress().coerceIn(0f, 1f)
                        val reveal = FastOutSlowInEasing.transform(((p - 0.10f) / 0.78f).coerceIn(0f, 1f))
                        alpha = reveal
                        translationX = (1f - reveal) * 14.dp.toPx()
                    }
                    .padding(horizontal = NavigationBarInnerPaddingHorizontal),
                contentAlignment = Alignment.CenterStart,
            ) {
                NavigationDragSelectorOverlay(
                    selectorState = gestureState.selectorState,
                    accentColor = accentColor,
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (isExpandedInteractive) {
                                Modifier.navigationTabDragGestures(gestureState)
                            } else {
                                Modifier
                            },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEach { screen ->
                        val selected = isSelected(screen)
                        NavigationTabItem(
                            screen = screen,
                            selected = selected,
                            pureBlack = pureBlack,
                            drawSelector = false,
                            isDragging = gestureState.isDragging,
                            onClick = {
                                if (!isExpandedInteractive) return@NavigationTabItem
                                if (!selected) {
                                    haptics.segmentTick()
                                }
                                gestureState.selectorState.onTabTap(screen, selected)
                            },
                            onDoubleClick = remember(screen, onSearchItemDoubleClick, isExpandedInteractive) {
                                if (screen == Screens.Search && isExpandedInteractive) onSearchItemDoubleClick else null
                            },
                        )
                    }

                    if (hasOverflow) {
                        Box(
                            modifier = Modifier
                                .padding(
                                    start = NavigationBarOverflowPaddingHorizontal,
                                    end = NavigationBarOverflowPaddingHorizontal,
                                )
                                .wrapContentSize(),
                        ) {
                            ToolbarOverflowMenu(
                                pureBlack = pureBlack,
                                onShuffleClick = onShuffleClick,
                                shuffleIconRes = shuffleIconRes,
                                shuffleContentDescription = shuffleContentDescription,
                                onMusicRecognitionClick = onMusicRecognitionClick,
                                musicRecognitionContentDescription = musicRecognitionContentDescription,
                                onMusicTogetherClick = onMusicTogetherClick,
                            )
                        }
                    }
                }
            }
        }
        if (isCollapsedMounted) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = effectiveExpandProgress().coerceIn(0f, 1f)
                        val collapseAlpha = (1f - (p / 0.36f)).coerceIn(0f, 1f)
                        alpha = collapseAlpha
                        val s = lerp(1f, 0.72f, 1f - collapseAlpha)
                        scaleX = s
                        scaleY = s
                    }
                    .then(
                        if (!isExpandedInteractive) {
                            Modifier.clickable(onClick = {
                                haptics.click()
                                onExpandClick()
                            })
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(com.cinevagroup.musicplay.designsystem.R.drawable.ic_arrow_right),
                    contentDescription = "Expand Navigation",
                    tint = accentColor,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer { rotationZ = 180f },
                )
            }
        }
    }
}