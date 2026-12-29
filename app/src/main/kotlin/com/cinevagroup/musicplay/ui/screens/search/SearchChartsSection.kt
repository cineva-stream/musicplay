// MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License

package com.cinevagroup.musicplay.ui.screens.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.google.common.collect.ImmutableList
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.constants.MusicPlayThumbnailCornerRadius
import com.cinevagroup.musicplay.extensions.togglePlayPause
import com.cinevagroup.musicplay.innertube.models.AlbumItem
import com.cinevagroup.musicplay.innertube.models.ArtistItem
import com.cinevagroup.musicplay.innertube.models.PlaylistItem
import com.cinevagroup.musicplay.innertube.models.SongItem
import com.cinevagroup.musicplay.innertube.models.YTItem
import com.cinevagroup.musicplay.models.toMediaMetadata
import com.cinevagroup.musicplay.playback.queues.YouTubeQueue
import com.cinevagroup.musicplay.ui.main.LocalPlayerConnection
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalAccentFontFamily
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.MusicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlaySegmentShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.utils.SnapLayoutInfoProvider as buildSnapLayoutInfoProvider

private const val SearchChartRows = 3
private val SearchChartCardWidth = 300.dp
private val SearchChartThumbnailSize = 48.dp
private val SearchChartCardSpacing = 10.dp
private val SearchChartCardHeight = SettingsDimensions.SegmentedItemMinHeight

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SearchChartsSection(
    items: ImmutableList<YTItem>,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return

    val rows = minOf(SearchChartRows, items.size)
    val gridState = rememberLazyGridState()
    val snapLayoutInfoProvider = remember(gridState) { buildSnapLayoutInfoProvider(lazyGridState = gridState) }
    val playerConnection = LocalPlayerConnection.current

    SearchChartsHeader(modifier = modifier)
    LazyHorizontalGrid(
        rows = GridCells.Fixed(rows),
        state = gridState,
        flingBehavior = rememberSnapFlingBehavior(snapLayoutInfoProvider),
        contentPadding = PaddingValues(horizontal = SettingsDimensions.ScreenHorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(SearchChartCardSpacing),
        verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SegmentGap),
        modifier =
            Modifier
                .fillMaxWidth()
                .height(SearchChartCardHeight * rows + SettingsDimensions.SegmentGap * (rows - 1)),
    ) {
        itemsIndexed(
            items = items,
            key = { _, item -> item.id },
            contentType = { _, _ -> "search_chart_item" },
        ) { index, item ->
            val rowIndex = index % rows
            val position = musicPlaySegmentPosition(rowIndex, rows)
            SearchChartCard(
                item = item,
                shape = rememberMusicPlaySegmentShape(position = position),
                position = position,
                onClick = {
                    when (item) {
                        is SongItem -> {
                            playerConnection?.let { connection ->
                                if (item.id == connection.mediaMetadata.value?.id) {
                                    connection.player.togglePlayPause()
                                } else {
                                    connection.playQueue(YouTubeQueue.radio(item.toMediaMetadata()))
                                }
                            }
                        }

                        is AlbumItem -> navController.navigate("album/${item.id}")

                        is PlaylistItem -> navController.navigate("online_playlist/${item.id}")

                        is ArtistItem -> navController.navigate("artist/${item.id}")
                    }
                },
            )
        }
    }
}

@Composable
private fun SearchChartsHeader(modifier: Modifier = Modifier) {
    val colors = LocalMusicPlayColors.current
    Text(
        text = stringResource(R.string.charts),
        style = MaterialTheme.typography.titleLarge,
        fontFamily = LocalAccentFontFamily.current,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    start = SettingsDimensions.ScreenHorizontalPadding,
                    top = SettingsDimensions.SpaceL,
                    end = SettingsDimensions.ScreenHorizontalPadding,
                    bottom = SettingsDimensions.SpaceS,
                ),
    )
}

@Composable
private fun SearchChartCard(
    item: YTItem,
    shape: Shape,
    position: MusicPlaySegmentPosition,
    onClick: () -> Unit,
) {
    val colors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val shadowPad = if (tokens.pixelCornersEnabled && tokens.hardShadowEnabled) 3.dp else 0.dp
    val thumbShape = rememberMusicPlayCardShape(tokens, radiusOverrideDp = MusicPlayThumbnailCornerRadius.value)
    val cardBackground =
        remember(colors.glassBackground) {
            colors.glassBackground.copy(alpha = (colors.glassBackground.alpha + 0.16f).coerceAtMost(1f))
        }
    val subtitle =
        when (item) {
            is SongItem -> item.artists.joinToString(separator = ", ") { it.name }

            is AlbumItem ->
                item.artists
                    ?.joinToString(separator = ", ") { it.name }
                    ?.takeIf { it.isNotBlank() }
                    ?: item.releaseType.name

            is PlaylistItem -> item.author?.name ?: item.songCountText.orEmpty()

            is ArtistItem ->
                item.subscriberCountText
                    ?: item.monthlyListenerCountText
                    ?: stringResource(R.string.artists)
        }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SettingsDimensions.SpaceM),
        modifier =
            Modifier
                .width(SearchChartCardWidth)
                .height(SearchChartCardHeight)
                .padding(end = shadowPad, bottom = shadowPad)
                .musicPlayClickable(
                    pressedScale = 0.985f,
                    onClick = onClick,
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
                    backgroundColor = cardBackground,
                    borderColor = colors.glassBorder,
                    position = position,
                )
                .clip(shape)
                .padding(
                    horizontal = SettingsDimensions.SpaceM,
                    vertical = SettingsDimensions.RowVerticalPadding,
                ),
    ) {
        AsyncImage(
            model = item.thumbnail,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .size(SearchChartThumbnailSize)
                    .clip(thumbShape)
                    .musicPlayCoverBorder(shape = thumbShape, tokens = tokens)
                    .background(colors.glassBackground),
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(SettingsDimensions.RowTextSpacing),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
