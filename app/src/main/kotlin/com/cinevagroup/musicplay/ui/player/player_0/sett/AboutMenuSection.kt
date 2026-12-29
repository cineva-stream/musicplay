/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.player.player_0.sett

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.player.player_0.buttons.PlayerAction
import com.cinevagroup.musicplay.ui.state.PlayerUiState
import com.cinevagroup.musicplay.ui.state.UpdateState
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors

@Composable
fun AboutMenuSection(
    state: PlayerUiState,
    updateState: UpdateState,
    onAction: (PlayerAction) -> Unit,
    onDismissRequest: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.about_and_support),
            color = LocalMusicPlayColors.current.textPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 16.dp)
        )
    }
}
