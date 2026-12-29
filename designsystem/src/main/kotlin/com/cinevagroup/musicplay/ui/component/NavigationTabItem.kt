/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.cinevagroup.musicplay.ui.screens.Screens
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.MusicPlayMotion
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayPixelActiveSurfaceColor
import com.cinevagroup.musicplay.ui.theme.musicPlayCombinedClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface

import com.cinevagroup.musicplay.constants.NavigationTabContentPaddingVertical
import com.cinevagroup.musicplay.constants.NavigationTabIconSize
import com.cinevagroup.musicplay.constants.NavigationTabLabelSize
import com.cinevagroup.musicplay.constants.NavigationTabLabelTopPadding
import com.cinevagroup.musicplay.constants.NavigationTabPressedScale
import com.cinevagroup.musicplay.constants.NavigationTabSelectorInitialScale
import com.cinevagroup.musicplay.constants.NavigationTabSelectorVisibleThreshold
import com.cinevagroup.musicplay.constants.NavigationTabSelectorAlpha
import com.cinevagroup.musicplay.constants.NavigationTabSlotPaddingHorizontal
import com.cinevagroup.musicplay.constants.NavigationTabSlotPaddingVertical

@Composable
internal fun RowScope.NavigationTabItem(
    screen: Screens,
    selected: Boolean,
    pureBlack: Boolean,
    onClick: () -> Unit,
    onDoubleClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    drawSelector: Boolean = false,
    isDragging: Boolean = false,
) {
    val selectionFactor by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = MusicPlayMotion.spatialStandardSpec(),
        label = "SelectionFactor",
    )

    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            NavBarColors.iconActive(pureBlack)
        } else {
            NavBarColors.iconInactive(pureBlack)
        },
        animationSpec = MusicPlayMotion.effectsShortSpec(),
        label = "ContentColor",
    )

    val tokens = LocalMusicPlayDesignTokens.current
    val tabShape = if (tokens.pixelCornersEnabled) {
        rememberMusicPlayCardShape(tokens = tokens)
    } else {
        CircleShape
    }

    Box(
        modifier = modifier
            .weight(1f)
            .fillMaxHeight()
            .padding(
                horizontal = NavigationTabSlotPaddingHorizontal,
                vertical = NavigationTabSlotPaddingVertical,
            )
            .musicPlayCombinedClickable(
                pressedScale = NavigationTabPressedScale,
                onClick = onClick,
                onDoubleClick = onDoubleClick,
            )
            .then(if (tokens.pixelCornersEnabled) Modifier else Modifier.clip(tabShape)),
        contentAlignment = Alignment.Center,
    ) {
        if (drawSelector && !isDragging && selectionFactor > NavigationTabSelectorVisibleThreshold) {
            if (tokens.pixelCornersEnabled) {
                val activeBg = rememberMusicPlayPixelActiveSurfaceColor()
                val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                    alpha = tokens.surfaceBorderAlpha.coerceIn(0f, 1f),
                )
                val outerRadiusDp = tokens.cornerRadiusDp.coerceAtMost(18f)
                val selectorRadiusDp = (outerRadiusDp - 4f).coerceAtLeast(tokens.pixelStepDp)
                val selectorHorizontalInsetDp = maxOf(tokens.borderWidthDp.dp + 1.dp, 2.dp)
                val extraVerticalInsetDp = maxOf(
                    (4.dp - NavigationTabSlotPaddingVertical).coerceAtLeast(0.dp),
                    (tokens.borderWidthDp.dp + 2.dp - NavigationTabSlotPaddingVertical).coerceAtLeast(0.dp),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal = selectorHorizontalInsetDp,
                            vertical = extraVerticalInsetDp,
                        )
                        .graphicsLayer {
                            val scale = lerp(NavigationTabSelectorInitialScale, 1.0f, selectionFactor)
                            scaleX = scale
                            scaleY = scale
                            alpha = selectionFactor
                        }
                        .musicPlayPixelSurface(
                            backgroundColor = activeBg,
                            borderColor = borderColor,
                            borderWidth = tokens.borderWidthDp.dp,
                            cornerRadiusDp = selectorRadiusDp,
                            tokens = tokens,
                        ),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val scale = lerp(NavigationTabSelectorInitialScale, 1.0f, selectionFactor)
                            scaleX = scale
                            scaleY = scale
                            alpha = selectionFactor
                        }
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = NavigationTabSelectorAlpha),
                            shape = tabShape,
                        ),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = NavigationTabContentPaddingVertical),
        ) {
            Icon(
                painter = painterResource(if (selected) screen.iconIdActive else screen.iconIdInactive),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(NavigationTabIconSize),
            )
            Text(
                text = stringResource(screen.titleId),
                color = contentColor,
                fontSize = NavigationTabLabelSize,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                modifier = Modifier.padding(top = NavigationTabLabelTopPadding),
            )
        }
    }
}