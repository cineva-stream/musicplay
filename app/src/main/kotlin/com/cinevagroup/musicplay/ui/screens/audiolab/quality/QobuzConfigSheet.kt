/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.audiolab.quality

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.component.PreferenceGroup
import com.cinevagroup.musicplay.ui.component.SwitchPreference
import com.cinevagroup.musicplay.ui.screens.settings.player.FlacTokenInputs
import com.cinevagroup.musicplay.ui.screens.settings.player.QobuzAccountInputs
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.viewmodels.QobuzLoginError

@Composable
internal fun QobuzConfigSheet(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    connectedEmail: String,
    isLoading: Boolean,
    error: QobuzLoginError?,
    onConnect: (String, String) -> Unit,
    onDisconnect: () -> Unit,
    onClearError: () -> Unit,
    appId: String,
    onAppIdChange: (String) -> Unit,
    appSecret: String,
    onAppSecretChange: (String) -> Unit,
    userAuthToken: String,
    onUserAuthTokenChange: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    QualityConfigSheetShell(
        title = stringResource(R.string.qobuz_config_title),
        subtitle = stringResource(R.string.qobuz_config_subtitle),
        onDismiss = onDismiss,
    ) {
        PreferenceGroup(horizontalPadding = 0.dp) {
            item {
                SwitchPreference(
                    title = { Text(stringResource(R.string.qobuz_enable)) },
                    icon = { Icon(painterResource(R.drawable.graphic_eq), null) },
                    checked = enabled,
                    onCheckedChange = onEnabledChange,
                )
            }
            QobuzAccountInputs(
                connectedEmail = connectedEmail,
                isLoading = isLoading,
                error = error,
                onConnect = onConnect,
                onDisconnect = onDisconnect,
                onClearError = onClearError,
            )
            FlacTokenInputs(
                qobuzAppId = appId,
                onQobuzAppIdChange = onAppIdChange,
                qobuzAppSecret = appSecret,
                onQobuzAppSecretChange = onAppSecretChange,
                qobuzUserAuthToken = userAuthToken,
                onQobuzUserAuthTokenChange = onUserAuthTokenChange,
            )
        }
        Spacer(Modifier.height(SettingsDimensions.SegmentGap))
    }
}
