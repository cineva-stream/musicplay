/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.screens.settings

import com.cinevagroup.musicplay.constants.AppFontPreference

sealed interface SettingsUiEvent {
    data class SelectAccentColor(val colorHex: String) : SettingsUiEvent
    data class SelectFont(val preference: AppFontPreference) : SettingsUiEvent
    object DismissError : SettingsUiEvent
}
