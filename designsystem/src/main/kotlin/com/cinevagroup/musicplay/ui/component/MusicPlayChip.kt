/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.LocalAnimationsDisabled
import com.cinevagroup.musicplay.ui.settings.SettingsAnimations
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.TestThemeWrapper
import com.cinevagroup.musicplay.ui.theme.ThemePreviews
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface

@Composable
fun MusicPlayChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val animationsDisabled = LocalAnimationsDisabled.current
    val tokens = LocalMusicPlayDesignTokens.current
    val cornerRadius by animateDpAsState(
        targetValue = if (selected) {
            SettingsDimensions.MusicPlayChipSelectedCornerRadius
        } else {
            SettingsDimensions.MusicPlayChipUnselectedCornerRadius
        },
        animationSpec = if (animationsDisabled) {
            snap()
        } else {
            spring(
                dampingRatio = SettingsAnimations.ChipMorphDampingRatio,
                stiffness = SettingsAnimations.ChipMorphStiffness,
            )
        },
        label = "yumaChipCornerRadius",
    )
    val pixelChipShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = 20f)
    val chipShape = if (tokens.pixelCornersEnabled) {
        pixelChipShape
    } else {
        RoundedCornerShape(cornerRadius)
    }

    val musicPlayColors = LocalMusicPlayColors.current
    val contentColor = if (selected) {
        musicPlayColors.chipSelectedContent
    } else {
        musicPlayColors.chipUnselectedContent
    }

    val containerModifier = modifier
        .height(SettingsDimensions.MusicPlayChipHeight)
        .musicPlayClickable(onClick = onClick)
        .musicPlayHardShadow(
            shape = chipShape,
            enabled = tokens.hardShadowEnabled,
            offsetX = 2.dp,
            offsetY = 2.dp,
        )
        .let { clickableModifier ->
            if (selected) {
                if (tokens.pixelCornersEnabled) {
                    clickableModifier.musicPlayPixelSurface(
                        backgroundColor = musicPlayColors.chipSelectedBackground.copy(alpha = 1f),
                        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                            alpha = tokens.surfaceBorderAlpha.coerceIn(0f, 1f),
                        ),
                        borderWidth = tokens.borderWidthDp.dp,
                        cornerRadiusDp = 20f,
                        tokens = tokens,
                    )
                } else {
                    clickableModifier
                        .clip(chipShape)
                        .background(musicPlayColors.chipSelectedBackground, chipShape)
                        .let { mod ->
                            if (tokens.hardShadowEnabled) {
                                mod.musicPlayCoverBorder(shape = chipShape, tokens = tokens)
                            } else {
                                mod
                            }
                        }
                }
            } else {
                clickableModifier.musicPlayGlassCard(
                    shape = chipShape,
                    backgroundColor = musicPlayColors.chipUnselectedBackground,
                    borderColor = musicPlayColors.chipUnselectedBorder,
                )
            }
        }

    Row(
        modifier = containerModifier.padding(horizontal = SettingsDimensions.MusicPlayChipPaddingH),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SettingsDimensions.MusicPlayChipIconSpacing, Alignment.CenterHorizontally),
    ) {
        if (leadingIcon != null) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                leadingIcon()
            }
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        if (trailingIcon != null) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                trailingIcon()
            }
        }
    }
}

@ThemePreviews
@Composable
private fun MusicPlayChipPreview() {
    TestThemeWrapper {
        Row(
            modifier = Modifier.padding(SettingsDimensions.ScreenHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(SettingsDimensions.MusicPlayCategorySpacing),
        ) {
            MusicPlayChip(
                label = "Playlists",
                selected = true,
                onClick = {},
            )
            MusicPlayChip(
                label = "Albums",
                selected = false,
                onClick = {},
            )
            MusicPlayChip(
                label = "Artists",
                selected = false,
                onClick = {},
            )
        }
    }
}
