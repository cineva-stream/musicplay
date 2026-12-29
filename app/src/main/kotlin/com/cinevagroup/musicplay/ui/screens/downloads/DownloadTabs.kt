/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.cinevagroup.musicplay.ui.screens.downloads

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.LocalAnimationsDisabled
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.settings.SettingsAnimations
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.MusicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface
import com.cinevagroup.musicplay.viewmodels.DownloadLibraryTab
import kotlin.math.roundToInt

@Composable
internal fun DownloadTabs(
    tabs: List<DownloadLibraryTab>,
    pagerState: PagerState,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (tabs.isEmpty()) return

    val colors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val shadowPad = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp
    val animationsDisabled = LocalAnimationsDisabled.current
    val selectedIndex = pagerState.currentPage.coerceIn(0, tabs.lastIndex)

    val indicatorOffset by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = if (animationsDisabled) {
            snap()
        } else {
            MaterialTheme.motionScheme.defaultSpatialSpec()
        },
        label = "downloadSegmentedPillOffset",
    )

    val itemHeight = 38.dp
    val outerRadiusDp = tokens.cornerRadiusDp.coerceAtMost(16f)
    val innerRadiusDp = (outerRadiusDp - 4f).coerceAtLeast(tokens.pixelStepDp)
    val outerShape = if (tokens.pixelCornersEnabled) {
        rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = outerRadiusDp)
    } else {
        CircleShape
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = SettingsDimensions.ScreenHorizontalPadding,
                vertical = 6.dp,
            )
            .padding(end = shadowPad, bottom = shadowPad)
            .musicPlayHardShadow(
                shape = outerShape,
                enabled = tokens.hardShadowEnabled,
                offsetX = 2.dp,
                offsetY = 2.dp,
            )
            .musicPlayGlassCard(
                shape = outerShape,
                backgroundColor = colors.glassBackground,
                borderColor = colors.glassBorder,
                position = MusicPlaySegmentPosition.Single,
                strokeWidth = SettingsDimensions.GlassBorderThickness,
            )
            .then(if (tokens.pixelCornersEnabled) Modifier else Modifier.clip(CircleShape)),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .height(itemHeight),
            contentAlignment = Alignment.CenterStart,
        ) {
            val tabWidth = maxWidth / tabs.size

            if (tokens.pixelCornersEnabled) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .offset { IntOffset((tabWidth.toPx() * indicatorOffset).roundToInt(), 0) }
                        .musicPlayPixelSurface(
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            borderColor = colors.glassBorder,
                            cornerRadiusDp = innerRadiusDp,
                            tokens = tokens,
                        ),
                )
            } else {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .offset { IntOffset((tabWidth.toPx() * indicatorOffset).roundToInt(), 0) },
                ) {}
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = index == selectedIndex
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = if (animationsDisabled) snap() else tween(150),
                        label = "downloadTabContentColor",
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .musicPlayClickable(
                                pressedScale = SettingsAnimations.PressScale,
                                onClick = { onSelect(index) },
                            )
                            .then(if (tokens.pixelCornersEnabled) Modifier else Modifier.clip(CircleShape))
                            .padding(horizontal = 10.dp),
                    ) {
                        Icon(
                            painter = painterResource(
                                if (tab == DownloadLibraryTab.DOWNLOADED) {
                                    R.drawable.offline
                                } else {
                                    R.drawable.download
                                },
                            ),
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                if (tab == DownloadLibraryTab.DOWNLOADED) {
                                    R.string.filter_downloaded
                                } else {
                                    R.string.download_in_progress
                                },
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
