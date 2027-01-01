/*
 * MusicPlay (2026) | Original work by Cineva Group
 * GPL-3.0 License | Contributors: see git history
 */


package com.cinevagroup.musicplay.ui.component

import androidx.annotation.RawRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface

@Composable
fun LottieView(
    @RawRes rawRes: Int,
    modifier: Modifier = Modifier,
    iterations: Int = LottieConstants.IterateForever,
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(rawRes))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = iterations,
    )
    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier,
    )
}

@Composable
fun MusicPlayEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    mood: MusicPlayMood = MusicPlayMood.Oops,
    subtitle: String? = null,
    @RawRes lottieRawRes: Int? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val pixelCorners = tokens.pixelCornersEnabled
    val cardShape = rememberMusicPlayCardShape(tokens)

    Box(
        contentAlignment = Alignment.Center,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 48.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (lottieRawRes != null) {
                LottieView(
                    rawRes = lottieRawRes,
                    modifier = Modifier.size(180.dp),
                )
            } else if (pixelCorners) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.42f)
                        .widthIn(min = 130.dp, max = 180.dp)
                        .aspectRatio(1f)
                        .musicPlayHardShadow(
                            shape = cardShape,
                            enabled = tokens.hardShadowEnabled,
                            offsetX = 3.dp,
                            offsetY = 3.dp,
                        )
                        .musicPlayPixelSurface(
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            borderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                                alpha = tokens.surfaceBorderAlpha.coerceIn(0.45f, 1f),
                            ),
                            borderWidth = tokens.borderWidthDp.coerceAtLeast(1f).dp,
                            tokens = tokens,
                        )
                        .padding(12.dp),
                ) {
                    MusicPlayMascot(
                        mood = mood,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                    )
                }
            } else {
                MusicPlayMascot(
                    mood = mood,
                    modifier = Modifier
                        .fillMaxWidth(0.42f)
                        .widthIn(min = 130.dp, max = 180.dp)
                        .aspectRatio(1f),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center,
                )
            }

            if (action != null) {
                Spacer(modifier = Modifier.height(16.dp))
                action()
            }
        }
    }
}
