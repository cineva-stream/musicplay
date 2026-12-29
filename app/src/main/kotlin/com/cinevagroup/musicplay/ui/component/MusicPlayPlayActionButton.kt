// MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License

package com.cinevagroup.musicplay.ui.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.settings.SettingsAnimations
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface

@Composable
fun MusicPlayPlayActionButton(
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    label: String? = null,
    iconSize: Dp = 24.dp,
    enabled: Boolean = true,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val playRadiusDp = 24f
    val playShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = playRadiusDp)

    Box(
        modifier =
            modifier
                .height(48.dp)
                .musicPlayClickable(
                    enabled = enabled,
                    pressedScale = SettingsAnimations.PressScale,
                    onClick = onClick,
                )
                .musicPlayHardShadow(
                    shape = playShape,
                    enabled = tokens.hardShadowEnabled,
                    offsetX = 2.dp,
                    offsetY = 2.dp,
                )
                .then(
                    if (tokens.pixelCornersEnabled) {
                        Modifier.musicPlayPixelSurface(
                            backgroundColor = containerColor,
                            borderColor =
                                MaterialTheme.colorScheme.outlineVariant.copy(
                                    alpha = tokens.surfaceBorderAlpha.coerceIn(0f, 1f),
                                ),
                            borderWidth = tokens.borderWidthDp.dp,
                            cornerRadiusDp = playRadiusDp,
                            tokens = tokens,
                        )
                    } else {
                        Modifier
                            .clip(playShape)
                            .background(
                                color = containerColor,
                                shape = playShape,
                            )
                            .then(
                                if (tokens.hardShadowEnabled) {
                                    Modifier.musicPlayCoverBorder(shape = playShape, tokens = tokens)
                                } else {
                                    Modifier
                                },
                            )
                    },
                )
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                },
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = isPlaying,
            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
            label = "play_action_state",
        ) { playing ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
            ) {
                Icon(
                    painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(iconSize),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label ?: stringResource(if (playing) R.string.widget_pause else R.string.play),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
