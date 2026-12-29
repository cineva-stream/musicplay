/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.screens.settings

import com.cinevagroup.musicplay.constants.AppFontPreference
import com.cinevagroup.musicplay.data.repository.UserSettings

data class SettingsUiState(
    val isDarkTheme: Boolean = true,
    val activeAccentHex: String = "ED5564",
    val fontPreference: AppFontPreference = AppFontPreference.DEFAULT,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

fun UserSettings.toUiState() = SettingsUiState(
    isDarkTheme = this.isDarkTheme,
    activeAccentHex = this.themeColorHex.removePrefix("#"),
    fontPreference = this.fontPreference,
)
