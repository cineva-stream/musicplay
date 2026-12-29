/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.cinevagroup.musicplay.ui.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.designsystem.R
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.MusicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayGroupedShape
import com.cinevagroup.musicplay.ui.theme.scrollCurveItem
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface
import com.cinevagroup.musicplay.ui.theme.musicPlaySegmentPosition

val LocalPreferenceInGroup = compositionLocalOf { false }

enum class PreferenceGroupPosition { Single, First, Middle, Last }

val LocalPreferenceGroupPosition = compositionLocalOf<PreferenceGroupPosition?> { null }
val LocalPreferenceItemIndex = compositionLocalOf { 0 }

private val PreferenceGroupHorizontalPadding = SettingsDimensions.ScreenHorizontalPadding
private val PreferenceEntryMinHeight = 0.dp
private val PreferenceEntryHorizontalPadding = SettingsDimensions.RowHorizontalPadding
private val PreferenceEntryVerticalPadding = SettingsDimensions.RowVerticalPadding

@Composable
fun rememberPreferenceIconShape(key: Any? = LocalPreferenceItemIndex.current): Shape {
    val tokens = LocalMusicPlayDesignTokens.current
    return rememberMusicPlayCardShape(
        tokens = tokens,
        radiusOverrideDp = (tokens.cornerRadiusDp * (SettingsDimensions.RadiusM.value / 16f)).coerceAtMost(32f),
    )
}

@Composable
internal fun rememberSegmentedPreferenceItemShape(
    index: Int,
    count: Int,
): Shape {
    val tokens = LocalMusicPlayDesignTokens.current
    return rememberMusicPlayGroupedShape(
        position = musicPlaySegmentPosition(index, count),
        tokens = tokens,
        radiusOverrideDp = (tokens.cornerRadiusDp * (SettingsDimensions.SegmentedCornerLarge.value / 16f)).coerceAtMost(32f),
        alwaysSegmented = true,
    )
}

@Composable
internal fun preferenceItemShapeForPosition(position: PreferenceGroupPosition?): Shape =
    when (position) {
        null,
        PreferenceGroupPosition.Single,
        -> rememberSegmentedPreferenceItemShape(index = 0, count = 1)

        PreferenceGroupPosition.First -> rememberSegmentedPreferenceItemShape(index = 0, count = 2)

        PreferenceGroupPosition.Middle -> rememberSegmentedPreferenceItemShape(index = 1, count = 3)

        PreferenceGroupPosition.Last -> rememberSegmentedPreferenceItemShape(index = 1, count = 2)
    }

@Composable
fun PreferenceEntry(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit,
    description: String? = null,
    content: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    isEnabled: Boolean = true,
    showChevron: Boolean = false,
    shape: Shape? = null,
) {
    val colors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val isInGroup = LocalPreferenceInGroup.current
    val groupPosition = LocalPreferenceGroupPosition.current
    val segmentPosition = when (if (isInGroup) groupPosition else PreferenceGroupPosition.Single) {
        null, PreferenceGroupPosition.Single -> MusicPlaySegmentPosition.Single
        PreferenceGroupPosition.First -> MusicPlaySegmentPosition.First
        PreferenceGroupPosition.Middle -> MusicPlaySegmentPosition.Middle
        PreferenceGroupPosition.Last -> MusicPlaySegmentPosition.Last
    }

    val resolvedShape = shape ?: preferenceItemShapeForPosition(if (isInGroup) groupPosition else PreferenceGroupPosition.Single)

    val boxModifier = modifier
        .fillMaxWidth()
        .scrollCurveItem()
        .then(
            if (onClick != null) {
                Modifier.musicPlayClickable(
                    enabled = isEnabled,
                    pressedScale = 0.985f,
                    onClick = onClick,
                )
            } else {
                Modifier
            }
        )
        .musicPlayHardShadow(
            shape = resolvedShape,
            enabled = tokens.hardShadowEnabled,
            offsetX = 2.dp,
            offsetY = 2.dp,
            segmentPosition = segmentPosition,
        )
        .musicPlayGlassCard(
            shape = resolvedShape,
            backgroundColor = colors.glassBackground,
            borderColor = colors.glassBorder,
            position = segmentPosition,
        )
        .clip(resolvedShape)
        .alpha(if (isEnabled) 1f else 0.5f)

    Box(modifier = boxModifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = SettingsDimensions.SegmentedItemMinHeight)
                .padding(
                    horizontal = SettingsDimensions.SegmentedItemPaddingHorizontal,
                    vertical = SettingsDimensions.SegmentedItemPaddingVertical
                )
        ) {
            if (icon != null) {
                val iconShape = rememberPreferenceIconShape()
                val effectiveAccent = MaterialTheme.colorScheme.primary
                val iconContentCandidate = contentColorFor(effectiveAccent)
                val iconContentColor =
                    if (iconContentCandidate.isSpecified) {
                        iconContentCandidate
                    } else {
                        MaterialTheme.colorScheme.surface
                    }

                Box(
                    modifier = Modifier
                        .size(SettingsDimensions.SegmentedIconBoxSize)
                        .then(
                            if (tokens.pixelCornersEnabled) {
                                Modifier.musicPlayPixelSurface(
                                    backgroundColor = effectiveAccent.copy(alpha = 1f),
                                    borderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                                        alpha = tokens.surfaceBorderAlpha.coerceIn(0f, 1f),
                                    ),
                                    borderWidth = tokens.borderWidthDp.dp,
                                    cornerRadiusDp = (tokens.cornerRadiusDp * 0.65f).coerceAtMost(10f),
                                    tokens = tokens,
                                )
                            } else {
                                Modifier
                                    .clip(iconShape)
                                    .background(effectiveAccent)
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    CompositionLocalProvider(LocalContentColor provides iconContentColor) {
                        Box(
                            modifier = Modifier.size(SettingsDimensions.SegmentedIconSize),
                            contentAlignment = Alignment.Center
                        ) {
                            icon()
                        }
                    }
                }
                Spacer(Modifier.width(SettingsDimensions.SegmentedIconSpacing))
            }

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f),
            ) {
                ProvideTextStyle(
                    MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    title()
                }
                if (description != null) {
                    Spacer(Modifier.height(SettingsDimensions.SegmentedRowSpacing))
                    MarqueeText(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier,
                    )
                }
                content?.invoke()
            }

            if (trailingContent != null) {
                Spacer(Modifier.width(SettingsDimensions.BadgePaddingH))
                Box(modifier = Modifier.align(Alignment.CenterVertically)) {
                    trailingContent()
                }
            } else if (showChevron) {
                Spacer(Modifier.width(SettingsDimensions.RowChevronSpacing))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right),
                    contentDescription = null,
                    modifier = Modifier.size(SettingsDimensions.ChevronSize),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = SettingsDimensions.RowChevronAlpha)
                )
            }
        }
    }
}

class PreferenceGroupScope internal constructor() {
    internal val items = mutableListOf<@Composable () -> Unit>()

    fun item(
        visible: Boolean = true,
        content: @Composable () -> Unit,
    ) {
        if (visible) {
            items.add(content)
        }
    }
}

@Composable
fun PreferenceGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    horizontalPadding: Dp = PreferenceGroupHorizontalPadding,
    content: PreferenceGroupScope.() -> Unit,
) {
    val scope = PreferenceGroupScope().apply(content)
    val itemCount = scope.items.size

    if (itemCount == 0) return

    val tokens = LocalMusicPlayDesignTokens.current

    Column(modifier = modifier) {
        if (title != null) {
            PreferenceGroupTitle(
                title = title,
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(if (tokens.pixelCornersEnabled) 3.dp else SettingsDimensions.SegmentedItemGap),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding)
                .padding(
                    end = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp,
                    bottom = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp,
                ),
        ) {
            scope.items.forEachIndexed { index, itemContent ->
                val position =
                    when {
                        itemCount == 1 -> PreferenceGroupPosition.Single
                        index == 0 -> PreferenceGroupPosition.First
                        index == itemCount - 1 -> PreferenceGroupPosition.Last
                        else -> PreferenceGroupPosition.Middle
                    }
                CompositionLocalProvider(
                    LocalPreferenceInGroup provides true,
                    LocalPreferenceGroupPosition provides position,
                    LocalPreferenceItemIndex provides index,
                ) {
                    itemContent()
                }
            }
        }
    }
}

@Composable
fun PreferenceGroupDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(start = SettingsDimensions.DividerStartIndent),
        thickness = SettingsDimensions.DividerThickness,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = SettingsDimensions.DividerAlpha),
    )
}

@Composable
fun PreferenceGroupTitle(
    title: String,
    modifier: Modifier = Modifier,
) {
    MarqueeText(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary),
        maxLines = 1,
        modifier = modifier.padding(
            horizontal = SettingsDimensions.SectionHeaderHorizontalPadding,
            vertical = SettingsDimensions.SectionHeaderBottomPadding,
        ),
    )
}
