/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.settings.account.providers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.component.MusicPlayAlertDialog
import com.cinevagroup.musicplay.ui.component.MusicPlayButton
import com.cinevagroup.musicplay.ui.component.MusicPlayButtonVariant

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun UnsavedAccountDialog(
    onDismissRequest: () -> Unit,
    onCancel: () -> Unit,
    onNoThanks: () -> Unit,
    onSaveYes: () -> Unit,
) {
    MusicPlayAlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(text = stringResource(R.string.unsaved_account_dialog_title))
        },
        text = {
            Text(text = stringResource(R.string.unsaved_account_dialog_text))
        },
        confirmButton = {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MusicPlayButton(
                    onClick = onCancel,
                    variant = MusicPlayButtonVariant.Ghost,
                ) {
                    Text(text = stringResource(R.string.unsaved_account_dialog_cancel))
                }
                MusicPlayButton(
                    onClick = onNoThanks,
                    variant = MusicPlayButtonVariant.Secondary,
                ) {
                    Text(text = stringResource(R.string.unsaved_account_dialog_no_thanks))
                }
                MusicPlayButton(
                    onClick = onSaveYes,
                    variant = MusicPlayButtonVariant.Primary,
                ) {
                    Text(text = stringResource(R.string.unsaved_account_dialog_save_yes))
                }
            }
        },
    )
}
