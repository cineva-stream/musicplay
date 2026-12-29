/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.LocalAnimationsDisabled
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.settings.SettingsAnimations
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface

@Composable
fun MusicPlayBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val cornerRadiusDp = (tokens.cornerRadiusDp * 0.7f).coerceAtMost(10f)
    val buttonShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = cornerRadiusDp)
    Box(
        modifier = modifier
            .size(36.dp)
            .musicPlayClickable(
                pressedScale = SettingsAnimations.PressScale,
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .then(
                if (tokens.pixelCornersEnabled) {
                    Modifier
                        .musicPlayHardShadow(
                            shape = buttonShape,
                            enabled = tokens.hardShadowEnabled,
                        )
                        .musicPlayPixelSurface(
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 1f),
                            borderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                                alpha = tokens.surfaceBorderAlpha.coerceIn(0f, 1f),
                            ),
                            borderWidth = tokens.borderWidthDp.dp,
                            cornerRadiusDp = cornerRadiusDp,
                            tokens = tokens,
                        )
                } else {
                    Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f))
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_right),
            contentDescription = null,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer(scaleX = -1f),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun MusicPlayTopBarTitle(
    visible: Boolean,
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleLarge,
) {
    val animationsDisabled = LocalAnimationsDisabled.current
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (animationsDisabled) {
            EnterTransition.None
        } else {
            fadeIn(animationSpec = tween(durationMillis = 220)) +
                slideInVertically(
                    animationSpec = tween(durationMillis = 220),
                    initialOffsetY = { it / 4 },
                )
        },
        exit = if (animationsDisabled) {
            ExitTransition.None
        } else {
            fadeOut(animationSpec = tween(durationMillis = 180)) +
                slideOutVertically(
                    animationSpec = tween(durationMillis = 180),
                    targetOffsetY = { it / 4 },
                )
        },
    ) {
        Text(
            text = text,
            style = style,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
