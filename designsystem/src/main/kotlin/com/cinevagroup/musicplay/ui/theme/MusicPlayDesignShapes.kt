/* MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License */

package com.cinevagroup.musicplay.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Composable
fun rememberMusicPlayCardShape(
    tokens: MusicPlayDesignTokens = LocalMusicPlayDesignTokens.current,
    radiusOverrideDp: Float? = null,
): Shape {
    val radius = radiusOverrideDp ?: tokens.cornerRadiusDp
    val pixelCorners = tokens.pixelCornersEnabled
    return remember(radius, pixelCorners) {
        if (pixelCorners) {
            MusicPlayPixelRectShape(radius, radius, radius, radius)
        } else {
            RoundedCornerShape(radius.dp)
        }
    }
}

@Composable
fun rememberMusicPlayArtistShape(
    tokens: MusicPlayDesignTokens = LocalMusicPlayDesignTokens.current,
): Shape {
    val radius = tokens.artistCornerRadiusDp
    val pixelCorners = tokens.pixelCornersEnabled
    return remember(radius, pixelCorners) {
        when {
            !pixelCorners && radius >= MusicPlayDesignTokens.ARTIST_CIRCLE_THRESHOLD_DP -> CircleShape
            pixelCorners -> MusicPlayPixelRectShape(radius, radius, radius, radius)
            else -> RoundedCornerShape(radius.dp)
        }
    }
}

@Composable
fun rememberMusicPlayGroupedShape(
    position: MusicPlaySegmentPosition,
    tokens: MusicPlayDesignTokens = LocalMusicPlayDesignTokens.current,
    radiusOverrideDp: Float? = null,
    horizontal: Boolean = false,
    alwaysSegmented: Boolean = false,
): Shape {
    val outer = radiusOverrideDp ?: tokens.cornerRadiusDp
    val cornerRadiusDp = tokens.cornerRadiusDp
    val grouped = alwaysSegmented || tokens.cardSpacingDp <= 0.01f
    val pixelCorners = tokens.pixelCornersEnabled
    return remember(position, outer, cornerRadiusDp, grouped, alwaysSegmented, pixelCorners, horizontal) {
        val inner = if (!grouped) {
            outer
        } else {
            (6f * (cornerRadiusDp / 16f)).coerceIn(0f, outer)
        }

        val topStart: Float
        val topEnd: Float
        val bottomEnd: Float
        val bottomStart: Float

        if (!grouped || position == MusicPlaySegmentPosition.Single) {
            topStart = outer
            topEnd = outer
            bottomEnd = outer
            bottomStart = outer
        } else if (horizontal) {
            when (position) {
                MusicPlaySegmentPosition.First -> {
                    topStart = outer
                    topEnd = inner
                    bottomEnd = inner
                    bottomStart = outer
                }
                MusicPlaySegmentPosition.Middle -> {
                    topStart = inner
                    topEnd = inner
                    bottomEnd = inner
                    bottomStart = inner
                }
                MusicPlaySegmentPosition.Last -> {
                    topStart = inner
                    topEnd = outer
                    bottomEnd = outer
                    bottomStart = inner
                }
                MusicPlaySegmentPosition.Single -> {
                    topStart = outer
                    topEnd = outer
                    bottomEnd = outer
                    bottomStart = outer
                }
            }
        } else {
            when (position) {
                MusicPlaySegmentPosition.First -> {
                    topStart = outer
                    topEnd = outer
                    bottomEnd = inner
                    bottomStart = inner
                }
                MusicPlaySegmentPosition.Middle -> {
                    topStart = inner
                    topEnd = inner
                    bottomEnd = inner
                    bottomStart = inner
                }
                MusicPlaySegmentPosition.Last -> {
                    topStart = inner
                    topEnd = inner
                    bottomEnd = outer
                    bottomStart = outer
                }
                MusicPlaySegmentPosition.Single -> {
                    topStart = outer
                    topEnd = outer
                    bottomEnd = outer
                    bottomStart = outer
                }
            }
        }

        if (pixelCorners) {
            MusicPlayPixelRectShape(
                topStartDp = topStart,
                topEndDp = topEnd,
                bottomEndDp = bottomEnd,
                bottomStartDp = bottomStart,
            )
        } else {
            RoundedCornerShape(
                topStart = topStart.dp,
                topEnd = topEnd.dp,
                bottomEnd = bottomEnd.dp,
                bottomStart = bottomStart.dp,
            )
        }
    }
}
