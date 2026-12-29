/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 * Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.menu

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.cinevagroup.musicplay.constants.ListThumbnailSize
import com.cinevagroup.musicplay.constants.ThumbnailCornerRadius
import com.cinevagroup.musicplay.spotify.Spotify
import com.cinevagroup.musicplay.spotify.SpotifyLibraryRepository
import com.cinevagroup.musicplay.spotify.auth.SpotifyAuthManager
import com.cinevagroup.musicplay.ui.component.ItemThumbnail
import com.cinevagroup.musicplay.ui.component.ListItem
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayArtistShape
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.utils.resize


@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface SpotifyMenusEntryPoint {
    fun spotifyLibraryRepository(): SpotifyLibraryRepository
}

internal suspend fun <T> spotifyResultWithTokenRetry(
    context: Context,
    block: suspend () -> Result<T>,
): Result<T> {
    val first = block()
    val error = first.exceptionOrNull()
    if ((error as? Spotify.SpotifyException)?.statusCode != 401) return first
    val refreshed = SpotifyAuthManager.get(context).refreshAccessToken()
    return if (refreshed.isSuccess) block() else first
}


@Composable
internal fun SpotifyMenuHeader(
    title: String,
    subtitle: String?,
    thumbnailUrl: String?,
    placeholderIconRes: Int,
    isCircular: Boolean = false,
    trailingContent: @Composable () -> Unit = {},
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val headerShape = rememberMusicPlayCardShape(
        tokens = tokens,
        radiusOverrideDp = (tokens.cornerRadiusDp * (28f / 16f)).coerceAtMost(32f),
    )
    val thumbShape = if (isCircular) {
        rememberMusicPlayArtistShape(tokens)
    } else {
        rememberMusicPlayCardShape(
            tokens = tokens,
            radiusOverrideDp = (tokens.cornerRadiusDp * (ThumbnailCornerRadius.value / 16f)).coerceAtMost(32f),
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .musicPlayGlassCard(shape = headerShape),
    ) {
        ListItem(
            title = title,
            subtitle = subtitle,
            thumbnailContent = {
                ItemThumbnail(
                    thumbnailUrl = thumbnailUrl?.resize(200, 200),
                    isActive = false,
                    isPlaying = false,
                    shape = thumbShape,
                    placeholderIconRes = placeholderIconRes,
                    useTrueClip = isCircular && tokens.pixelCornersEnabled,
                    modifier = Modifier.size(ListThumbnailSize),
                )
            },
            trailingContent = { trailingContent() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
        )
    }
}

@Composable
internal fun MenuActionIcon(resId: Int) {
    Icon(
        painter = painterResource(resId),
        contentDescription = null,
        modifier = Modifier.size(28.dp),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
internal fun spotifyMenuContentPadding(): PaddingValues =
    PaddingValues(
        start = 0.dp,
        top = 0.dp,
        end = 0.dp,
        bottom = 8.dp + WindowInsets.systemBars.asPaddingValues().calculateBottomPadding(),
    )

internal fun shareUrl(context: Context, url: String) {
    val intent = Intent().apply {
        action = Intent.ACTION_SEND
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, url)
    }
    context.startActivity(Intent.createChooser(intent, null))
}
