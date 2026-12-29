/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.cinevagroup.musicplay.designsystem.R

enum class MusicPlayMood(@DrawableRes val drawableRes: Int) {
    Chill(R.drawable.musicplay_chill),
    Alert(R.drawable.musicplay_alert),
    Stress(R.drawable.musicplay_stress),
    Panic(R.drawable.musicplay_panic),
    Oops(R.drawable.musicplay_oops),
    Search(R.drawable.musicplay_search),
    NoInternet(R.drawable.musicplay_no_internet),
    NoMusic(R.drawable.musicplay_nmusic),
    Thinking(R.drawable.musicplay_thinking),
    Welcome(R.drawable.musicplay_welcome)
}

@Composable
fun MusicPlayMascot(
    mood: MusicPlayMood,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
) {
    Image(
        painter = painterResource(mood.drawableRes),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
    )
}
