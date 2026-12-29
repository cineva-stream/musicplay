/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.ui.theme.LocalAccentFontFamily
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.component.MarqueeText
import com.cinevagroup.musicplay.ui.component.rememberPreferenceIconShape
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.screens.settings.SettingsItem
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayGroupedShape
import com.cinevagroup.musicplay.ui.theme.scrollCurveItem
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface
import com.cinevagroup.musicplay.ui.theme.musicPlaySegmentPosition

@Composable
fun SettingsRow(
    item: SettingsItem,
    showDivider: Boolean,
    modifier: Modifier = Modifier,
) {
    val effectiveAccent = if (item.accentColor.isSpecified) item.accentColor else MaterialTheme.colorScheme.primary

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .focusable()
                .containerTransformSource(
                    key = item.transformKey,
                    cornerRadius = SettingsDimensions.GroupCardCornerRadius,
                )
                .musicPlayClickable(pressedScale = 0.985f, onClick = item.onClick)
                .padding(horizontal = SettingsDimensions.RowHorizontalPadding, vertical = SettingsDimensions.RowVerticalPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val tokens = LocalMusicPlayDesignTokens.current
            val iconShape = rememberPreferenceIconShape(item.title)
            Box(
                modifier = Modifier
                    .size(SettingsDimensions.RowIconSize)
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
                                .background(color = effectiveAccent.copy(alpha = SettingsDimensions.RowIconBgAlpha), shape = iconShape)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                val iconTint = if (tokens.pixelCornersEnabled) contentColorFor(effectiveAccent) else effectiveAccent
                val iconModifier = Modifier.size(SettingsDimensions.RowIconInnerSize)
                if (item.showUpdateIndicator) {
                    BadgedBox(
                        badge = { Badge(containerColor = MaterialTheme.colorScheme.error, modifier = Modifier.size(SettingsDimensions.BadgeSize)) },
                    ) {
                        Icon(painter = item.icon, contentDescription = null, tint = iconTint, modifier = iconModifier)
                    }
                } else {
                    Icon(painter = item.icon, contentDescription = null, tint = iconTint, modifier = iconModifier)
                }
            }

            Spacer(modifier = Modifier.width(SettingsDimensions.RowIconSpacing))

            Column(modifier = Modifier.weight(1f)) {
                MarqueeText(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                item.subtitle?.let { subtitle ->
                    Spacer(modifier = Modifier.height(SettingsDimensions.RowTextSpacing))
                    MarqueeText(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (item.showUpdateIndicator) effectiveAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }

            item.badge?.let { badge ->
                val badgeShape = rememberMusicPlayCardShape(
                    tokens = tokens,
                    radiusOverrideDp = (tokens.cornerRadiusDp * (SettingsDimensions.BadgeCornerRadius.value / 16f)).coerceAtMost(32f),
                )
                Spacer(modifier = Modifier.width(SettingsDimensions.BadgeSpacing))
                Surface(
                    shape = badgeShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = SettingsDimensions.BadgePaddingH, vertical = SettingsDimensions.BadgePaddingV),
                    )
                }
            }

            Spacer(modifier = Modifier.width(SettingsDimensions.RowChevronSpacing))
            Icon(
                painter = painterResource(R.drawable.ic_arrow_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = SettingsDimensions.RowChevronAlpha),
                modifier = Modifier.size(SettingsDimensions.ChevronSize),
            )
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = SettingsDimensions.DividerStartIndent),
                thickness = SettingsDimensions.DividerThickness,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = SettingsDimensions.DividerAlpha),
            )
        }
    }
}

@Composable
fun SettingsSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontFamily = LocalAccentFontFamily.current,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing * 1.2f,
        modifier = modifier.padding(
            horizontal = SettingsDimensions.SectionHeaderHorizontalPadding,
            vertical = SettingsDimensions.SectionHeaderBottomPadding,
        ),
    )
}

@Composable
fun SettingsSegmentedItem(
    item: SettingsItem,
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
) {
    val effectiveAccent = if (item.accentColor.isSpecified) item.accentColor else MaterialTheme.colorScheme.primary
    val iconContentCandidate = contentColorFor(effectiveAccent)
    val iconContentColor = if (iconContentCandidate.isSpecified) iconContentCandidate else MaterialTheme.colorScheme.surface
    val shape = segmentedSettingsItemShape(index, count)
    val position = remember(index, count) { musicPlaySegmentPosition(index, count) }

    val colors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val shadowPad = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp
    Box(
        modifier = modifier
            .fillMaxWidth()
            .scrollCurveItem()
            .padding(end = shadowPad, bottom = shadowPad)
            .focusable()
            .containerTransformSource(
                key = item.transformKey,
                cornerRadius = SettingsDimensions.SegmentedCornerLarge,
            )
            .musicPlayClickable(pressedScale = 0.985f, onClick = item.onClick)
            .musicPlayHardShadow(
                shape = shape,
                enabled = tokens.hardShadowEnabled,
                offsetX = 2.dp,
                offsetY = 2.dp,
                segmentPosition = position,
            )
            .musicPlayGlassCard(shape = shape, backgroundColor = colors.glassBackground, borderColor = colors.glassBorder, position = position)
            .clip(shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = SettingsDimensions.SegmentedItemMinHeight)
                .padding(horizontal = SettingsDimensions.SegmentedItemPaddingHorizontal, vertical = SettingsDimensions.SegmentedItemPaddingVertical),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val iconShape = rememberPreferenceIconShape(item.title)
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
                val iconModifier = Modifier.size(SettingsDimensions.SegmentedIconSize)
                if (item.showUpdateIndicator) {
                    BadgedBox(
                        badge = { Badge(containerColor = MaterialTheme.colorScheme.error, modifier = Modifier.size(SettingsDimensions.BadgeSize)) },
                    ) {
                        Icon(painter = item.icon, contentDescription = null, tint = iconContentColor, modifier = iconModifier)
                    }
                } else {
                    Icon(painter = item.icon, contentDescription = null, tint = iconContentColor, modifier = iconModifier)
                }
            }

            Spacer(modifier = Modifier.width(SettingsDimensions.SegmentedIconSpacing))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                MarqueeText(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface),
                    maxLines = 1,
                )
                item.subtitle?.let { subtitle ->
                    Spacer(modifier = Modifier.height(SettingsDimensions.SegmentedRowSpacing))
                    MarqueeText(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                        maxLines = 1,
                    )
                }
            }

            item.badge?.let { badge ->
                val badgeShape = if (tokens.pixelCornersEnabled) {
                    rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = (tokens.cornerRadiusDp * 0.5f).coerceAtMost(12f))
                } else {
                    RoundedCornerShape(SettingsDimensions.SegmentedBadgeCornerPercent)
                }
                Spacer(modifier = Modifier.width(SettingsDimensions.SegmentedBadgeSpacing))
                Surface(
                    shape = badgeShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = SettingsDimensions.SegmentedBadgePaddingH, vertical = SettingsDimensions.SegmentedBadgePaddingV),
                    )
                }
            }

            Spacer(modifier = Modifier.width(SettingsDimensions.RowChevronSpacing))
            Icon(
                painter = painterResource(R.drawable.ic_arrow_right),
                contentDescription = null,
                modifier = Modifier.size(SettingsDimensions.ChevronSize),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = SettingsDimensions.RowChevronAlpha),
            )
        }
    }
}

@Composable
fun segmentedSettingsItemShape(index: Int, count: Int): Shape {
    val tokens = LocalMusicPlayDesignTokens.current
    return rememberMusicPlayGroupedShape(
        position = musicPlaySegmentPosition(index, count),
        tokens = tokens,
        radiusOverrideDp = (tokens.cornerRadiusDp * (SettingsDimensions.SegmentedCornerLarge.value / 16f)).coerceAtMost(32f),
        alwaysSegmented = true,
    )
}
