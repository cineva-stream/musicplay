/* MusicPlay (2026) | Original work by Cineva Group | GPL-3.0 License */

package com.cinevagroup.musicplay.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalDisableAnimations
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlaySurfaceColor
import com.cinevagroup.musicplay.ui.theme.TestThemeWrapper
import com.cinevagroup.musicplay.ui.theme.ThemePreviews
import com.cinevagroup.musicplay.ui.theme.MusicPlayMotion
import com.cinevagroup.musicplay.ui.theme.drawMusicPlayPixelDynamicBorder
import com.cinevagroup.musicplay.ui.theme.drawMusicPlayPixelDynamicFill
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.yumaToggleable

private object GooSwitchDefaults {
    const val TRAIL_DAMPING = 0.48f
    const val TRAIL_STIFFNESS = 175f
    const val TRAIL_SHRINK_FACTOR = 0.12f
    const val MIN_BRIDGE_DISTANCE_PX = 0.5f
    const val BRIDGE_PINCH_RATIO = 0.30f
    const val BRIDGE_PINCH_SPAN_MULTIPLIER = 2.4f
    const val THUMB_GLOW_ALPHA = 0.35f
    const val GLOW_VISIBILITY_THRESHOLD = 0.01f
    val UncheckedThumbColor = Color.White
    val UncheckedDotBaseColor = Color.Black
}

@Composable
fun MusicPlayGooSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedTrackColor: Color = MaterialTheme.colorScheme.primary,
    checkedThumbColor: Color = Color.White,
) {
    val disableAnimations = LocalDisableAnimations.current
    val tokens = LocalMusicPlayDesignTokens.current
    val pixelCorners = tokens.pixelCornersEnabled
    val targetFraction = if (checked) 1f else 0f

    val leadFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = MusicPlayMotion.snappySpec(),
        label = "GooSwitchLead",
    )
    val trailFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = if (disableAnimations || pixelCorners) {
            snap()
        } else {
            spring(
                dampingRatio = GooSwitchDefaults.TRAIL_DAMPING,
                stiffness = GooSwitchDefaults.TRAIL_STIFFNESS,
            )
        },
        label = "GooSwitchTrail",
    )

    val colorScheme = MaterialTheme.colorScheme
    val surfaceColor = LocalMusicPlaySurfaceColor.current
        .takeOrElse { colorScheme.surface }
        .copy(alpha = 1f)
    val uncheckedTrackColor = colorScheme.onSurface.copy(alpha = SettingsDimensions.SwitchUncheckedTrackAlpha)
    val checkedTintedTrackColor = checkedTrackColor.copy(alpha = SettingsDimensions.SwitchCheckedTrackAlpha)
    val outlineVariantColor = colorScheme.outlineVariant
    val checkedBorderColor = checkedTrackColor.copy(alpha = SettingsDimensions.SwitchCheckedBorderAlpha)
    val uncheckedDotColor = GooSwitchDefaults.UncheckedDotBaseColor.copy(alpha = SettingsDimensions.SwitchUncheckedDotAlpha)

    val interactiveModifier = if (onCheckedChange != null) {
        Modifier.yumaToggleable(
            value = checked,
            enabled = enabled,
            pressedScale = SettingsDimensions.SwitchPressScale,
            onValueChange = onCheckedChange,
        )
    } else {
        Modifier
    }

    if (pixelCorners) {
        val pixelTrackRadiusDp = tokens.cornerRadiusDp.coerceIn(0f, SettingsDimensions.SwitchHeight.value / 2f)
        val pixelThumbRadiusDp = (pixelTrackRadiusDp * 0.5f).coerceAtMost(
            (SettingsDimensions.SwitchHeight.value / 2f - SettingsDimensions.SwitchThumbInset.value).coerceAtLeast(0f),
        )
        val pixelStepDp = tokens.pixelStepDp
        val pixelBorderWidthDp = tokens.borderWidthDp.coerceAtLeast(1f)
        val pixelTrackShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = pixelTrackRadiusDp)

        val pixelUncheckedTrack = lerp(surfaceColor, colorScheme.onSurface, SettingsDimensions.SwitchUncheckedTrackAlpha).copy(alpha = 1f)
        val pixelCheckedTrack = lerp(surfaceColor, checkedTrackColor.copy(alpha = 1f), 0.35f).copy(alpha = 1f)
        val pixelUncheckedBorder = lerp(
            surfaceColor,
            outlineVariantColor.copy(alpha = 1f),
            tokens.surfaceBorderAlpha.coerceIn(0.45f, 1f),
        ).copy(alpha = 1f)
        val pixelCheckedBorder = lerp(surfaceColor, checkedTrackColor.copy(alpha = 1f), 0.78f).copy(alpha = 1f)
        val pixelUncheckedThumb = GooSwitchDefaults.UncheckedThumbColor
        val pixelCheckedThumb = checkedTrackColor.copy(alpha = 1f)
        val pixelCheckedThumbBorder = lerp(pixelCheckedThumb, Color.Black, 0.2f).copy(alpha = 1f)
        val pixelUncheckedDot = lerp(
            pixelUncheckedThumb,
            GooSwitchDefaults.UncheckedDotBaseColor,
            SettingsDimensions.SwitchUncheckedDotAlpha,
        ).copy(alpha = 1f)
        val pixelCheckedDot = checkedThumbColor.copy(alpha = 1f)

        Box(
            modifier = modifier
                .then(interactiveModifier)
                .size(width = SettingsDimensions.SwitchWidth, height = SettingsDimensions.SwitchHeight)
                .musicPlayHardShadow(
                    shape = pixelTrackShape,
                    enabled = enabled && tokens.hardShadowEnabled,
                    offsetX = 2.dp,
                    offsetY = 2.dp,
                )
                .drawWithCache {
                    val thumbInsetPx = SettingsDimensions.SwitchThumbInset.toPx()
                    val thumbSizePx = (size.height - thumbInsetPx * 2f).coerceAtLeast(1f)
                    val thumbSize = Size(thumbSizePx, thumbSizePx)
                    val maxThumbLeft = (size.width - thumbInsetPx - thumbSizePx).coerceAtLeast(thumbInsetPx)
                    val ledDotSizePx = SettingsDimensions.SwitchLedDotDiameter.toPx()
                    val dotOffsetPx = (thumbSizePx - ledDotSizePx) / 2f
                    val dotTopLeft = Offset(dotOffsetPx, dotOffsetPx)
                    val dotSize = Size(ledDotSizePx, ledDotSizePx)

                    onDrawBehind {
                        val alphaMultiplier = if (enabled) 1f else SettingsDimensions.SwitchDisabledAlpha
                        val colorProgress = leadFraction.coerceIn(0f, 1f)

                        val trackFill = lerp(pixelUncheckedTrack, pixelCheckedTrack, colorProgress)
                            .let { if (enabled) it else lerp(surfaceColor, it, alphaMultiplier) }
                        val trackBorder = lerp(pixelUncheckedBorder, pixelCheckedBorder, colorProgress)
                            .let { if (enabled) it else lerp(surfaceColor, it, alphaMultiplier) }

                        drawMusicPlayPixelDynamicFill(
                            color = trackFill,
                            cornerRadiusDp = pixelTrackRadiusDp,
                            stepDp = pixelStepDp,
                            layoutDirection = layoutDirection,
                        )
                        drawMusicPlayPixelDynamicBorder(
                            borderColor = trackBorder,
                            borderWidthDp = pixelBorderWidthDp,
                            topHighlightColor = Color.Transparent,
                            cornerRadiusDp = pixelTrackRadiusDp,
                            stepDp = pixelStepDp,
                            layoutDirection = layoutDirection,
                        )

                        val thumbLeft = lerp(thumbInsetPx, maxThumbLeft, leadFraction)
                        val thumbFill = lerp(pixelUncheckedThumb, pixelCheckedThumb, colorProgress)
                            .let { if (enabled) it else lerp(trackFill, it, alphaMultiplier) }
                        val thumbBorder = lerp(pixelUncheckedBorder, pixelCheckedThumbBorder, colorProgress)
                            .let { if (enabled) it else lerp(trackFill, it, alphaMultiplier) }
                        val dotColor = lerp(pixelUncheckedDot, pixelCheckedDot, colorProgress)
                            .let { if (enabled) it else lerp(thumbFill, it, alphaMultiplier) }

                        translate(left = thumbLeft, top = thumbInsetPx) {
                            drawMusicPlayPixelDynamicFill(
                                color = thumbFill,
                                cornerRadiusDp = pixelThumbRadiusDp,
                                stepDp = pixelStepDp,
                                layoutDirection = layoutDirection,
                                rectSize = thumbSize,
                            )
                            drawMusicPlayPixelDynamicBorder(
                                borderColor = thumbBorder,
                                borderWidthDp = pixelBorderWidthDp,
                                topHighlightColor = Color.Transparent,
                                cornerRadiusDp = pixelThumbRadiusDp,
                                stepDp = pixelStepDp,
                                layoutDirection = layoutDirection,
                                rectSize = thumbSize,
                            )
                            drawRect(
                                color = dotColor,
                                topLeft = dotTopLeft,
                                size = dotSize,
                            )
                        }
                    }
                },
        )
        return
    }

    Box(
        modifier = modifier
            .then(interactiveModifier)
            .size(width = SettingsDimensions.SwitchWidth, height = SettingsDimensions.SwitchHeight)
            .drawWithCache {
                val cornerRadiusPx = size.height / 2f
                val cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                val borderWidthPx = SettingsDimensions.SwitchBorderWidth.toPx()
                val thumbInsetPx = SettingsDimensions.SwitchThumbInset.toPx()
                val thumbRadius = (size.height - thumbInsetPx * 2f) / 2f
                val ledDotRadius = SettingsDimensions.SwitchLedDotDiameter.toPx() / 2f
                val minX = size.height / 2f
                val maxX = size.width - size.height / 2f
                val centerY = size.height / 2f
                val travelDistance = (maxX - minX).coerceAtLeast(1f)

                val gooPath = Path()
                val borderStroke = Stroke(width = borderWidthPx)
                val thumbGlowBrush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = GooSwitchDefaults.THUMB_GLOW_ALPHA),
                        Color.Transparent,
                    ),
                    center = Offset.Zero,
                    radius = thumbRadius,
                )

                onDrawBehind {
                    val alphaMultiplier = if (enabled) 1f else SettingsDimensions.SwitchDisabledAlpha
                    val colorProgress = leadFraction.coerceIn(0f, 1f)

                    val trackColor = lerp(uncheckedTrackColor, checkedTintedTrackColor, colorProgress)
                        .let { it.copy(alpha = it.alpha * alphaMultiplier) }
                    drawRoundRect(
                        color = trackColor,
                        cornerRadius = cornerRadius,
                    )

                    val borderColor = lerp(outlineVariantColor, checkedBorderColor, colorProgress)
                        .let { it.copy(alpha = it.alpha * alphaMultiplier) }
                    drawRoundRect(
                        color = borderColor,
                        cornerRadius = cornerRadius,
                        style = borderStroke,
                    )

                    val leadX = lerp(minX, maxX, leadFraction)
                    val trailX = lerp(minX, maxX, trailFraction)
                    val distance = abs(leadX - trailX)
                    val stretchRatio = (distance / travelDistance).coerceIn(0f, 1f)

                    val leadRadius = thumbRadius
                    val trailRadius = thumbRadius * (1f - GooSwitchDefaults.TRAIL_SHRINK_FACTOR * stretchRatio)
                    val thumbColor = lerp(GooSwitchDefaults.UncheckedThumbColor, checkedTrackColor, colorProgress)
                        .let { it.copy(alpha = it.alpha * alphaMultiplier) }

                    if (distance >= GooSwitchDefaults.MIN_BRIDGE_DISTANCE_PX) {
                        val leftX = min(leadX, trailX)
                        val rightX = max(leadX, trailX)
                        val leftRadius = if (leadX <= trailX) leadRadius else trailRadius
                        val rightRadius = if (leadX <= trailX) trailRadius else leadRadius
                        val midX = (leftX + rightX) / 2f
                        val pinch = thumbRadius * GooSwitchDefaults.BRIDGE_PINCH_RATIO *
                                (distance / (thumbRadius * GooSwitchDefaults.BRIDGE_PINCH_SPAN_MULTIPLIER)).coerceIn(0f, 1f)

                        gooPath.reset()
                        gooPath.moveTo(leftX, centerY - leftRadius)
                        gooPath.quadraticTo(
                            midX,
                            centerY - min(leftRadius, rightRadius) + pinch,
                            rightX,
                            centerY - rightRadius,
                        )
                        gooPath.lineTo(rightX, centerY + rightRadius)
                        gooPath.quadraticTo(
                            midX,
                            centerY + min(leftRadius, rightRadius) - pinch,
                            leftX,
                            centerY + leftRadius,
                        )
                        gooPath.close()
                        drawPath(path = gooPath, color = thumbColor)
                    }

                    drawCircle(
                        color = thumbColor,
                        radius = trailRadius,
                        center = Offset(trailX, centerY),
                    )
                    drawCircle(
                        color = thumbColor,
                        radius = leadRadius,
                        center = Offset(leadX, centerY),
                    )

                    if (colorProgress > GooSwitchDefaults.GLOW_VISIBILITY_THRESHOLD) {
                        translate(left = leadX, top = centerY) {
                            drawCircle(
                                brush = thumbGlowBrush,
                                radius = thumbRadius,
                                center = Offset.Zero,
                                alpha = colorProgress * alphaMultiplier,
                            )
                        }
                    }

                    val dotColor = lerp(uncheckedDotColor, checkedThumbColor, colorProgress)
                        .let { it.copy(alpha = it.alpha * alphaMultiplier) }
                    drawCircle(
                        color = dotColor,
                        radius = ledDotRadius,
                        center = Offset(leadX, centerY),
                    )
                }
            },
    )
}

@ThemePreviews
@Composable
private fun MusicPlayGooSwitchPreview() {
    TestThemeWrapper {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            MusicPlayGooSwitch(checked = false, onCheckedChange = {})
            MusicPlayGooSwitch(checked = true, onCheckedChange = {})
            MusicPlayGooSwitch(checked = true, onCheckedChange = {}, enabled = false)
        }
    }
}