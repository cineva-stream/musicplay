/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.home.effects

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.constants.HomeBackgroundStyle
import com.cinevagroup.musicplay.ui.component.MusicPlayAmbientCanvas
import com.cinevagroup.musicplay.ui.component.MusicPlayCanvasPreset
import com.cinevagroup.musicplay.ui.component.splash.ParticleBackdrop

data class HomeBackgroundSettings(
    val style: HomeBackgroundStyle = HomeBackgroundStyle.PARTICLES,
    val parallaxEnabled: Boolean = true,
    val parallaxSensitivity: Float = 0.6f,
    val brightness: Float = 0.5f,
    val dotGridWave: Boolean = false,
)

val LocalHomeBackgroundStyle = compositionLocalOf { HomeBackgroundSettings() }

@Composable
fun ScreenBackground(modifier: Modifier = Modifier, isVisible: Boolean = true) {
    val homeBackground = LocalHomeBackgroundStyle.current

    if (homeBackground.style == HomeBackgroundStyle.OFF || !isVisible) {
        return
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .drawWithContent {
                    drawContent()
            }
    ) {
        when (homeBackground.style) {
            HomeBackgroundStyle.TONAL -> {
                HomePremiumBackground(
                    blobColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(430.dp)
                        .align(Alignment.TopCenter)
                )
            }
            HomeBackgroundStyle.CIRCLES -> {
                CirclesBackground(
                    parallaxEnabled = homeBackground.parallaxEnabled,
                    parallaxSensitivity = homeBackground.parallaxSensitivity,
                    brightness = homeBackground.brightness,
                    isVisible = true,
                )
            }
            HomeBackgroundStyle.RINGS -> {
                RingsBackground(
                    parallaxEnabled = homeBackground.parallaxEnabled,
                    parallaxSensitivity = homeBackground.parallaxSensitivity,
                    brightness = homeBackground.brightness,
                    isVisible = true,
                )
            }
            HomeBackgroundStyle.MESH -> {
                MeshBackground(
                    parallaxEnabled = homeBackground.parallaxEnabled,
                    parallaxSensitivity = homeBackground.parallaxSensitivity,
                    brightness = homeBackground.brightness,
                    isVisible = true,
                )
            }
            HomeBackgroundStyle.GRID -> {
                GridBackground(
                    parallaxEnabled = homeBackground.parallaxEnabled,
                    parallaxSensitivity = homeBackground.parallaxSensitivity,
                    brightness = homeBackground.brightness,
                    isVisible = true,
                )
            }
            HomeBackgroundStyle.PARTICLES -> {
                ParticleBackdrop(
                    isVisible = true,
                    brightness = homeBackground.brightness,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            HomeBackgroundStyle.SNOW -> {
                SnowBackground(
                    parallaxEnabled = homeBackground.parallaxEnabled,
                    parallaxSensitivity = homeBackground.parallaxSensitivity,
                    brightness = homeBackground.brightness,
                    isVisible = true,
                )
            }
            HomeBackgroundStyle.SPACE -> {
                SpaceBackground(
                    parallaxEnabled = homeBackground.parallaxEnabled,
                    parallaxSensitivity = homeBackground.parallaxSensitivity,
                    brightness = homeBackground.brightness,
                    isVisible = true,
                )
            }
            HomeBackgroundStyle.LAVA -> {
                LavaBackground(
                    parallaxEnabled = homeBackground.parallaxEnabled,
                    parallaxSensitivity = homeBackground.parallaxSensitivity,
                    brightness = homeBackground.brightness,
                    isVisible = true,
                )
            }
            HomeBackgroundStyle.AURORA_FIELD,
            HomeBackgroundStyle.PIXEL_SNOW,
            HomeBackgroundStyle.AURORA_SNOW,
            HomeBackgroundStyle.DOT_GRID -> {
                val preset = when (homeBackground.style) {
                    HomeBackgroundStyle.AURORA_FIELD -> MusicPlayCanvasPreset.AuroraField
                    HomeBackgroundStyle.PIXEL_SNOW -> MusicPlayCanvasPreset.PixelSnow
                    HomeBackgroundStyle.AURORA_SNOW -> MusicPlayCanvasPreset.AuroraSnow
                    else -> MusicPlayCanvasPreset.DotGrid
                }
                MusicPlayAmbientCanvas(
                    preset = preset,
                    isPlaying = true,
                    pureBlack = MaterialTheme.colorScheme.background == Color.Black,
                    isObscured = !isVisible,
                    modifier = Modifier.fillMaxSize(),
                    brightness = homeBackground.brightness,
                    dotGridWave = homeBackground.dotGridWave,
                )
            }
        }
    }
}