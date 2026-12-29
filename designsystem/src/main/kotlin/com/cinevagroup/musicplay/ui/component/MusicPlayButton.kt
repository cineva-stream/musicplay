/* MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License */

package com.cinevagroup.musicplay.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.ui.settings.SettingsAnimations
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlaySurfaceColor
import com.cinevagroup.musicplay.ui.theme.TestThemeWrapper
import com.cinevagroup.musicplay.ui.theme.ThemePreviews
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface

enum class MusicPlayButtonVariant {
    Primary,
    Secondary,
    Ghost,
    Destructive,
}

@Composable
fun MusicPlayButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: MusicPlayButtonVariant = MusicPlayButtonVariant.Primary,
    enabled: Boolean = true,
    shape: Shape = rememberMusicPlayCardShape(
        tokens = LocalMusicPlayDesignTokens.current,
        radiusOverrideDp = SettingsDimensions.ButtonCornerRadius.value,
    ),
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = SettingsDimensions.ButtonHorizontalPadding,
        vertical = SettingsDimensions.ButtonVerticalPadding,
    ),
    onLongClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val musicPlayColors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val baseContainer = when {
        containerColor.isSpecified -> containerColor
        else -> when (variant) {
            MusicPlayButtonVariant.Primary -> musicPlayColors.chipSelectedBackground
            MusicPlayButtonVariant.Secondary -> musicPlayColors.buttonSecondary
            MusicPlayButtonVariant.Ghost -> Color.Transparent
            MusicPlayButtonVariant.Destructive -> musicPlayColors.buttonDestructiveBg
        }
    }
    val baseContent = when {
        contentColor.isSpecified -> contentColor
        else -> when (variant) {
            MusicPlayButtonVariant.Primary -> musicPlayColors.chipSelectedContent
            MusicPlayButtonVariant.Secondary -> musicPlayColors.textPrimary
            MusicPlayButtonVariant.Ghost -> musicPlayColors.textPrimary
            MusicPlayButtonVariant.Destructive -> musicPlayColors.buttonDestructiveContent
        }
    }

    val resolvedContainer = if (enabled) {
        baseContainer
    } else {
        baseContainer.copy(alpha = baseContainer.alpha * SettingsDimensions.AlphaDisabled)
    }
    val resolvedContent = if (enabled) {
        baseContent
    } else {
        baseContent.copy(alpha = baseContent.alpha * SettingsDimensions.AlphaDisabled)
    }
    val hasFilledContainer = variant != MusicPlayButtonVariant.Ghost && resolvedContainer.alpha > 0f
    val surfaceColor = LocalMusicPlaySurfaceColor.current
        .takeOrElse { MaterialTheme.colorScheme.surface }
        .copy(alpha = 1f)
    val isStandardOpaqueVariant = variant == MusicPlayButtonVariant.Primary ||
        variant == MusicPlayButtonVariant.Secondary ||
        variant == MusicPlayButtonVariant.Destructive
    val useOpaquePixelBg = tokens.pixelCornersEnabled && hasFilledContainer &&
        (isStandardOpaqueVariant || resolvedContainer.alpha >= 0.99f)
    val pixelBg = if (useOpaquePixelBg) {
        if (resolvedContainer.alpha < 1f) {
            lerp(surfaceColor, resolvedContainer.copy(alpha = 1f), resolvedContainer.alpha).copy(alpha = 1f)
        } else {
            resolvedContainer.copy(alpha = 1f)
        }
    } else {
        resolvedContainer
    }
    val allowHardShadow = enabled && tokens.hardShadowEnabled && hasFilledContainer &&
        (if (tokens.pixelCornersEnabled) useOpaquePixelBg else resolvedContainer.alpha >= 0.99f)

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = SettingsDimensions.ButtonHeight)
            .semantics { role = Role.Button }
            .musicPlayClickable(
                enabled = enabled,
                pressedScale = SettingsAnimations.PressScale,
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .musicPlayHardShadow(
                shape = shape,
                enabled = allowHardShadow,
                offsetX = 2.dp,
                offsetY = 2.dp,
            )
            .then(
                if (useOpaquePixelBg) {
                    Modifier.musicPlayPixelSurface(
                        backgroundColor = pixelBg,
                        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                            alpha = tokens.surfaceBorderAlpha.coerceIn(0f, 1f),
                        ),
                        borderWidth = tokens.borderWidthDp.dp,
                        cornerRadiusDp = SettingsDimensions.ButtonCornerRadius.value,
                        tokens = tokens,
                    )
                } else {
                    Modifier
                        .clip(shape)
                        .background(resolvedContainer, shape)
                        .then(
                            if (hasFilledContainer && tokens.hardShadowEnabled) {
                                Modifier.musicPlayCoverBorder(shape = shape, tokens = tokens)
                            } else {
                                Modifier
                            },
                        )
                },
            )
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            SettingsDimensions.SpaceS,
            Alignment.CenterHorizontally,
        ),
    ) {
        CompositionLocalProvider(
            LocalContentColor provides resolvedContent,
            LocalTextStyle provides MaterialTheme.typography.labelLarge,
        ) {
            content()
        }
    }
}

@Composable
fun MusicPlayIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = Color.Transparent,
    contentColor: Color = LocalContentColor.current,
    shape: Shape = rememberMusicPlayCardShape(
        tokens = LocalMusicPlayDesignTokens.current,
        radiusOverrideDp = SettingsDimensions.ButtonHeight.value / 2f,
    ),
    cornerRadiusDp: Float? = null,
    size: Dp = SettingsDimensions.ButtonHeight,
    onLongClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val resolvedCornerRadiusDp = cornerRadiusDp
        ?: (shape as? com.cinevagroup.musicplay.ui.theme.MusicPlayPixelRectShape)?.topStartDp
        ?: (size.value / 2f)
    val resolvedContainer = if (enabled) {
        containerColor
    } else {
        containerColor.copy(alpha = containerColor.alpha * SettingsDimensions.AlphaDisabled)
    }
    val resolvedContent = if (enabled) {
        contentColor
    } else {
        contentColor.copy(alpha = contentColor.alpha * SettingsDimensions.AlphaDisabled)
    }
    val hasFilledContainer = resolvedContainer.alpha > 0f
    val surfaceColor = LocalMusicPlaySurfaceColor.current
        .takeOrElse { MaterialTheme.colorScheme.surface }
        .copy(alpha = 1f)
    val useOpaquePixelBg = tokens.pixelCornersEnabled && hasFilledContainer
    val pixelBg = if (useOpaquePixelBg) {
        if (resolvedContainer.alpha < 1f) {
            lerp(surfaceColor, resolvedContainer.copy(alpha = 1f), resolvedContainer.alpha).copy(alpha = 1f)
        } else {
            resolvedContainer.copy(alpha = 1f)
        }
    } else {
        resolvedContainer
    }
    val allowHardShadow = enabled && tokens.hardShadowEnabled && hasFilledContainer && resolvedContainer.alpha >= 0.99f

    Box(
        modifier = modifier
            .size(size)
            .semantics { role = Role.Button }
            .musicPlayClickable(
                enabled = enabled,
                pressedScale = SettingsAnimations.PressScale,
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .musicPlayHardShadow(
                shape = shape,
                enabled = allowHardShadow,
                offsetX = 2.dp,
                offsetY = 2.dp,
            )
            .then(
                if (useOpaquePixelBg) {
                    Modifier.musicPlayPixelSurface(
                        backgroundColor = pixelBg,
                        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                            alpha = tokens.surfaceBorderAlpha.coerceIn(0f, 1f),
                        ),
                        borderWidth = tokens.borderWidthDp.dp,
                        cornerRadiusDp = resolvedCornerRadiusDp,
                        tokens = tokens,
                    )
                } else {
                    Modifier
                        .clip(shape)
                        .background(resolvedContainer, shape)
                        .then(
                            if (hasFilledContainer && tokens.hardShadowEnabled) {
                                Modifier.musicPlayCoverBorder(shape = shape, tokens = tokens)
                            } else {
                                Modifier
                            },
                        )
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides resolvedContent,
            content = content,
        )
    }
}

@ThemePreviews
@Composable
private fun MusicPlayButtonPreview() {
    TestThemeWrapper {
        Column(
            modifier = Modifier.padding(SettingsDimensions.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SpaceM),
        ) {
            MusicPlayButton(onClick = {}, variant = MusicPlayButtonVariant.Primary) {
                Text("Primary")
            }
            MusicPlayButton(onClick = {}, variant = MusicPlayButtonVariant.Secondary) {
                Text("Secondary")
            }
            MusicPlayButton(onClick = {}, variant = MusicPlayButtonVariant.Ghost) {
                Text("Ghost")
            }
            MusicPlayButton(onClick = {}, variant = MusicPlayButtonVariant.Destructive) {
                Text("Destructive")
            }
            MusicPlayButton(onClick = {}, enabled = false) {
                Text("Disabled")
            }
            val previewColors = LocalMusicPlayColors.current
            MusicPlayIconButton(
                onClick = {},
                containerColor = previewColors.buttonSecondary,
                contentColor = previewColors.textPrimary,
            ) {
                Text("+", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
