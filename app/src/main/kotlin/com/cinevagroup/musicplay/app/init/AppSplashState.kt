/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.app.init

import androidx.activity.ComponentActivity
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import com.cinevagroup.musicplay.ui.component.splash.SplashRevealDurationMs
import com.cinevagroup.musicplay.utils.dataStore

data class AppSplashState(
    val splashEnabled: Boolean,
    val coldSplash: Boolean,
    val contentMounted: Boolean,
    val contentVisible: Boolean,
    val splashDone: Boolean,
    val contentAlpha: () -> Float,
    val onPrewarmStart: () -> Unit,
    val onBurstStart: () -> Unit,
    val onSplashDismiss: () -> Unit,
    val isReady: Boolean = true,
)

@Composable
fun rememberAppSplashState(
    activity: ComponentActivity,
    isReady: Boolean,
    disableAnimations: Boolean,
    onReadyChange: (Boolean) -> Unit,
): AppSplashState {
    val splashEnabled = !disableAnimations
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            activity.dataStore.data.first()
        }
        onReadyChange(true)
    }
    var coldSplash by remember(isReady) { mutableStateOf(splashEnabled) }
    var contentMounted by remember(isReady) { mutableStateOf(!splashEnabled) }
    var contentVisible by remember(isReady) { mutableStateOf(!coldSplash) }
    var splashDone by remember(isReady) { mutableStateOf(!splashEnabled) }
    LaunchedEffect(contentVisible, splashEnabled) {
        if (contentVisible && !splashEnabled) {
            splashDone = true
            SplashGate.onSplashDone()
        }
    }
    val contentAlphaState = animateFloatAsState(
        targetValue = if (contentVisible) 1f else 0f,
        animationSpec = tween(durationMillis = if (disableAnimations) 0 else SplashRevealDurationMs, easing = EaseOut),
        label = "splashContentAlpha",
    )

    return AppSplashState(
        splashEnabled = splashEnabled,
        coldSplash = coldSplash,
        contentMounted = contentMounted,
        contentVisible = contentVisible,
        splashDone = splashDone,
        contentAlpha = { contentAlphaState.value },
        onPrewarmStart = {
            contentMounted = true
        },
        onBurstStart = {
            contentMounted = true
            contentVisible = true
            coldSplash = false
        },
        onSplashDismiss = {
            splashDone = true
            SplashGate.onSplashDone()
        },
        isReady = isReady,
    )
}
