/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.settings.account.providers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.component.MusicPlayAlertDialog
import com.cinevagroup.musicplay.ui.component.MusicPlayButton
import com.cinevagroup.musicplay.ui.component.MusicPlayButtonVariant
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow

@Composable
internal fun LoginChoiceDialog(
    onDismissRequest: () -> Unit,
    onBrowserLogin: () -> Unit,
    onAdvancedLogin: () -> Unit,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val optionShape = rememberMusicPlayCardShape(
        tokens = tokens,
        radiusOverrideDp = tokens.cornerRadiusDp.coerceAtMost(16f),
    )
    val shadowPad = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 2.dp else 0.dp
    val clipModifier = if (tokens.pixelCornersEnabled) Modifier else Modifier.clip(optionShape)

    MusicPlayAlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(text = stringResource(R.string.login))
        },
        text = {
            Column(
                modifier = Modifier.padding(end = shadowPad, bottom = shadowPad),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val primaryContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .musicPlayClickable(onClick = onBrowserLogin)
                        .musicPlayHardShadow(
                            shape = optionShape,
                            enabled = tokens.hardShadowEnabled,
                            offsetX = 2.dp,
                            offsetY = 2.dp,
                        )
                        .musicPlayGlassCard(
                            shape = optionShape,
                            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                        )
                        .then(clipModifier)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    CompositionLocalProvider(LocalContentColor provides primaryContentColor) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.login),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.login),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = stringResource(R.string.login_provider_youtube_browser),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = primaryContentColor.copy(alpha = 0.75f),
                                )
                            }
                        }
                    }
                }

                val secondaryContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .musicPlayClickable(onClick = onAdvancedLogin)
                        .musicPlayHardShadow(
                            shape = optionShape,
                            enabled = tokens.hardShadowEnabled,
                            offsetX = 2.dp,
                            offsetY = 2.dp,
                        )
                        .musicPlayGlassCard(
                            shape = optionShape,
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                        .then(clipModifier)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    CompositionLocalProvider(LocalContentColor provides secondaryContentColor) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.token),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.advanced_login),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = stringResource(R.string.token_adv_login_description),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = secondaryContentColor.copy(alpha = 0.75f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            MusicPlayButton(
                onClick = onDismissRequest,
                variant = MusicPlayButtonVariant.Secondary,
            ) {
                Text(text = stringResource(R.string.cancel))
            }
        },
    )
}
