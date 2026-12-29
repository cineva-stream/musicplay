/* MusicPlay (2026) | Original work by Cineva Group | GPL-3.0 License */

package com.cinevagroup.musicplay.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.LocalAnimationsDisabled
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.TestThemeWrapper
import com.cinevagroup.musicplay.ui.theme.ThemePreviews
import com.cinevagroup.musicplay.ui.theme.MusicPlayMotion
import com.cinevagroup.musicplay.ui.theme.computePixelBoxGeometry
import com.cinevagroup.musicplay.ui.theme.drawPixelFill
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayPixelActiveSurfaceColor
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface

@Composable
fun <T> MusicPlaySegmentedControl(
    items: List<T>,
    selectedItem: T,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    icon: (@Composable (T, Boolean) -> Unit)? = null,
) {
    if (items.isEmpty()) return

    val animationsDisabled = LocalAnimationsDisabled.current
    val haptics = LocalHapticFeedback.current
    val colors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val colorScheme = MaterialTheme.colorScheme
    val pillShape = RoundedCornerShape(50)
    val outerCornerRadiusDp = tokens.cornerRadiusDp.coerceAtMost(18f)
    val indicatorCornerRadiusDp = (outerCornerRadiusDp - 4f).coerceAtLeast(tokens.pixelStepDp)
    val activePixelSurfaceColor = rememberMusicPlayPixelActiveSurfaceColor()
    val selectedIndex = items.indexOf(selectedItem).coerceAtLeast(0)
    val indicatorPosition by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = if (animationsDisabled) snap() else MusicPlayMotion.liquidTabSpec(),
        label = "MusicPlaySegmentedIndicator",
    )

    Box(
        modifier =
            modifier
                .height(SettingsDimensions.MusicPlaySegmentedControlHeight)
                .then(
                    if (tokens.pixelCornersEnabled) {
                        Modifier.musicPlayPixelSurface(
                            backgroundColor = colorScheme.surfaceContainerHigh,
                            borderColor = colorScheme.outlineVariant.copy(
                                alpha = tokens.surfaceBorderAlpha.coerceIn(0f, 1f),
                            ),
                            borderWidth = tokens.borderWidthDp.dp,
                            cornerRadiusDp = outerCornerRadiusDp,
                            tokens = tokens,
                        )
                    } else {
                        Modifier.musicPlayGlassCard(
                            shape = pillShape,
                            backgroundColor = colors.glassBackground,
                            borderColor = colors.glassBorder,
                        )
                    },
                )
                .padding(SettingsDimensions.MusicPlaySegmentedControlPadding)
                .drawBehind {
                    val segmentWidth = size.width / items.size
                    val indicatorLeft = indicatorPosition * segmentWidth
                    if (tokens.pixelCornersEnabled) {
                        val geometry = computePixelBoxGeometry(
                            size = Size(segmentWidth, size.height),
                            density = this,
                            layoutDirection = layoutDirection,
                            stepDp = tokens.pixelStepDp,
                            topStartDp = indicatorCornerRadiusDp,
                            topEndDp = indicatorCornerRadiusDp,
                            bottomEndDp = indicatorCornerRadiusDp,
                            bottomStartDp = indicatorCornerRadiusDp,
                        )
                        if (geometry != null) {
                            translate(left = indicatorLeft, top = 0f) {
                                drawPixelFill(geometry, activePixelSurfaceColor)
                            }
                        }
                    } else {
                        drawRoundRect(
                            color = colorScheme.primary,
                            topLeft = Offset(indicatorLeft, 0f),
                            size = Size(segmentWidth, size.height),
                            cornerRadius = CornerRadius(size.height / 2f),
                        )
                    }
                },
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val selected = item == selectedItem
                val targetContentColor = when {
                    selected && tokens.pixelCornersEnabled -> colorScheme.onPrimaryContainer
                    selected -> colorScheme.onPrimary
                    else -> colorScheme.onSurfaceVariant
                }
                val contentColor by animateColorAsState(
                    targetValue = targetContentColor,
                    animationSpec = if (animationsDisabled) snap() else MusicPlayMotion.liquidTabSpec(),
                    label = "MusicPlaySegmentedContent",
                )
                Row(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .musicPlayClickable(
                                onClick = {
                                    if (!selected) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelect(item)
                                    }
                                },
                            )
                            .then(if (tokens.pixelCornersEnabled) Modifier else Modifier.clip(pillShape))
                            .semantics {
                                role = Role.Tab
                                this.selected = selected
                            }
                            .padding(horizontal = SettingsDimensions.MusicPlayChipPaddingH),
                    horizontalArrangement =
                        Arrangement.spacedBy(
                            SettingsDimensions.MusicPlayChipIconSpacing,
                            Alignment.CenterHorizontally,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (icon != null) {
                        CompositionLocalProvider(LocalContentColor provides contentColor) {
                            icon(item, selected)
                        }
                    }
                    Text(
                        text = label(item),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun MusicPlaySegmentedControlPreview() {
    TestThemeWrapper {
        MusicPlaySegmentedControl(
            items = listOf("Explore", "Suggestions"),
            selectedItem = "Explore",
            onSelect = {},
            label = { it },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SettingsDimensions.ScreenHorizontalPadding),
        )
    }
}
