/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.player.host

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import com.cinevagroup.musicplay.ui.PlayerViewModel

@Composable
internal fun PlayerBackHandler(
    playerViewModel: PlayerViewModel,
    isSheetExpanded: Boolean,
) {
    val isPlayerLyricsVisible by remember(playerViewModel) {
        playerViewModel.uiState
            .map { it.isLyricsVisible }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = false)
    val isPlayerQueueVisible by remember(playerViewModel) {
        playerViewModel.uiState
            .map { it.isQueueVisible }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = false)

    BackHandler(enabled = isSheetExpanded) {
        when {
            isPlayerLyricsVisible -> {
                playerViewModel.setLyricsVisible(false)
            }
            isPlayerQueueVisible -> {
                playerViewModel.setQueueVisible(false)
            }
            else -> {
                playerViewModel.requestSheetCollapse()
            }
        }
    }
}
