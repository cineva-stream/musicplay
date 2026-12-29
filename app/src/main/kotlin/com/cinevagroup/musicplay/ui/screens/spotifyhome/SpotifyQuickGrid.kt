/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.spotifyhome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.scrollCurveItem
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelClippedCover
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import coil3.request.ImageRequest
import coil3.request.allowHardware

@Composable
internal fun <T> SpotifyQuickGrid(
    items: List<T>,
    maxItems: Int = 8,
    columns: Int = 2,
    itemContent: @Composable (T) -> Unit
) {
    val displayItems = items.take(maxItems)
    if (displayItems.isEmpty()) return

    val rows = displayItems.chunked(columns)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        rows.forEachIndexed { rowIndex, rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowItems.forEach { item ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        itemContent(item)
                    }
                }
                val emptyCells = columns - rowItems.size
                repeat(emptyCells) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            if (rowIndex < rows.lastIndex) {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
internal fun SpotifyQuickGridCell(
    title: String,
    imageUrl: String?,
    onClick: () -> Unit,
    isArtist: Boolean,
    transformKey: String? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val tokens = LocalMusicPlayDesignTokens.current
    val musicPlayColors = LocalMusicPlayColors.current
    val cardRadius = (tokens.cornerRadiusDp * (SettingsDimensions.BadgeCornerRadius.value / 16f)).coerceAtMost(32f)
    val cardShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = cardRadius)

    val imageRequest = remember(imageUrl) {
        val sizePx = with(density) { 56.dp.roundToPx() }
        ImageRequest.Builder(context)
            .data(imageUrl)
            .size(sizePx, sizePx)
            .allowHardware(true)
            .build()
    }

    val artworkShape =
        if (isArtist) {
            CircleShape
        } else {
            RoundedCornerShape(
                topStart = SettingsDimensions.BadgeCornerRadius,
                bottomStart = SettingsDimensions.BadgeCornerRadius,
            )
        }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .scrollCurveItem()
            .musicPlayClickable(
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .musicPlayHardShadow(shape = cardShape, enabled = tokens.hardShadowEnabled)
            .musicPlayGlassCard(
                shape = cardShape,
                backgroundColor = if (tokens.pixelCornersEnabled) {
                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 1f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f)
                },
                borderColor = musicPlayColors.glassBorder,
                strokeWidth = SettingsDimensions.GlassBorderThickness,
            )
            .then(if (tokens.pixelCornersEnabled) Modifier else Modifier.clip(cardShape)),
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(56.dp)
                .containerTransformSource(
                    key = transformKey,
                    cornerRadius = cardRadius.dp,
                    coverUrl = imageUrl,
                    isCircle = isArtist,
                )
                .then(
                    if (tokens.pixelCornersEnabled && !isArtist) {
                        Modifier.musicPlayPixelClippedCover(
                            cornerRadiusDp = cardRadius,
                            tokens = tokens,
                        )
                    } else {
                        Modifier.clip(artworkShape)
                    },
                ),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}