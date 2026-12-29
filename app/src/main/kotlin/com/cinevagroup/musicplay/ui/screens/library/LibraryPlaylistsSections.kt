/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalFoundationApi::class)

package com.cinevagroup.musicplay.ui.screens.library

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import com.cinevagroup.musicplay.ui.component.MusicPlayDropdownMenu
import com.cinevagroup.musicplay.ui.component.MusicPlayDropdownMenuItem
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil3.compose.AsyncImage
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.constants.PlaylistSortType
import com.cinevagroup.musicplay.constants.PureBlackKey
import com.cinevagroup.musicplay.db.entities.Playlist
import com.cinevagroup.musicplay.innertube.models.PlaylistItem
import com.cinevagroup.musicplay.innertube.models.WatchEndpoint
import com.cinevagroup.musicplay.models.PlaylistSource
import com.cinevagroup.musicplay.models.playlistSource
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.MusicPlayPixelPlayButton
import com.cinevagroup.musicplay.ui.menu.PlaylistMenu
import com.cinevagroup.musicplay.ui.menu.YouTubePlaylistMenu
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.settings.SettingsAnimations
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalAccentFontFamily
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.PlayerColorExtractor
import com.cinevagroup.musicplay.ui.theme.MusicPlaySegmentPosition
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayPixelOnColor
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCombinedClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayCoverBorder
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface
import com.cinevagroup.musicplay.ui.utils.resize
import com.cinevagroup.musicplay.utils.rememberPreference

@Composable
fun ControlRow(
    sortType: PlaylistSortType,
    sortDescending: Boolean,
    isGridView: Boolean,
    locked: Boolean,
    showHidden: Boolean,
    onSortTypeChange: (PlaylistSortType) -> Unit,
    onSortDescendingChange: (Boolean) -> Unit,
    onLockedChange: (Boolean) -> Unit,
    onGridViewChange: (Boolean) -> Unit,
    onShowHiddenChange: (Boolean) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    modifier: Modifier = Modifier,
    filterContent: (@Composable () -> Unit)? = null,
) {
    val musicPlayColors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val pillShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = 24f)
    val toggleShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = 16f)
    val pixelPillBg = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 1f)
    val pixelPillBorder =
        lerp(
            pixelPillBg,
            MaterialTheme.colorScheme.outlineVariant,
            tokens.surfaceBorderAlpha.coerceIn(0f, 1f),
        ).copy(alpha = 1f)
    val pixelOnPill = rememberMusicPlayPixelOnColor(pixelPillBg)
    val pixelAccentBg = MaterialTheme.colorScheme.primary.copy(alpha = 1f)
    val pixelOnAccent = rememberMusicPlayPixelOnColor(pixelAccentBg)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.sectionSpacingDp.dp, vertical = SettingsDimensions.SpaceS),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left: Sort dropdown
            var showSortMenu by remember { mutableStateOf(false) }
            val currentSortLabel =
                when (sortType) {
                    PlaylistSortType.CREATE_DATE -> {
                        stringResource(R.string.recently_added)
                    }

                    PlaylistSortType.NAME -> {
                        if (sortDescending) stringResource(R.string.sort_z_to_a) else stringResource(R.string.sort_a_to_z)
                    }

                    PlaylistSortType.SONG_COUNT -> {
                        stringResource(R.string.tracks_count_label)
                    }

                    PlaylistSortType.LAST_UPDATED -> {
                        stringResource(R.string.recently_updated)
                    }

                    PlaylistSortType.CUSTOM -> {
                        stringResource(R.string.custom_order)
                    }
                }

            val showSortDirection = sortType != PlaylistSortType.CUSTOM
            val sortDirectionRotation by animateFloatAsState(
                targetValue = if (sortDescending) 0f else 180f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
                label = "PlaylistSortDirectionRotation",
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    Row(
                        modifier =
                            Modifier
                                .height(SettingsDimensions.LibraryChipHeight)
                                .musicPlayClickable { showSortMenu = true }
                                .musicPlayHardShadow(shape = pillShape, enabled = tokens.hardShadowEnabled)
                                .then(
                                    if (tokens.pixelCornersEnabled) {
                                        Modifier.musicPlayPixelSurface(
                                            backgroundColor = pixelPillBg,
                                            borderColor = pixelPillBorder,
                                            cornerRadiusDp = 24f,
                                            tokens = tokens,
                                        )
                                    } else {
                                        Modifier
                                            .musicPlayGlassCard(
                                                shape = pillShape,
                                                backgroundColor = musicPlayColors.glassBackground,
                                                borderColor = musicPlayColors.glassBorder,
                                            )
                                            .clip(pillShape)
                                    },
                                )
                                .padding(horizontal = SettingsDimensions.RowHorizontalPadding),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val sortTint = if (tokens.pixelCornersEnabled) pixelOnPill else MaterialTheme.colorScheme.onSurface
                        Text(
                            text = currentSortLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = sortTint,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            painter = painterResource(id = R.drawable.expand_more),
                            contentDescription = null,
                            tint = sortTint,
                            modifier = Modifier.size(16.dp),
                        )
                    }

                    MusicPlayDropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                    ) {
                        PlaylistSortType.entries.forEach { type ->
                            val label =
                                when (type) {
                                    PlaylistSortType.CREATE_DATE -> stringResource(R.string.recently_added)
                                    PlaylistSortType.NAME -> stringResource(R.string.sort_a_to_z)
                                    PlaylistSortType.SONG_COUNT -> stringResource(R.string.tracks_count_label)
                                    PlaylistSortType.LAST_UPDATED -> stringResource(R.string.recently_updated)
                                    PlaylistSortType.CUSTOM -> stringResource(R.string.custom_order)
                                }
                            MusicPlayDropdownMenuItem(
                                text = label,
                                selected = sortType == type,
                                onClick = {
                                    onSortTypeChange(type)
                                    if (type == PlaylistSortType.NAME) {
                                        onSortDescendingChange(false)
                                    }
                                    showSortMenu = false
                                },
                            )
                        }
                    }
                }

                if (showSortDirection) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier =
                            Modifier
                                .size(SettingsDimensions.LibraryChipHeight)
                                .musicPlayClickable { onSortDescendingChange(!sortDescending) }
                                .musicPlayHardShadow(shape = pillShape, enabled = tokens.hardShadowEnabled)
                                .then(
                                    if (tokens.pixelCornersEnabled) {
                                        Modifier.musicPlayPixelSurface(
                                            backgroundColor = pixelPillBg,
                                            borderColor = pixelPillBorder,
                                            cornerRadiusDp = 24f,
                                            tokens = tokens,
                                        )
                                    } else {
                                        Modifier
                                            .musicPlayGlassCard(
                                                shape = pillShape,
                                                backgroundColor = musicPlayColors.glassBackground,
                                                borderColor = musicPlayColors.glassBorder,
                                            )
                                            .clip(pillShape)
                                    },
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.arrow_downward),
                            contentDescription =
                                stringResource(
                                    if (sortDescending) {
                                        R.string.sort_order_descending
                                    } else {
                                        R.string.sort_order_ascending
                                    },
                                ),
                            tint = if (tokens.pixelCornersEnabled) pixelOnPill else MaterialTheme.colorScheme.onSurface,
                            modifier =
                                Modifier
                                    .size(16.dp)
                                    .graphicsLayer { rotationZ = sortDirectionRotation },
                        )
                    }
                }
            }

            // Right: list/grid toggle & add button
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (sortType == PlaylistSortType.CUSTOM) {
                    Box(
                        modifier =
                            Modifier
                                .size(SettingsDimensions.LibraryChipHeight)
                                .musicPlayClickable { onLockedChange(!locked) }
                                .musicPlayHardShadow(shape = pillShape, enabled = tokens.hardShadowEnabled)
                                .then(
                                    if (tokens.pixelCornersEnabled) {
                                        Modifier.musicPlayPixelSurface(
                                            backgroundColor = pixelPillBg,
                                            borderColor = pixelPillBorder,
                                            cornerRadiusDp = 24f,
                                            tokens = tokens,
                                        )
                                    } else {
                                        Modifier
                                            .musicPlayGlassCard(
                                                shape = pillShape,
                                                backgroundColor = musicPlayColors.glassBackground,
                                                borderColor = musicPlayColors.glassBorder,
                                            )
                                            .clip(pillShape)
                                    },
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(if (locked) R.drawable.lock else R.drawable.lock_open),
                            contentDescription = null,
                            tint = if (tokens.pixelCornersEnabled) pixelOnPill else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp),
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                }

                // List/Grid Toggle
                Row(
                    modifier =
                        Modifier
                            .height(SettingsDimensions.LibraryChipHeight)
                            .musicPlayHardShadow(shape = pillShape, enabled = tokens.hardShadowEnabled)
                            .then(
                                if (tokens.pixelCornersEnabled) {
                                    Modifier.musicPlayPixelSurface(
                                        backgroundColor = pixelPillBg,
                                        borderColor = pixelPillBorder,
                                        cornerRadiusDp = 24f,
                                        tokens = tokens,
                                    )
                                } else {
                                    Modifier
                                        .musicPlayGlassCard(
                                            shape = pillShape,
                                            backgroundColor = musicPlayColors.glassBackground,
                                            borderColor = musicPlayColors.glassBorder,
                                        )
                                        .clip(pillShape)
                                },
                            )
                            .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(32.dp)
                                .musicPlayClickable { onGridViewChange(false) }
                                .then(
                                    if (tokens.pixelCornersEnabled) {
                                        if (!isGridView) {
                                            Modifier.musicPlayPixelSurface(
                                                backgroundColor = pixelAccentBg,
                                                cornerRadiusDp = 16f,
                                                tokens = tokens,
                                            )
                                        } else {
                                            Modifier
                                        }
                                    } else {
                                        Modifier
                                            .clip(toggleShape)
                                            .background(if (!isGridView) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    },
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.queue_music),
                            contentDescription = stringResource(R.string.list_view),
                            tint = when {
                                !isGridView && tokens.pixelCornersEnabled -> pixelOnAccent
                                !isGridView -> MaterialTheme.colorScheme.onPrimary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Box(
                        modifier =
                            Modifier
                                .size(32.dp)
                                .musicPlayClickable { onGridViewChange(true) }
                                .then(
                                    if (tokens.pixelCornersEnabled) {
                                        if (isGridView) {
                                            Modifier.musicPlayPixelSurface(
                                                backgroundColor = pixelAccentBg,
                                                cornerRadiusDp = 16f,
                                                tokens = tokens,
                                            )
                                        } else {
                                            Modifier
                                        }
                                    } else {
                                        Modifier
                                            .clip(toggleShape)
                                            .background(if (isGridView) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    },
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.album),
                            contentDescription = stringResource(R.string.grid_view),
                            tint = when {
                                isGridView && tokens.pixelCornersEnabled -> pixelOnAccent
                                isGridView -> MaterialTheme.colorScheme.onPrimary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    modifier =
                        Modifier
                            .height(SettingsDimensions.LibraryChipHeight)
                            .musicPlayHardShadow(shape = pillShape, enabled = tokens.hardShadowEnabled)
                            .then(
                                if (tokens.pixelCornersEnabled) {
                                    Modifier.musicPlayPixelSurface(
                                        backgroundColor = pixelPillBg,
                                        borderColor = pixelPillBorder,
                                        cornerRadiusDp = 24f,
                                        tokens = tokens,
                                    )
                                } else {
                                    Modifier
                                        .musicPlayGlassCard(
                                            shape = pillShape,
                                            backgroundColor = musicPlayColors.glassBackground,
                                            borderColor = musicPlayColors.glassBorder,
                                        )
                                        .clip(pillShape)
                                },
                            )
                            .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(32.dp)
                                .musicPlayClickable { onShowHiddenChange(!showHidden) }
                                .then(
                                    if (tokens.pixelCornersEnabled) {
                                        if (showHidden) {
                                            Modifier.musicPlayPixelSurface(
                                                backgroundColor = pixelAccentBg,
                                                cornerRadiusDp = 16f,
                                                tokens = tokens,
                                            )
                                        } else {
                                            Modifier
                                        }
                                    } else {
                                        Modifier
                                            .clip(toggleShape)
                                            .background(if (showHidden) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    },
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.visibility_off),
                            contentDescription = stringResource(R.string.show_hidden_playlists),
                            tint = when {
                                showHidden && tokens.pixelCornersEnabled -> pixelOnAccent
                                showHidden -> MaterialTheme.colorScheme.onPrimary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Box(
                        modifier =
                            Modifier
                                .size(32.dp)
                                .musicPlayClickable { onCreatePlaylistClick() }
                                .then(
                                    if (tokens.pixelCornersEnabled) {
                                        Modifier.musicPlayPixelSurface(
                                            backgroundColor = pixelAccentBg,
                                            cornerRadiusDp = 16f,
                                            tokens = tokens,
                                        )
                                    } else {
                                        Modifier
                                            .clip(toggleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    },
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.add),
                            contentDescription = stringResource(R.string.create_playlist),
                            tint = if (tokens.pixelCornersEnabled) pixelOnAccent else MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }

        val playlistTagFilterContent = filterContent
        if (playlistTagFilterContent != null) {
            playlistTagFilterContent()
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun PlaylistsControlRow(
    sortType: PlaylistSortType,
    sortDescending: Boolean,
    isGridView: Boolean,
    locked: Boolean,
    showHidden: Boolean,
    onSortTypeChange: (PlaylistSortType) -> Unit,
    onSortDescendingChange: (Boolean) -> Unit,
    onLockedChange: (Boolean) -> Unit,
    onGridViewChange: (Boolean) -> Unit,
    onShowHiddenChange: (Boolean) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    modifier: Modifier = Modifier,
    filterContent: (@Composable () -> Unit)? = null,
) = ControlRow(
    sortType = sortType,
    sortDescending = sortDescending,
    isGridView = isGridView,
    locked = locked,
    showHidden = showHidden,
    onSortTypeChange = onSortTypeChange,
    onSortDescendingChange = onSortDescendingChange,
    onLockedChange = onLockedChange,
    onGridViewChange = onGridViewChange,
    onShowHiddenChange = onShowHiddenChange,
    onCreatePlaylistClick = onCreatePlaylistClick,
    modifier = modifier,
    filterContent = filterContent,
)

fun mergeVisiblePlaylistOrder(
    currentOrder: List<Playlist>,
    visibleOrder: List<Playlist>,
): List<Playlist> {
    if (visibleOrder.isEmpty()) return currentOrder

    val visibleIds = visibleOrder.mapTo(HashSet(visibleOrder.size)) { playlist -> playlist.id }
    val reorderedVisible = visibleOrder.iterator()
    return currentOrder.map { playlist ->
        if (playlist.id in visibleIds) {
            reorderedVisible.next()
        } else {
            playlist
        }
    }
}

fun openPlaylist(
    navController: NavController,
    playlist: Playlist,
) {
    if (!playlist.playlist.isEditable && playlist.playlist.browseId?.startsWith("VL") == true && (playlist.songCount == 0 || playlist.playlist.remoteSongCount == 0)) {
        navController.navigate("online_playlist/${playlist.playlist.browseId}")
    } else {
        navController.navigate("local_playlist/${playlist.id}")
    }
}

@Composable
fun triggerPlaylistMenu(
    playlist: Playlist,
    coroutineScope: CoroutineScope,
    menuState: MenuState,
) {
    if (playlist.playlist.isEditable || playlist.songCount != 0) {
        PlaylistMenu(
            playlist = playlist,
            coroutineScope = coroutineScope,
            onDismiss = menuState::dismiss,
        )
    } else {
        playlist.playlist.browseId?.let { browseId ->
            YouTubePlaylistMenu(
                playlist =
                    PlaylistItem(
                        id = browseId,
                        title = playlist.playlist.name,
                        author = null,
                        songCountText = null,
                        thumbnail = playlist.thumbnails.getOrNull(0) ?: "",
                        playEndpoint =
                            WatchEndpoint(
                                playlistId = browseId,
                                params = playlist.playlist.playEndpointParams,
                            ),
                        shuffleEndpoint =
                            WatchEndpoint(
                                playlistId = browseId,
                                params = playlist.playlist.shuffleEndpointParams,
                            ),
                        radioEndpoint =
                            WatchEndpoint(
                                playlistId = "RDAMPL$browseId",
                                params = playlist.playlist.radioEndpointParams,
                            ),
                        isEditable = false,
                    ),
                coroutineScope = coroutineScope,
                onDismiss = menuState::dismiss,
            )
        }
    }
}

@Composable
fun rememberArtworkGradient(
    thumbnailUrl: String?,
    fallbackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
): List<Color> {
    val context = LocalContext.current
    var colors by remember(thumbnailUrl) { mutableStateOf(listOf(fallbackColor, fallbackColor.copy(alpha = SettingsDimensions.AlphaLow))) }

    LaunchedEffect(thumbnailUrl) {
        if (thumbnailUrl == null) return@LaunchedEffect
        val request =
            ImageRequest
                .Builder(context)
                .data(thumbnailUrl)
                .size(PlayerColorExtractor.Config.IMAGE_SIZE, PlayerColorExtractor.Config.IMAGE_SIZE)
                .allowHardware(false)
                .build()

        val result =
            runCatching {
                context.imageLoader.execute(request)
            }.getOrNull()

        if (result != null) {
            val bitmap = result.image?.toBitmap()
            if (bitmap != null) {
                val palette =
                    withContext(Dispatchers.Default) {
                        Palette
                            .from(bitmap)
                            .maximumColorCount(PlayerColorExtractor.Config.MAX_COLOR_COUNT)
                            .resizeBitmapArea(PlayerColorExtractor.Config.BITMAP_AREA)
                            .generate()
                    }

                val extractedColors =
                    PlayerColorExtractor.extractGradientColors(
                        palette = palette,
                        fallbackColor = fallbackColor.toArgb(),
                    )
                if (extractedColors.size >= 2) {
                    colors = extractedColors
                } else if (extractedColors.isNotEmpty()) {
                    colors = listOf(extractedColors[0], extractedColors[0].copy(alpha = SettingsDimensions.AlphaLow))
                }
            }
        }
    }
    return colors
}

@Composable
fun rememberArtworkCardColor(
    thumbnailUrl: String?,
    fallbackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
): Color {
    val gradientColors =
        rememberArtworkGradient(
            thumbnailUrl = thumbnailUrl,
            fallbackColor = fallbackColor,
        )
    val surfaceColor = MaterialTheme.colorScheme.surface
    val useDarkTheme = remember(surfaceColor) { ColorUtils.calculateLuminance(surfaceColor.toArgb()) < 0.5 }
    val pureBlack by rememberPreference(PureBlackKey, defaultValue = false)

    return remember(gradientColors, useDarkTheme, pureBlack) {
        val baseColor = gradientColors.firstOrNull() ?: fallbackColor
        val baseArgb = baseColor.toArgb()
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(baseArgb, hsv)
        val hue = hsv[0]

        if (useDarkTheme) {
            // Issue 6/3 fix: increased brightness for visibility in pure black mode
            val s = (hsv[1] * 0.45f).coerceIn(0.06f, 0.20f)
            val v = if (pureBlack) 0.18f else 0.12f
            Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, s, v)))
        } else {
            val s = (hsv[1] * 0.30f).coerceIn(0.03f, 0.12f)
            val v = 0.95f
            Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, s, v)))
        }
    }
}

@Composable
fun PlaylistListCard(
    playlist: Playlist,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") position: MusicPlaySegmentPosition = MusicPlaySegmentPosition.Single,
    showDragHandle: Boolean = false,
    dragHandleModifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val musicPlayColors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val cardRadius = (tokens.cornerRadiusDp * (SettingsDimensions.SegmentedCornerLarge.value / 16f)).coerceAtMost(32f)
    val cardShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = cardRadius)
    val coverRadius = (tokens.cornerRadiusDp * (SettingsDimensions.LibrarySmallRadius.value / 16f)).coerceAtMost(32f)
    val coverShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = coverRadius)
    val tagShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = 10f)
    val thumbnailUrl = playlist.thumbnails.getOrNull(0)
    val coverSizePx = remember(density) { with(density) { 56.dp.roundToPx().coerceIn(112, 160) } }
    val imageRequest = remember(context, thumbnailUrl, coverSizePx) {
        ImageRequest.Builder(context)
            .data(thumbnailUrl?.resize(coverSizePx, coverSizePx))
            .size(coverSizePx, coverSizePx)
            .allowHardware(true)
            .build()
    }
    val hiddenAlpha = if (playlist.playlist.isHidden) 0.45f else 1f
    val isOnlinePlaylist =
        !playlist.playlist.isEditable &&
            playlist.playlist.browseId?.startsWith("VL") == true &&
            (playlist.songCount == 0 || playlist.playlist.remoteSongCount == 0)
    val transformKey =
        if (isOnlinePlaylist) {
            "playlist-${playlist.playlist.browseId}"
        } else {
            "playlist-${playlist.id}"
        }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .containerTransformSource(
                    key = transformKey,
                    cornerRadius = SettingsDimensions.SegmentedCornerLarge,
                    coverUrl = thumbnailUrl,
                )
                .graphicsLayer {
                    alpha = hiddenAlpha
                }
                .musicPlayClickable(
                    pressedScale = SettingsAnimations.PressScale,
                    onClick = onClick,
                )
                .musicPlayHardShadow(shape = cardShape, enabled = tokens.hardShadowEnabled)
                .musicPlayGlassCard(
                    shape = cardShape,
                    backgroundColor = musicPlayColors.glassBackground,
                    borderColor = musicPlayColors.glassBorder,
                )
                .clip(cardShape)
                .padding(horizontal = SettingsDimensions.SpaceS, vertical = SettingsDimensions.SpaceS),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .size(56.dp)
                    .clip(coverShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .musicPlayCoverBorder(coverShape, tokens),
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = playlist.playlist.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = pluralStringResource(R.plurals.n_track, playlist.songCount, playlist.songCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = LocalAccentFontFamily.current,
                )

                val source = playlist.playlist.playlistSource()
                val tagText =
                    stringResource(
                        when (source) {
                            PlaylistSource.SPOTIFY -> R.string.spotify_integration
                            PlaylistSource.YOUTUBE -> R.string.youtube_synced
                            PlaylistSource.PERSONAL -> R.string.personal_label
                        },
                    )
                val tagColor =
                    if (source == PlaylistSource.PERSONAL) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondary
                    }
                val badgeBg = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 1f)
                val badgeBorder =
                    lerp(
                        badgeBg,
                        MaterialTheme.colorScheme.outlineVariant,
                        tokens.surfaceBorderAlpha.coerceIn(0f, 1f),
                    ).copy(alpha = 1f)
                Box(
                    modifier =
                        Modifier
                            .height(20.dp)
                            .then(
                                if (tokens.pixelCornersEnabled) {
                                    Modifier.musicPlayPixelSurface(
                                        backgroundColor = badgeBg,
                                        borderColor = badgeBorder,
                                        cornerRadiusDp = 10f,
                                        tokens = tokens,
                                    )
                                } else {
                                    Modifier
                                        .musicPlayGlassCard(
                                            shape = tagShape,
                                            backgroundColor = musicPlayColors.glassBackground,
                                            borderColor = musicPlayColors.glassBorder,
                                        )
                                        .clip(tagShape)
                                },
                            )
                            .padding(horizontal = SettingsDimensions.SpaceS),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tagText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = tagColor,
                    )
                }

                if (playlist.playlist.isHidden) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        painter = painterResource(id = R.drawable.visibility_off),
                        contentDescription = stringResource(R.string.hide_playlist),
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                }
            }
        }

        // Play Button
        if (tokens.pixelCornersEnabled) {
            MusicPlayPixelPlayButton(
                iconPainter = painterResource(id = R.drawable.play),
                contentDescription = stringResource(R.string.play),
                size = SettingsDimensions.LibraryChipHeight,
                iconSize = 18.dp,
                containerColor = MaterialTheme.colorScheme.primary,
                onClick = onPlay,
            )
        } else {
            IconButton(
                onClick = onPlay,
                colors =
                    IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = SettingsDimensions.AlphaSubtle),
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                modifier = Modifier.size(SettingsDimensions.LibraryChipHeight),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.play),
                    contentDescription = stringResource(R.string.play),
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Options Button
        IconButton(
            onClick = onMenuClick,
            modifier = Modifier.size(SettingsDimensions.LibraryChipHeight),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.more_vert),
                contentDescription = stringResource(R.string.options_label),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }

        if (showDragHandle) {
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = dragHandleModifier.size(SettingsDimensions.LibraryChipHeight),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.drag_handle),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlaylistGridCard(
    playlist: Playlist,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val musicPlayColors = LocalMusicPlayColors.current
    val tokens = LocalMusicPlayDesignTokens.current
    val cardRadius = (tokens.cornerRadiusDp * (SettingsDimensions.SegmentedCornerLarge.value / 16f)).coerceAtMost(32f)
    val cardShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = cardRadius)
    val coverRadius = (tokens.cornerRadiusDp * (SettingsDimensions.LibrarySmallRadius.value / 16f)).coerceAtMost(32f)
    val coverShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = coverRadius)
    val playShape = rememberMusicPlayCardShape(tokens = tokens, radiusOverrideDp = 16f)
    val thumbnailUrl = playlist.thumbnails.getOrNull(0)
    val coverSizePx = remember(density) { with(density) { 160.dp.roundToPx().coerceIn(160, 360) } }
    val imageRequest = remember(context, thumbnailUrl, coverSizePx) {
        ImageRequest.Builder(context)
            .data(thumbnailUrl?.resize(coverSizePx, coverSizePx))
            .size(coverSizePx, coverSizePx)
            .allowHardware(true)
            .build()
    }
    val hiddenAlpha = if (playlist.playlist.isHidden) 0.45f else 1f
    val isOnlinePlaylist =
        !playlist.playlist.isEditable &&
            playlist.playlist.browseId?.startsWith("VL") == true &&
            (playlist.songCount == 0 || playlist.playlist.remoteSongCount == 0)
    val transformKey =
        if (isOnlinePlaylist) {
            "playlist-${playlist.playlist.browseId}"
        } else {
            "playlist-${playlist.id}"
        }

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .containerTransformSource(
                    key = transformKey,
                    cornerRadius = SettingsDimensions.SegmentedCornerLarge,
                    coverUrl = thumbnailUrl,
                )
                .graphicsLayer {
                    alpha = hiddenAlpha
                }
                .musicPlayCombinedClickable(
                    pressedScale = SettingsAnimations.PressScale,
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .musicPlayHardShadow(shape = cardShape, enabled = tokens.hardShadowEnabled)
                .musicPlayGlassCard(
                    shape = cardShape,
                    backgroundColor = musicPlayColors.glassBackground,
                    borderColor = musicPlayColors.glassBorder,
                    position = MusicPlaySegmentPosition.Single,
                )
                .clip(cardShape)
                .padding(SettingsDimensions.SpaceM),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(coverShape)
                    .musicPlayCoverBorder(coverShape, tokens),
        ) {
            AsyncImage(
                model = imageRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Play overlay on bottom right of grid cover
            MusicPlayPixelPlayButton(
                iconPainter = painterResource(id = R.drawable.play),
                contentDescription = stringResource(R.string.play),
                size = 32.dp,
                iconSize = 16.dp,
                containerColor = MaterialTheme.colorScheme.primary,
                standardShape = playShape,
                onClick = onPlay,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(SettingsDimensions.SpaceS),
            )

            if (playlist.playlist.isHidden) {
                Icon(
                    painter = painterResource(id = R.drawable.visibility_off),
                    contentDescription = stringResource(R.string.hide_playlist),
                    modifier =
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(SettingsDimensions.SpaceS)
                            .size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = SettingsDimensions.AlphaMedium),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = playlist.playlist.name,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = pluralStringResource(R.plurals.n_track, playlist.songCount, playlist.songCount),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = LocalAccentFontFamily.current,
        )
    }
}
