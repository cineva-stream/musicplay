/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.constants.ListThumbnailSize
import com.cinevagroup.musicplay.constants.MusicPlayThumbnailCornerRadius
import com.cinevagroup.musicplay.innertube.pages.SearchSummary
import com.cinevagroup.musicplay.spotify.SpotifyMapper
import com.cinevagroup.musicplay.spotify.models.SpotifyAlbum
import com.cinevagroup.musicplay.spotify.models.SpotifyArtist
import com.cinevagroup.musicplay.spotify.models.SpotifyPlaylist
import com.cinevagroup.musicplay.spotify.models.SpotifyTrack
import com.cinevagroup.musicplay.ui.component.ItemExplicitBadge
import com.cinevagroup.musicplay.ui.component.ItemSpotifySourceBadge
import com.cinevagroup.musicplay.ui.component.ItemThumbnail
import com.cinevagroup.musicplay.ui.component.ListItem
import com.cinevagroup.musicplay.ui.component.MusicPlayButton
import com.cinevagroup.musicplay.ui.component.MusicPlayButtonVariant
import com.cinevagroup.musicplay.ui.component.MusicPlayEmptyState
import com.cinevagroup.musicplay.ui.component.MusicPlayMood
import com.cinevagroup.musicplay.ui.component.shimmer.ListItemPlaceHolder
import com.cinevagroup.musicplay.ui.component.shimmer.ShimmerHost
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.MusicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayArtistShape
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayCombinedClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.utils.joinByBullet
import com.cinevagroup.musicplay.utils.makeTimeString

@Composable
internal fun OnlineSearchSectionHeader(
    summary: SearchSummary,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier.padding(
                horizontal = SettingsDimensions.ScreenHorizontalPadding,
                vertical = SettingsDimensions.SpaceM,
            ),
    ) {
        Box(
            modifier =
                Modifier
                    .width(3.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.primary),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text =
                when {
                    summary.isTopResults -> stringResource(R.string.top_results)
                    summary.title.isBlank() -> stringResource(R.string.search_section_other)
                    else -> summary.title
                },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
internal fun OnlineSearchLoadingBlock() {
    ShimmerHost {
        repeat(3) {
            ListItemPlaceHolder()
        }
    }
}

@Composable
internal fun OnlineSearchEmptyBlock() {
    MusicPlayEmptyState(
        title = stringResource(R.string.no_results_found),
        mood = MusicPlayMood.Search,
        lottieRawRes = R.raw.lottie_search_empty,
    )
}

@Composable
internal fun OnlineSearchErrorBlock(
    error: SearchLoadError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MusicPlayEmptyState(
        title =
            when (error) {
                SearchLoadError.OFFLINE -> stringResource(R.string.error_no_internet)
                SearchLoadError.FAILED -> stringResource(R.string.error_unknown)
            },
        mood =
            when (error) {
                SearchLoadError.OFFLINE -> MusicPlayMood.NoInternet
                SearchLoadError.FAILED -> MusicPlayMood.Oops
            },
        lottieRawRes =
            when (error) {
                SearchLoadError.OFFLINE -> R.raw.lottie_no_internet
                SearchLoadError.FAILED -> R.raw.lottie_search_empty
            },
        modifier = modifier,
        action = {
            MusicPlayButton(
                onClick = onRetry,
                variant = MusicPlayButtonVariant.Primary,
            ) {
                Text(stringResource(R.string.retry))
            }
        },
    )
}

@Composable
internal fun SpotifySearchTrackRow(
    track: SpotifyTrack,
    isActive: Boolean,
    isPlaying: Boolean,
    position: MusicPlaySegmentPosition = MusicPlaySegmentPosition.Single,
    onClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val tokens = LocalMusicPlayDesignTokens.current
    val shadowPad = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp
    val shape = segmentedSearchItemShape(position)
    val thumbShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = MusicPlayThumbnailCornerRadius.value)
    val subtitle =
        joinByBullet(
            track.artists.joinToString { it.name },
            makeTimeString(track.durationMs.toLong(), context),
        )
    ListItem(
        title = track.name,
        subtitle = subtitle,
        badges = {
            ItemSpotifySourceBadge()
            if (track.explicit) ItemExplicitBadge()
        },
        thumbnailContent = {
            ItemThumbnail(
                thumbnailUrl = SpotifyMapper.getTrackThumbnailMedium(track),
                isActive = isActive,
                isPlaying = isPlaying,
                shape = thumbShape,
                modifier = Modifier
                    .size(ListThumbnailSize)
                    .musicPlayCoverBorder(shape = thumbShape, tokens = tokens),
            )
        },
        trailingContent = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    contentDescription = null,
                )
            }
        },
        modifier =
            modifier
                .padding(horizontal = SettingsDimensions.ScreenHorizontalPadding)
                .padding(end = shadowPad, bottom = shadowPad)
                .musicPlayCombinedClickable(
                    onClick = onClick,
                    onLongClick = onMenuClick,
                )
                .musicPlayHardShadow(
                    shape = shape,
                    enabled = tokens.hardShadowEnabled,
                    offsetX = 2.dp,
                    offsetY = 2.dp,
                    segmentPosition = position,
                )
                .musicPlayGlassCard(
                    shape = shape,
                    position = position,
                )
                .clip(shape),
    )
}

@Composable
internal fun SpotifySearchAlbumRow(
    album: SpotifyAlbum,
    position: MusicPlaySegmentPosition = MusicPlaySegmentPosition.Single,
    onClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val shadowPad = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp
    val shape = segmentedSearchItemShape(position)
    val thumbShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = MusicPlayThumbnailCornerRadius.value)
    val thumbnailUrl = SpotifyMapper.getAlbumThumbnail(album)
    ListItem(
        title = album.name,
        subtitle = joinByBullet(album.artists.joinToString { it.name }, album.releaseDate?.take(4)),
        badges = {
            ItemSpotifySourceBadge()
        },
        thumbnailContent = {
            ItemThumbnail(
                thumbnailUrl = thumbnailUrl,
                isActive = false,
                isPlaying = false,
                shape = thumbShape,
                modifier = Modifier
                    .size(ListThumbnailSize)
                    .musicPlayCoverBorder(shape = thumbShape, tokens = tokens),
            )
        },
        trailingContent = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    contentDescription = null,
                )
            }
        },
        modifier =
            modifier
                .padding(horizontal = SettingsDimensions.ScreenHorizontalPadding)
                .padding(end = shadowPad, bottom = shadowPad)
                .containerTransformSource(
                    key = "spotify_album-${album.id}",
                    coverUrl = thumbnailUrl,
                )
                .musicPlayCombinedClickable(
                    onClick = onClick,
                    onLongClick = onMenuClick,
                )
                .musicPlayHardShadow(
                    shape = shape,
                    enabled = tokens.hardShadowEnabled,
                    offsetX = 2.dp,
                    offsetY = 2.dp,
                    segmentPosition = position,
                )
                .musicPlayGlassCard(
                    shape = shape,
                    position = position,
                )
                .clip(shape),
    )
}

@Composable
internal fun SpotifySearchArtistRow(
    artist: SpotifyArtist,
    position: MusicPlaySegmentPosition = MusicPlaySegmentPosition.Single,
    onClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val shadowPad = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp
    val shape = segmentedSearchItemShape(position)
    val artistShape = rememberMusicPlayArtistShape(tokens)
    ListItem(
        title = artist.name,
        subtitle = stringResource(R.string.spotify_integration),
        badges = {
            ItemSpotifySourceBadge()
        },
        thumbnailContent = {
            ItemThumbnail(
                thumbnailUrl = SpotifyMapper.getArtistThumbnail(artist),
                isActive = false,
                isPlaying = false,
                shape = artistShape,
                useTrueClip = true,
                modifier = Modifier.size(ListThumbnailSize),
            )
        },
        trailingContent = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    contentDescription = null,
                )
            }
        },
        modifier =
            modifier
                .padding(horizontal = SettingsDimensions.ScreenHorizontalPadding)
                .padding(end = shadowPad, bottom = shadowPad)
                .musicPlayCombinedClickable(
                    onClick = onClick,
                    onLongClick = onMenuClick,
                )
                .musicPlayHardShadow(
                    shape = shape,
                    enabled = tokens.hardShadowEnabled,
                    offsetX = 2.dp,
                    offsetY = 2.dp,
                    segmentPosition = position,
                )
                .musicPlayGlassCard(
                    shape = shape,
                    position = position,
                )
                .clip(shape),
    )
}

@Composable
internal fun SpotifySearchPlaylistRow(
    playlist: SpotifyPlaylist,
    position: MusicPlaySegmentPosition = MusicPlaySegmentPosition.Single,
    onClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalMusicPlayDesignTokens.current
    val shadowPad = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp
    val shape = segmentedSearchItemShape(position)
    val thumbShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = MusicPlayThumbnailCornerRadius.value)
    val thumbnailUrl = SpotifyMapper.getPlaylistThumbnail(playlist)
    val trackCount = playlist.tracks?.total ?: 0
    val countText = if (trackCount > 0) pluralStringResource(R.plurals.n_track, trackCount, trackCount) else null
    ListItem(
        title = playlist.name,
        subtitle = joinByBullet(playlist.owner?.displayName, countText),
        badges = {
            ItemSpotifySourceBadge()
        },
        thumbnailContent = {
            ItemThumbnail(
                thumbnailUrl = thumbnailUrl,
                isActive = false,
                isPlaying = false,
                shape = thumbShape,
                modifier = Modifier
                    .size(ListThumbnailSize)
                    .musicPlayCoverBorder(shape = thumbShape, tokens = tokens),
            )
        },
        trailingContent = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    contentDescription = null,
                )
            }
        },
        modifier =
            modifier
                .padding(horizontal = SettingsDimensions.ScreenHorizontalPadding)
                .padding(end = shadowPad, bottom = shadowPad)
                .containerTransformSource(
                    key = "spotify_playlist-${playlist.id}",
                    coverUrl = thumbnailUrl,
                )
                .musicPlayCombinedClickable(
                    onClick = onClick,
                    onLongClick = onMenuClick,
                )
                .musicPlayHardShadow(
                    shape = shape,
                    enabled = tokens.hardShadowEnabled,
                    offsetX = 2.dp,
                    offsetY = 2.dp,
                    segmentPosition = position,
                )
                .musicPlayGlassCard(
                    shape = shape,
                    position = position,
                )
                .clip(shape),
    )
}
