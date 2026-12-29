/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.menu

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.cinevagroup.musicplay.ui.component.MusicPlayPopupSheet


@Composable
fun AddToPlaylistDialog(
    isVisible: Boolean,
    allowSyncing: Boolean = true,
    initialTextFieldValue: String? = null,
    onGetSong: suspend () -> List<String>,
    spotifyTrackIdsOverride: List<String>? = null,
    onDismiss: () -> Unit,
    onAddComplete: ((songCount: Int, playlistNames: List<String>) -> Unit)? = null,
) {
    MusicPlayPopupSheet(
        visible = isVisible,
        onDismiss = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        UnifiedAddToPlaylistSheetContent(
            showBackButton = false,
            onBack = null,
            allowSyncing = allowSyncing,
            initialTextFieldValue = initialTextFieldValue,
            onGetSong = onGetSong,
            spotifyTrackIdsOverride = spotifyTrackIdsOverride,
            onDismiss = onDismiss,
            onAddComplete = onAddComplete,
        )
    }
}

