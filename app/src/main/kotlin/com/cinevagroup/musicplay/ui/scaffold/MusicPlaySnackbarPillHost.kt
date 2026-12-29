/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.scaffold

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.AccessibilityManager
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.cinevagroup.musicplay.LocalAnimationsDisabled
import com.cinevagroup.musicplay.ui.haptics.rememberMusicPlayHaptics

private const val DynamicIslandDwellMs = 4000L
private const val PillMaxWidthDp = 420

class MusicPlaySnackbarVisuals(
    override val message: String,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = false,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
    @DrawableRes val iconRes: Int? = null,
) : SnackbarVisuals

private enum class IslandPhase {
    HIDDEN,
    EXPANDING,
    SHOWING,
    SHRINKING,
}

@Composable
internal fun MusicPlaySnackbarPillHost(
    hostState: SnackbarHostState,
    glassState: com.cinevagroup.musicplay.ui.component.glass.GlassState?,
    blurRadius: Float,
    pureBlack: Boolean,
    modifier: Modifier = Modifier,
) {
    val currentSnackbarData = hostState.currentSnackbarData
    val accessibilityManager = LocalAccessibilityManager.current
    val animationsDisabled = LocalAnimationsDisabled.current
    val haptics = rememberMusicPlayHaptics()

    var renderedData by remember { mutableStateOf<SnackbarData?>(null) }
    var islandPhase by remember { mutableStateOf(IslandPhase.HIDDEN) }

    val morphProgress = remember { Animatable(0f) }
    val contentAlphaProgress = remember { Animatable(0f) }
    val pulseScale = remember { Animatable(1f) }

    LaunchedEffect(currentSnackbarData, animationsDisabled) {
        val targetData = currentSnackbarData
        if (targetData != null) {
            if (animationsDisabled) {
                renderedData = targetData
                islandPhase = IslandPhase.SHOWING
                morphProgress.snapTo(1f)
                contentAlphaProgress.snapTo(1f)
                val dwell = targetData.visuals.duration.toMillis(
                    hasAction = targetData.visuals.actionLabel != null,
                    accessibilityManager = accessibilityManager,
                )
                delay(dwell)
                targetData.dismiss()
                return@LaunchedEffect
            }

            if (islandPhase == IslandPhase.SHOWING && renderedData != null) {
                // Heartbeat pulse when a new notification arrives while already showing
                renderedData = targetData
                haptics.segmentTick()
                launch {
                    pulseScale.animateTo(
                        targetValue = 1.08f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
                    )
                    pulseScale.animateTo(
                        targetValue = 1.0f,
                        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioNoBouncy),
                    )
                }
            } else {
                // Entering or Re-expanding from shrinking phase
                renderedData = targetData
                islandPhase = IslandPhase.EXPANDING
                haptics.click()

                launch {
                    contentAlphaProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 220),
                    )
                }

                morphProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 140f),
                )
                islandPhase = IslandPhase.SHOWING
            }

            val dwell = targetData.visuals.duration.toMillis(
                hasAction = targetData.visuals.actionLabel != null,
                accessibilityManager = accessibilityManager,
            )
            delay(dwell)

            // Dwell completed, begin shrinking & slide-up exit
            if (hostState.currentSnackbarData == targetData) {
                islandPhase = IslandPhase.SHRINKING
                launch {
                    contentAlphaProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 150),
                    )
                }
                morphProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 160f),
                )
                islandPhase = IslandPhase.HIDDEN
                renderedData = null
                targetData.dismiss()
            }
        } else if (renderedData != null && islandPhase != IslandPhase.SHRINKING && islandPhase != IslandPhase.HIDDEN) {
            islandPhase = IslandPhase.SHRINKING
            launch {
                contentAlphaProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 150),
                )
            }
            morphProgress.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 160f),
            )
            islandPhase = IslandPhase.HIDDEN
            renderedData = null
        }
    }

    val data = renderedData
    if (data != null && (morphProgress.value > 0.001f || islandPhase == IslandPhase.SHOWING)) {
        val morph = morphProgress.value.coerceIn(0f, 1f)
        val contentAlpha = contentAlphaProgress.value.coerceIn(0f, 1f)
        val pulse = pulseScale.value

        Box(
            modifier = modifier
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 0f)
                    val dropOffsetY = lerp(-28f, 0f, morph)
                    translationY = dropOffsetY
                    scaleX = lerp(0.55f, 1.0f, morph) * pulse
                    scaleY = lerp(0.55f, 1.0f, morph) * pulse
                    alpha = lerp(0.3f, 1.0f, morph)
                },
            contentAlignment = Alignment.TopCenter,
        ) {
            DynamicIslandToastPill(
                data = data,
                morphProgress = morph,
                contentAlpha = contentAlpha,
            )
        }
    }
}

@Composable
private fun DynamicIslandToastPill(
    data: SnackbarData,
    morphProgress: Float,
    contentAlpha: Float,
) {
    val colorScheme = MaterialTheme.colorScheme
    val customVisuals = data.visuals as? MusicPlaySnackbarVisuals

    val pillShape = RoundedCornerShape(percent = 50)

    Box(
        modifier = Modifier
            .widthIn(min = lerp(48f, 120f, morphProgress).dp, max = PillMaxWidthDp.dp)
            .shadow(
                elevation = lerp(0f, 12f, morphProgress).dp,
                shape = pillShape,
                clip = false,
            )
            .clip(pillShape)
            .background(Color.Black, pillShape)
            .clickable { data.dismiss() }
            .semantics {
                liveRegion = LiveRegionMode.Polite
                dismiss {
                    data.dismiss()
                    true
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Crossfade(
            targetState = data,
            animationSpec = tween(durationMillis = 200),
            label = "DynamicIslandContentCrossfade",
        ) { targetData ->
            Row(
                modifier = Modifier
                    .graphicsLayer {
                        alpha = contentAlpha
                        translationY = -6f * (1f - contentAlpha)
                    }
                    .padding(
                        start = lerp(8f, 12f, morphProgress).dp,
                        end = lerp(8f, 16f, morphProgress).dp,
                        top = lerp(6f, 10f, morphProgress).dp,
                        bottom = lerp(6f, 10f, morphProgress).dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(colorScheme.primary.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (customVisuals?.iconRes != null) {
                        Icon(
                            painter = painterResource(customVisuals.iconRes),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }

                Text(
                    text = targetData.visuals.message,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )

                targetData.visuals.actionLabel?.let { actionLabel ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colorScheme.primary.copy(alpha = 0.25f))
                            .clickable { targetData.performAction() }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

private fun SnackbarDuration.toMillis(
    hasAction: Boolean,
    accessibilityManager: AccessibilityManager?,
): Long {
    val original = when (this) {
        SnackbarDuration.Indefinite -> Long.MAX_VALUE
        SnackbarDuration.Long -> 10_000L
        SnackbarDuration.Short -> DynamicIslandDwellMs
    }
    if (accessibilityManager == null) {
        return original
    }
    return accessibilityManager.calculateRecommendedTimeoutMillis(
        originalTimeoutMillis = original,
        containsIcons = true,
        containsText = true,
        containsControls = hasAction,
    )
}
