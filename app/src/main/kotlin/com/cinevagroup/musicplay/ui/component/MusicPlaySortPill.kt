/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.LocalAnimationsDisabled
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.constants.PlaylistSongSortType
import com.cinevagroup.musicplay.constants.PlaylistSortType
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.TestThemeWrapper
import com.cinevagroup.musicplay.ui.theme.ThemePreviews
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow

@Composable
fun MusicPlaySortPill(
    sortTypeLabel: String,
    sortDescending: Boolean,
    onSortTypeClick: () -> Unit,
    onSortDescendingToggle: () -> Unit,
    modifier: Modifier = Modifier,
    showSortDirection: Boolean = true,
) {
    val animationsDisabled = LocalAnimationsDisabled.current
    val rotationState = animateFloatAsState(
        targetValue = if (sortDescending) 0f else 180f,
        animationSpec = if (animationsDisabled) {
            snap()
        } else {
            spring(dampingRatio = 0.62f, stiffness = 320f)
        },
        label = "musicPlaySortPillDirection",
    )

    val hasArtworkSurface = LocalArtworkSurfaceColor.current != null
    val musicPlayColors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val pillShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = 20f)
    val directionShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = 16f)
    val pillBackground =
        if (hasArtworkSurface) {
            musicPlayColors.artworkGlassBackground
        } else {
            musicPlayColors.glassBackground
        }
    val pillBorder =
        if (hasArtworkSurface) {
            musicPlayColors.artworkGlassBorder
        } else {
            musicPlayColors.glassBorder
        }

    Row(
        modifier = modifier
            .height(40.dp)
            .musicPlayHardShadow(
                shape = pillShape,
                enabled = tokens.hardShadowEnabled,
                offsetX = 2.dp,
                offsetY = 2.dp,
            )
            .musicPlayGlassCard(
                shape = pillShape,
                backgroundColor = pillBackground,
                borderColor = pillBorder,
            )
            .clip(pillShape)
            .padding(start = 14.dp, end = if (showSortDirection) 4.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .musicPlayClickable(
                    pressedScale = 0.975f,
                    onClick = onSortTypeClick,
                )
                .clip(pillShape)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = sortTypeLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Icon(
                painter = painterResource(R.drawable.expand_more),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
        }

        if (showSortDirection) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .musicPlayClickable(onClick = onSortDescendingToggle)
                    .clip(directionShape)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                        shape = directionShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_downward),
                    contentDescription = stringResource(
                        if (sortDescending) {
                            R.string.sort_order_descending
                        } else {
                            R.string.sort_order_ascending
                        },
                    ),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer { rotationZ = rotationState.value },
                )
            }
        }
    }
}

@Composable
inline fun <reified T : Enum<T>> MusicPlaySortHeader(
    sortType: T,
    sortDescending: Boolean,
    crossinline onSortTypeChange: (T) -> Unit,
    noinline onSortDescendingChange: (Boolean) -> Unit,
    crossinline sortTypeText: (T) -> Int,
    modifier: Modifier = Modifier,
    showDescending: Boolean? = true,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val allowDescending = when (sortType) {
        is PlaylistSongSortType -> sortType != PlaylistSongSortType.CUSTOM
        is PlaylistSortType -> sortType != PlaylistSortType.CUSTOM
        else -> true
    }
    val showSortDirection = showDescending == true && allowDescending

    Box(modifier = modifier.padding(vertical = 8.dp)) {
        MusicPlaySortPill(
            sortTypeLabel = stringResource(sortTypeText(sortType)),
            sortDescending = sortDescending,
            onSortTypeClick = { menuExpanded = true },
            onSortDescendingToggle = { onSortDescendingChange(!sortDescending) },
            showSortDirection = showSortDirection,
        )

        MusicPlayDropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier.widthIn(min = 172.dp),
        ) {
            enumValues<T>().forEach { type ->
                MusicPlayDropdownMenuItem(
                    text = stringResource(sortTypeText(type)),
                    selected = sortType == type,
                    onClick = {
                        onSortTypeChange(type)
                        menuExpanded = false
                    },
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun MusicPlaySortPillPreview() {
    TestThemeWrapper {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MusicPlaySortPill(
                sortTypeLabel = "Date added",
                sortDescending = true,
                onSortTypeClick = {},
                onSortDescendingToggle = {},
            )
            MusicPlaySortPill(
                sortTypeLabel = "Name",
                sortDescending = false,
                onSortTypeClick = {},
                onSortDescendingToggle = {},
            )
        }
    }
}
