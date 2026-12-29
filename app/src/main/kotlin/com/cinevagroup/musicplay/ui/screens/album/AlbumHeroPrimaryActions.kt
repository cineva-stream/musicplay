/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.album

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.component.musicPlayFavoritePainter
import com.cinevagroup.musicplay.db.entities.AlbumWithSongs
import com.cinevagroup.musicplay.ui.component.LocalArtworkAccentColor
import com.cinevagroup.musicplay.ui.component.MusicPlayPlayActionButton
import com.cinevagroup.musicplay.ui.component.rememberArtworkPlayButtonColors
import com.cinevagroup.musicplay.ui.settings.SettingsAnimations
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.utils.HeaderDownloadProgressIndicator
import com.cinevagroup.musicplay.ui.utils.HeaderDownloadState
import com.cinevagroup.musicplay.utils.makeTimeString

@Composable
internal fun AlbumHeroLikeButton(
    albumWithSongs: AlbumWithSongs,
    actions: AlbumActions,
    modifier: Modifier = Modifier,
) {
    val isBookmarked = albumWithSongs.album.bookmarkedAt != null
    val likeContentDescription =
        stringResource(
            if (isBookmarked) R.string.subscribed else R.string.subscribe,
        )
    val musicPlayColors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val buttonShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = 24f)
    val artworkAccent = LocalArtworkAccentColor.current?.value
    val likeBg =
        if (isBookmarked) {
            artworkAccent?.copy(alpha = 0.24f) ?: MaterialTheme.colorScheme.primaryContainer
        } else {
            musicPlayColors.artworkGlassBackground
        }
    val likeFg =
        if (isBookmarked) {
            artworkAccent ?: MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    Box(
        modifier =
            modifier
                .size(48.dp)
                .musicPlayClickable(
                    pressedScale = SettingsAnimations.PressScale,
                    onClick = { actions.onLike() },
                )
                .musicPlayHardShadow(
                    shape = buttonShape,
                    enabled = tokens.hardShadowEnabled,
                    offsetX = 2.dp,
                    offsetY = 2.dp,
                )
                .musicPlayGlassCard(
                    shape = buttonShape,
                    backgroundColor = likeBg,
                    borderColor = musicPlayColors.artworkGlassBorder,
                )
                .clip(buttonShape)
                .semantics(mergeDescendants = true) {
                    contentDescription = likeContentDescription
                    role = Role.Checkbox
                    toggleableState = ToggleableState(isBookmarked)
                },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = musicPlayFavoritePainter(isLiked = isBookmarked),
            contentDescription = null,
            tint = likeFg,
            modifier = Modifier.size(SettingsDimensions.RowIconInnerSize),
        )
    }
}

@Composable
internal fun RowScope.AlbumHeroPlayButton(
    actions: AlbumActions,
    isCollectionPlaying: Boolean = false,
    onPlayClick: () -> Unit = actions.onPlay,
    modifier: Modifier = Modifier,
) {
    val (playBg, playFg) = rememberArtworkPlayButtonColors()
    MusicPlayPlayActionButton(
        onClick = onPlayClick,
        containerColor = playBg,
        contentColor = playFg,
        isPlaying = isCollectionPlaying,
        modifier = modifier.weight(1f),
    )
}
