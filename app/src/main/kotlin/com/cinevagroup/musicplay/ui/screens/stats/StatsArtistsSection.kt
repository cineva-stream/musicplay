/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.stats

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.db.entities.Artist
import com.cinevagroup.musicplay.ui.component.LocalArtistsGrid
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.NavigationTitle
import com.cinevagroup.musicplay.ui.haptics.MusicPlayHaptics
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.menu.ArtistMenu
import com.cinevagroup.musicplay.utils.joinByBullet
import com.cinevagroup.musicplay.utils.makeTimeString

@OptIn(ExperimentalFoundationApi::class)
internal fun LazyListScope.statsArtistsSection(
    mostPlayedArtists: List<Artist>,
    navController: NavController,
    menuState: MenuState,
    coroutineScope: CoroutineScope,
    haptics: MusicPlayHaptics,
) {
    item(key = "mostPlayedArtists", contentType = "sectionHeader") {
        NavigationTitle(
            title = pluralStringResource(R.plurals.n_artist, mostPlayedArtists.size, mostPlayedArtists.size),
            modifier = Modifier.animateItem(),
        )
    }

    itemsIndexed(
        items = mostPlayedArtists.chunked(2),
        key = { _, rowArtists -> rowArtists.first().id },
        contentType = { _, _ -> "artist_row" },
    ) { _, rowArtists ->
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            rowArtists.forEach { artist ->
                val context = LocalContext.current
                LocalArtistsGrid(
                    title = artist.artist.name,
                    subtitle =
                        joinByBullet(
                            pluralStringResource(R.plurals.n_time, artist.songCount, artist.songCount),
                            makeTimeString(artist.timeListened?.toLong(), context),
                        ),
                    thumbnailUrl = artist.artist.thumbnailUrl,
                    modifier =
                        Modifier
                            .weight(1f)
                            .containerTransformSource(
                                key = "artist-${artist.id}",
                                coverUrl = artist.artist.thumbnailUrl,
                            )
                            .combinedClickable(
                                onClick = { navController.navigate("artist/${artist.id}") },
                                onLongClick = {
                                    haptics.longPress()
                                    menuState.show {
                                        ArtistMenu(
                                            originalArtist = artist,
                                            coroutineScope = coroutineScope,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                            ).animateItem(),
                )
            }
            repeat(2 - rowArtists.size) { Spacer(modifier = Modifier.weight(1f)) }
        }
    }
}
