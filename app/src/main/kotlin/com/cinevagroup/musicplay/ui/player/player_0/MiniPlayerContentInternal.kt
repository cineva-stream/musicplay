/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.player.player_0

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.constants.MiniPlayerHeight
import com.cinevagroup.musicplay.ui.component.MarqueeText
import com.cinevagroup.musicplay.ui.haptics.rememberMusicPlayHaptics
import com.cinevagroup.musicplay.ui.player.player_0.buttons.MiniPlayerButtons
import com.cinevagroup.musicplay.ui.player.player_0.buttons.PlayerAction
import com.cinevagroup.musicplay.ui.state.PlayerUiState
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.SoftTextShadow
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder

@Composable
internal fun MiniPlayerContentInternal(
    state: PlayerUiState,
    expansionFractionProvider: () -> Float,
    playbackProgress: StateFlow<Long>,
    onAction: (PlayerAction) -> Unit,
    modifier: Modifier = Modifier,
    onMediaAreaClick: () -> Unit,
    backgroundColor: Color = Color.Unspecified,
    isVisible: Boolean = true,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = rememberMusicPlayHaptics()
    var progressMs by remember { mutableLongStateOf(playbackProgress.value) }

    LaunchedEffect(isVisible, playbackProgress, lifecycleOwner) {
        if (!isVisible) return@LaunchedEffect

        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            playbackProgress.collect { progressMs = it }
        }
    }

    val coverMorphState = LocalCoverMorphState.current
    val isAudible = state.isPlaying && state.isReady
    val tokens = LocalMusicPlayDesignTokens.current
    val colorScheme = MaterialTheme.colorScheme
    val miniCoverRadiusDp = (tokens.cornerRadiusDp * 0.7f).coerceAtMost(10f)
    val miniCoverShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = miniCoverRadiusDp)

    val effectiveBgColor = remember(backgroundColor, tokens.pixelCornersEnabled, state.gradientColor, colorScheme.surfaceContainer, colorScheme.surfaceContainerHigh) {
        when {
            backgroundColor != Color.Unspecified && backgroundColor != Color.Transparent -> {
                if (backgroundColor.alpha < 1f) backgroundColor.compositeOver(colorScheme.surfaceContainerHigh) else backgroundColor
            }
            tokens.pixelCornersEnabled && state.gradientColor != 0 -> {
                val raw = Color(state.gradientColor)
                if (raw.alpha < 1f) raw.compositeOver(colorScheme.surfaceContainer) else raw
            }
            else -> colorScheme.surfaceContainerHigh
        }
    }
    val isLightBg = effectiveBgColor.luminance() > 0.45f
    val targetTitleColor = if (isLightBg) {
        if (colorScheme.onSurface.luminance() < 0.45f) colorScheme.onSurface else Color(0xFF141414)
    } else {
        Color.White
    }
    val targetArtistColor = if (isLightBg) {
        if (colorScheme.onSurfaceVariant.luminance() < 0.50f) colorScheme.onSurfaceVariant else Color(0xCC141414)
    } else {
        Color(0xE6FFFFFF)
    }
    val targetIconColor = if (isLightBg) {
        if (colorScheme.onSurface.luminance() < 0.45f) colorScheme.onSurface else Color(0xFF141414)
    } else {
        Color.White
    }
    val titleColor by animateColorAsState(
        targetValue = targetTitleColor,
        animationSpec = tween(durationMillis = 260),
        label = "MiniPlayerTitleColor",
    )
    val artistColor by animateColorAsState(
        targetValue = targetArtistColor,
        animationSpec = tween(durationMillis = 260),
        label = "MiniPlayerArtistColor",
    )
    val iconColor by animateColorAsState(
        targetValue = targetIconColor,
        animationSpec = tween(durationMillis = 260),
        label = "MiniPlayerIconColor",
    )
    val targetProgressColor = if (isLightBg && colorScheme.primary.luminance() > 0.45f) {
        targetIconColor
    } else {
        colorScheme.primary
    }
    val progressColor by animateColorAsState(
        targetValue = targetProgressColor,
        animationSpec = tween(durationMillis = 260),
        label = "MiniPlayerProgressColor",
    )
    val textShadow = if (isLightBg) null else SoftTextShadow

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.click()
                    onMediaAreaClick()
                }
            )
            .padding(start = 12.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .then(
                    if (tokens.pixelCornersEnabled) {
                        Modifier.miniPlayerPixelSnake(
                            progressProvider = {
                                val duration = state.durationMs
                                if (duration > 0L) {
                                    (progressMs.toFloat() / duration).coerceIn(0f, 1f)
                                } else {
                                    0f
                                }
                            },
                            isPlaying = state.isPlaying,
                            isVisible = isVisible,
                        )
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center
        ) {
            if (!tokens.pixelCornersEnabled) {
                CircularWavyProgressIndicator(
                    progress = {
                        val duration = state.durationMs
                        if (duration > 0L) {
                            (progressMs.toFloat() / duration).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    color = progressColor,
                    trackColor = iconColor.copy(alpha = 0.14f),
                    waveSpeed = if (isAudible && isVisible) WavyProgressIndicatorDefaults.CircularWavelength else 0.dp,
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .aspectRatio(1f)
                    .graphicsLayer {
                        rotationZ = if (tokens.pixelCornersEnabled) 0f else (coverMorphState?.vinylRotationDeg?.invoke() ?: 0f)
                        alpha = if (coverMorphState?.isMorphActive() == true) 0f else 1f
                    }
                    .then(
                        if (tokens.pixelCornersEnabled) {
                            Modifier.musicPlayCoverBorder(
                                shape = miniCoverShape,
                                tokens = tokens,
                                cornerRadiusDp = miniCoverRadiusDp,
                                useTrueClip = true,
                            )
                        } else {
                            Modifier.clip(CircleShape)
                        },
                    )
            ) {
                val targetUrl = state.coverUrl.takeIf { it.isNotBlank() }
                Crossfade(
                    targetState = targetUrl,
                    animationSpec = tween(350),
                    label = "MiniCoverCrossfade"
                ) { url ->
                    if (url == null) {
                        Image(
                            painter = painterResource(id = state.placeholderResId),
                            contentDescription = stringResource(R.string.mini_album_art),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        val request = remember(url) {
                            ImageRequest.Builder(context)
                                .data(url)
                                .size(96)
                                .allowHardware(true)
                                .memoryCacheKey("mini:$url")
                                .diskCacheKey("mini:$url")
                                .build()
                        }
                        AsyncImage(
                            model = request,
                            contentDescription = stringResource(R.string.mini_album_art),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            error = painterResource(id = state.placeholderResId)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .graphicsLayer {
                    val t = (expansionFractionProvider() / 0.35f).coerceIn(0f, 1f)
                    translationX = -24.dp.toPx() * t
                }
                .padding(start = 16.dp, end = 12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            MarqueeText(
                text = state.title,
                style = TextStyle(
                    color = titleColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    shadow = textShadow
                ),
                maxLines = 1,
                isVisible = isVisible
            )

            MarqueeText(
                text = state.artist,
                style = TextStyle(
                    color = artistColor,
                    fontSize = 12.sp,
                    shadow = textShadow
                ),
                maxLines = 1,
                isVisible = isVisible
            )
        }

        MiniPlayerButtons(
            state = state,
            onAction = onAction,
            contentColor = targetIconColor,
            modifier = Modifier.graphicsLayer {
                val t = (expansionFractionProvider() / 0.35f).coerceIn(0f, 1f)
                translationX = 24.dp.toPx() * t
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CircleMiniPlayer(
    state: PlayerUiState,
    playbackProgress: StateFlow<Long>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pureBlack: Boolean = false,
    containerColor: Color = if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
    effectiveBackgroundColor: Color = containerColor,
    enabled: Boolean = true,
    isVisible: Boolean = true,
) {
    val context = LocalContext.current
    val haptics = rememberMusicPlayHaptics()
    var progressMs by remember { mutableLongStateOf(playbackProgress.value) }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(isVisible, playbackProgress, lifecycleOwner) {
        if (!isVisible) return@LaunchedEffect
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            playbackProgress.collect { progressMs = it }
        }
    }

    val rotationAnim = remember { Animatable(0f) }
    LaunchedEffect(state.isPlaying, isVisible) {
        if (state.isPlaying && isVisible) {
            var lastTimeNanos = System.nanoTime()
            while (isActive) {
                withFrameNanos { currentNanos ->
                    val dtSec = (currentNanos - lastTimeNanos) / 1_000_000_000f
                    lastTimeNanos = currentNanos
                    val degreesPerSec = 45f
                    (rotationAnim.value + dtSec * degreesPerSec) % 360f
                }.also { newAngle ->
                    rotationAnim.snapTo(newAngle)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .then(
                if (containerColor != Color.Transparent) {
                    Modifier.background(containerColor)
                } else {
                    Modifier
                },
            )
            .then(
                if (enabled) {
                    Modifier.clickable(onClick = {
                        haptics.click()
                        onClick()
                    })
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        val colorScheme = MaterialTheme.colorScheme
        val resolvedBg = if (effectiveBackgroundColor != Color.Unspecified && effectiveBackgroundColor != Color.Transparent) {
            effectiveBackgroundColor
        } else {
            colorScheme.surfaceContainerHigh
        }
        val isLightBg = resolvedBg.luminance() > 0.45f
        val circleTrackBase = if (isLightBg) {
            if (colorScheme.onSurface.luminance() < 0.45f) colorScheme.onSurface else Color(0xFF141414)
        } else {
            Color.White
        }
        val circleProgressColor = if (isLightBg && colorScheme.primary.luminance() > 0.45f) {
            circleTrackBase
        } else {
            colorScheme.primary
        }

        CircularWavyProgressIndicator(
            progress = {
                val duration = state.durationMs
                if (duration > 0L) {
                    (progressMs.toFloat() / duration).coerceIn(0f, 1f)
                } else {
                    0f
                }
            },
            modifier = Modifier.fillMaxSize(),
            color = circleProgressColor,
            trackColor = circleTrackBase.copy(alpha = 0.14f),
            waveSpeed = if (state.isPlaying && isVisible) WavyProgressIndicatorDefaults.CircularWavelength else 0.dp,
        )

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .graphicsLayer { rotationZ = rotationAnim.value },
        ) {
            if (state.isLoading) {
                val composition by com.airbnb.lottie.compose.rememberLottieComposition(
                    com.airbnb.lottie.compose.LottieCompositionSpec.RawRes(R.raw.lottie_player_loading)
                )
                val progress by com.airbnb.lottie.compose.animateLottieCompositionAsState(
                    composition = composition,
                    iterations = com.airbnb.lottie.compose.LottieConstants.IterateForever,
                )
                com.airbnb.lottie.compose.LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                val targetUrl = state.coverUrl.takeIf { it.isNotBlank() }
                if (targetUrl == null) {
                    Image(
                        painter = painterResource(id = state.placeholderResId),
                        contentDescription = stringResource(R.string.mini_album_art),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    val request = remember(targetUrl) {
                        ImageRequest.Builder(context)
                            .data(targetUrl)
                            .size(96)
                            .allowHardware(true)
                            .memoryCacheKey("mini:$targetUrl")
                            .diskCacheKey("mini:$targetUrl")
                            .build()
                    }
                    AsyncImage(
                        model = request,
                        contentDescription = stringResource(R.string.mini_album_art),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        error = painterResource(id = state.placeholderResId),
                    )
                }
            }
        }
    }
}