/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.cinevagroup.musicplay.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinevagroup.musicplay.designsystem.R
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface

@Composable
fun StarDialog(
    onDismissRequest: () -> Unit,
    onSupport: () -> Unit,
    onLater: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current

    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh

    MusicPlayPopupSheet(
        visible = true,
        onDismiss = onDismissRequest,
        containerColor = surfaceColor,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = stringResource(R.string.support_development_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = stringResource(
                    R.string.support_development_message,
                    stringResource(R.string.app_name),
                ),
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(4.dp))

            val tokens = LocalMusicPlayDesignTokens.current
            val primaryRadiusDp = tokens.cornerRadiusDp
            val secondaryRadiusDp = (tokens.cornerRadiusDp * (14f / 16f)).coerceAtMost(32f)
            val primaryShape = rememberMusicPlayCardShape(tokens = tokens)
            val secondaryShape = rememberMusicPlayCardShape(
                tokens = tokens,
                radiusOverrideDp = secondaryRadiusDp,
            )
            val secondaryBorderAlpha = (0.45f * (tokens.surfaceBorderAlpha / 0.22f)).coerceIn(0f, 1f)

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .musicPlayClickable {
                        uriHandler.openUri("https://github.com/cineva-stream/MusicPlay")
                        onSupport()
                    }
                    .musicPlayHardShadow(shape = primaryShape, enabled = tokens.hardShadowEnabled)
                    .then(
                        if (tokens.pixelCornersEnabled) {
                            Modifier.musicPlayPixelSurface(
                                backgroundColor = MaterialTheme.colorScheme.primary,
                                borderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                                    alpha = tokens.surfaceBorderAlpha.coerceIn(0f, 1f),
                                ),
                                borderWidth = tokens.borderWidthDp.dp,
                                cornerRadiusDp = primaryRadiusDp,
                                tokens = tokens,
                            )
                        } else {
                            Modifier
                                .clip(primaryShape)
                                .background(MaterialTheme.colorScheme.primary)
                        },
                    ),
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.star),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.support_development_star),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .musicPlayClickable { onLater() }
                    .musicPlayHardShadow(shape = secondaryShape, enabled = tokens.hardShadowEnabled)
                    .then(
                        if (tokens.pixelCornersEnabled) {
                            Modifier.musicPlayPixelSurface(
                                backgroundColor = surfaceColor,
                                borderColor = MaterialTheme.colorScheme.outline.copy(alpha = secondaryBorderAlpha),
                                borderWidth = tokens.borderWidthDp.dp,
                                cornerRadiusDp = secondaryRadiusDp,
                                tokens = tokens,
                            )
                        } else {
                            Modifier
                                .clip(secondaryShape)
                                .then(
                                    if (tokens.borderWidthDp > 0f && secondaryBorderAlpha > 0f) {
                                        Modifier.border(
                                            width = tokens.borderWidthDp.dp,
                                            color = MaterialTheme.colorScheme.outline.copy(alpha = secondaryBorderAlpha),
                                            shape = secondaryShape,
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                        },
                    ),
            ) {
                Text(
                    text = stringResource(R.string.later),
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
