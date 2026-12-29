/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens

@Composable
fun musicPlayFavoriteIconRes(
    isLiked: Boolean,
    usePlayerStyle: Boolean = false,
): Int {
    val tokens = LocalMusicPlayDesignTokens.current
    return when {
        tokens.pixelCornersEnabled -> if (isLiked) {
            R.drawable.ic_favorite_pixel
        } else {
            R.drawable.ic_favorite_border_pixel
        }

        usePlayerStyle -> if (isLiked) {
            R.drawable.ic_heart_filled
        } else {
            R.drawable.ic_heart_outline
        }

        else -> if (isLiked) {
            R.drawable.favorite
        } else {
            R.drawable.favorite_border
        }
    }
}

@Composable
fun musicPlayFavoritePainter(
    isLiked: Boolean,
    usePlayerStyle: Boolean = false,
): Painter = painterResource(id = musicPlayFavoriteIconRes(isLiked = isLiked, usePlayerStyle = usePlayerStyle))
