/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import com.cinevagroup.musicplay.ui.component.MusicPlayButton
import com.cinevagroup.musicplay.ui.component.MusicPlayButtonVariant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface

@Composable
fun SettingsPermissionBanner(
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val cardShape = rememberMusicPlayCardShape(
        tokens = tokens,
        radiusOverrideDp = (tokens.cornerRadiusDp * (SettingsDimensions.BannerCardCornerRadius.value / 16f)).coerceAtMost(32f),
    )
    Card(
        modifier = modifier
            .fillMaxWidth()
            .musicPlayHardShadow(shape = cardShape, enabled = tokens.hardShadowEnabled)
            .musicPlayCoverBorder(shape = cardShape, tokens = tokens),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = SettingsDimensions.CardElevation),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SettingsDimensions.BannerContentPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(SettingsDimensions.BannerIconSize)
                    .then(
                        if (tokens.pixelCornersEnabled) {
                            Modifier.musicPlayPixelSurface(
                                backgroundColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(
                                    alpha = SettingsDimensions.BannerIconBgAlpha,
                                ),
                                cornerRadiusDp = (tokens.cornerRadiusDp * 0.6f).coerceAtMost(8f),
                                tokens = tokens,
                            )
                        } else {
                            Modifier
                                .clip(CircleShape)
                                .background(
                                    MaterialTheme.colorScheme.onSecondaryContainer.copy(
                                        alpha = SettingsDimensions.BannerIconBgAlpha,
                                    ),
                                )
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.security),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(SettingsDimensions.BannerIconInnerSize),
                )
            }

            Spacer(modifier = Modifier.width(SettingsDimensions.BannerIconSpacing))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(SettingsDimensions.BannerColumnSpacing),
            ) {
                Text(
                    text = stringResource(R.string.permissions_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.permissions_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(
                        alpha = SettingsDimensions.BannerSubtitleAlpha,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(SettingsDimensions.BannerTextSpacing))

            MusicPlayButton(
                onClick = onRequestPermission,
                variant = MusicPlayButtonVariant.Primary,
                containerColor = MaterialTheme.colorScheme.onSecondaryContainer,
                contentColor = MaterialTheme.colorScheme.secondaryContainer,
                contentPadding = PaddingValues(
                    horizontal = SettingsDimensions.BannerButtonPaddingH,
                    vertical = SettingsDimensions.BannerButtonPaddingV,
                ),
            ) {
                Text(
                    text = stringResource(R.string.allow),
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
fun SettingsUpdateBanner(
    latestVersion: String,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val shape = rememberMusicPlayCardShape(
        tokens = tokens,
        radiusOverrideDp = (tokens.cornerRadiusDp * (SettingsDimensions.BannerCardCornerRadius.value / 16f)).coerceAtMost(32f),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .musicPlayClickable(onClick = onClick)
            .musicPlayHardShadow(shape = shape, enabled = tokens.hardShadowEnabled)
            .musicPlayGlassCard(
                shape = shape,
                backgroundColor = colors.glassBackground,
                borderColor = colors.glassBorder,
            )
            .clip(shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = SettingsDimensions.BannerContentPadding,
                    vertical = SettingsDimensions.BannerIconSpacing,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(SettingsDimensions.BannerIconSize)
                    .then(
                        if (tokens.pixelCornersEnabled) {
                            Modifier.musicPlayPixelSurface(
                                backgroundColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                    alpha = SettingsDimensions.BannerIconBgAlphaSoft,
                                ),
                                cornerRadiusDp = (tokens.cornerRadiusDp * 0.6f).coerceAtMost(8f),
                                tokens = tokens,
                            )
                        } else {
                            Modifier
                                .clip(CircleShape)
                                .background(
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                        alpha = SettingsDimensions.BannerIconBgAlphaSoft,
                                    ),
                                )
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.update),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(SettingsDimensions.BannerIconInnerSize),
                )
            }

            Spacer(modifier = Modifier.width(SettingsDimensions.BannerIconSpacing))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(SettingsDimensions.BannerColumnSpacing),
            ) {
                Text(
                    text = stringResource(R.string.new_version_available),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = if (latestVersion.startsWith("v", ignoreCase = true)) latestVersion else "v$latestVersion",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                        alpha = SettingsDimensions.BannerVersionAlpha,
                    ),
                    fontWeight = FontWeight.Medium,
                )
            }

            IconButton(onClick = onDismiss) {
                Icon(
                    painter = painterResource(R.drawable.close),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                        alpha = SettingsDimensions.BannerCloseAlpha,
                    ),
                    modifier = Modifier.size(SettingsDimensions.BannerCloseIconSize),
                )
            }
        }
    }
}
