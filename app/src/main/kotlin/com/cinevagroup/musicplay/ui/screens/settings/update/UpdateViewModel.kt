/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.screens.settings.update

import androidx.datastore.preferences.core.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cinevagroup.musicplay.App
import com.cinevagroup.musicplay.constants.DismissedUpdateVersionKey
import com.cinevagroup.musicplay.constants.UpdateChannel
import com.cinevagroup.musicplay.domain.repository.UpdateRepository
import com.cinevagroup.musicplay.models.AppUpdateInfo
import com.cinevagroup.musicplay.ui.state.UpdateState
import com.cinevagroup.musicplay.utils.dataStore
import com.cinevagroup.musicplay.utils.getAsync
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UpdateViewModel @Inject constructor(
    private val updateRepository: UpdateRepository
) : ViewModel() {

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.NoUpdate)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    private suspend fun mapToUpdateState(info: AppUpdateInfo?): UpdateState {
        if (info == null) return UpdateState.NoUpdate
        val dismissedVersion = App.instance.dataStore.getAsync(DismissedUpdateVersionKey)
        val isDismissed = info.versionName == dismissedVersion
        return if (info.isCritical) {
            UpdateState.CriticalUpdate(
                versionName = info.versionName,
                updateUrl = info.updateUrl,
                changelog = info.changelog,
                imageUrl = info.imageUrl,
                isOverlayDismissed = isDismissed,
            )
        } else {
            UpdateState.SoftUpdate(
                versionName = info.versionName,
                updateUrl = info.updateUrl,
                changelog = info.changelog,
                imageUrl = info.imageUrl,
                isOverlayDismissed = isDismissed,
            )
        }
    }

    fun checkUpdates(channel: UpdateChannel) {
        updateRepository.checkForUpdates(channel)
            .onEach { info ->
                _updateState.value = mapToUpdateState(info)
            }
            .launchIn(viewModelScope)
    }

    fun forceCheck(channel: UpdateChannel) {
        updateRepository.forceCheckForUpdates(channel)
            .onEach { info ->
                _updateState.value = mapToUpdateState(info)
            }
            .launchIn(viewModelScope)
    }

    fun dismissUpdate() {
        val currentState = _updateState.value
        val dismissedVersion = when (currentState) {
            is UpdateState.SoftUpdate -> currentState.versionName
            is UpdateState.CriticalUpdate -> currentState.versionName
            else -> null
        }
        if (dismissedVersion != null) {
            viewModelScope.launch {
                App.instance.dataStore.edit { prefs ->
                    prefs[DismissedUpdateVersionKey] = dismissedVersion
                }
            }
        }
        _updateState.value = when (currentState) {
            is UpdateState.SoftUpdate -> currentState.copy(isOverlayDismissed = true)
            is UpdateState.CriticalUpdate -> currentState.copy(isOverlayDismissed = true)
            else -> currentState
        }
    }
}