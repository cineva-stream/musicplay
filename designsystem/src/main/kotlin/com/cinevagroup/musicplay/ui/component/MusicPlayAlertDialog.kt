/* MusicPlay (2026) | Original work by Cineva Group | GPL-3.0 License */

package com.cinevagroup.musicplay.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalAccentFontFamily
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlaySurfaceColor
import com.cinevagroup.musicplay.ui.theme.TestThemeWrapper
import com.cinevagroup.musicplay.ui.theme.ThemePreviews
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface

@Composable
fun MusicPlayAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val tokens = LocalMusicPlayDesignTokens.current
        val dialogRadiusDp = (tokens.cornerRadiusDp * (SettingsDimensions.DialogCornerRadius.value / 16f)).coerceAtMost(32f)
        val dialogShape = rememberMusicPlayCardShape(
            tokens = tokens,
            radiusOverrideDp = dialogRadiusDp,
        )
        val sheetBg = LocalMusicPlayColors.current.sheetBackground
        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        val pixelTopHighlight = Color.White.copy(alpha = if (isDark) 0.10f else 0.22f)
        val borderColor = LocalMusicPlayColors.current.glassBorder.let {
            it.copy(alpha = (it.alpha * (tokens.surfaceBorderAlpha / 0.22f)).coerceIn(0f, 1f))
        }
        val borderWidth = if (tokens.borderWidthDp != 1f) {
            (tokens.borderWidthDp * 0.7f).dp
        } else {
            SettingsDimensions.GlassBorderThickness
        }
        Surface(
            modifier = modifier
                .padding(horizontal = SettingsDimensions.DialogHorizontalMargin)
                .widthIn(max = SettingsDimensions.DialogMaxWidth)
                .fillMaxWidth()
                .musicPlayHardShadow(shape = dialogShape, enabled = tokens.hardShadowEnabled)
                .then(
                    if (tokens.pixelCornersEnabled) {
                        Modifier.musicPlayPixelSurface(
                            backgroundColor = sheetBg,
                            borderColor = borderColor,
                            borderWidth = borderWidth,
                            cornerRadiusDp = dialogRadiusDp,
                            topHighlightColor = pixelTopHighlight,
                            tokens = tokens,
                        )
                    } else {
                        Modifier
                    },
                ),
            shape = dialogShape,
            color = if (tokens.pixelCornersEnabled) Color.Transparent else sheetBg,
            border = if (!tokens.pixelCornersEnabled && borderWidth > 0.dp && borderColor.alpha > 0f) {
                BorderStroke(width = borderWidth, color = borderColor)
            } else {
                null
            },
            tonalElevation = 0.dp,
        ) {
            CompositionLocalProvider(LocalMusicPlaySurfaceColor provides sheetBg) {
                Column(
                    modifier = Modifier.padding(SettingsDimensions.DialogContentPadding),
                ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (title != null || text != null) 16.dp else 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CompositionLocalProvider(
                            LocalContentColor provides MaterialTheme.colorScheme.secondary,
                        ) {
                            icon()
                        }
                    }
                }

                if (title != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (text != null) 16.dp else 24.dp),
                        contentAlignment = if (icon != null) Alignment.Center else Alignment.CenterStart,
                    ) {
                        ProvideTextStyle(
                            value = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = LocalAccentFontFamily.current,
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                        ) {
                            title()
                        }
                    }
                }

                if (text != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                    ) {
                        ProvideTextStyle(
                            value = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        ) {
                            text()
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    dismissButton?.invoke()
                    confirmButton()
                }
            }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun MusicPlayAlertDialogPreview() {
    TestThemeWrapper {
        MusicPlayAlertDialog(
            onDismissRequest = {},
            title = { Text("Delete playlist?") },
            text = { Text("This action cannot be undone.") },
            dismissButton = {
                MusicPlayButton(
                    onClick = {},
                    variant = MusicPlayButtonVariant.Secondary,
                ) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                MusicPlayButton(
                    onClick = {},
                    variant = MusicPlayButtonVariant.Destructive,
                ) {
                    Text("Delete")
                }
            },
        )
    }
}
