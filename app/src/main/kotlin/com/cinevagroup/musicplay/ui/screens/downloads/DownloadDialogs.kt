/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.downloads

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.component.MusicPlayAlertDialog
import com.cinevagroup.musicplay.ui.component.MusicPlayButton
import com.cinevagroup.musicplay.ui.component.MusicPlayButtonVariant
import com.cinevagroup.musicplay.viewmodels.DownloadRemovalConfirmation

@Composable
internal fun DownloadRemovalConfirmationDialog(
    pendingRemoval: DownloadRemovalConfirmation,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    MusicPlayAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.remove_download))
        },
        text = {
            Text(text = stringResource(pendingRemoval.confirmationMessageRes()))
        },
        confirmButton = {
            MusicPlayButton(
                onClick = onConfirm,
                variant = MusicPlayButtonVariant.Destructive,
            ) {
                Text(text = stringResource(R.string.delete))
            }
        },
        dismissButton = {
            MusicPlayButton(
                onClick = onDismiss,
                variant = MusicPlayButtonVariant.Ghost,
            ) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
    )
}

private fun DownloadRemovalConfirmation.confirmationMessageRes(): Int =
    when (this) {
        is DownloadRemovalConfirmation.Entry -> R.string.remove_download_confirm
        is DownloadRemovalConfirmation.Section -> R.string.remove_download_section_confirm
    }
