/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.scaffold

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.navigation.NavHostController
import com.cinevagroup.musicplay.LocalAnimationsDisabled
import com.cinevagroup.musicplay.constants.UpdateChannel
import com.cinevagroup.musicplay.ui.component.LocalMenuState
import com.cinevagroup.musicplay.ui.component.LocalMusicPlayPopupSheetHost
import com.cinevagroup.musicplay.ui.component.sheet.musicPlaySheetBackdropRecession
import com.cinevagroup.musicplay.ui.navigation.NavigationHost
import com.cinevagroup.musicplay.ui.screens.recap.RecapTransitionState
import com.cinevagroup.musicplay.ui.utils.LocalAppContentObscured
import com.cinevagroup.musicplay.ui.utils.homeBackdropFadeAlpha

@Composable
internal fun ScaffoldBody(
    navController: NavHostController,
    appState: ScaffoldAppState,
    scaffoldGlassState: ScaffoldGlassState,
    updateChannel: UpdateChannel,
    playerExpansionFraction: () -> Float = { 0f },
    modifier: Modifier = Modifier,
    disableAnimations: Boolean = LocalAnimationsDisabled.current,
) {
    val menuState = LocalMenuState.current
    val popupSheetHost = LocalMusicPlayPopupSheetHost.current
    // Discrete derived flag: composition re-runs only when the threshold flips,
    // while the continuous fraction itself stays in the draw phase below.
    val playerExpanded by remember(playerExpansionFraction, disableAnimations) {
        derivedStateOf {
            !disableAnimations && playerExpansionFraction().coerceIn(0f, 1f) > 0.9f
        }
    }

    val isObscured = LocalAppContentObscured.current.value

    NavigationHost(
        navController = navController,
        topAppBarScrollBehavior = appState.scrollController.topAppBarScrollBehavior,
        glassState = scaffoldGlassState.effectiveGlassState,
        isGlassActive = {
            if (disableAnimations) {
                true
            } else {
                val glassState = scaffoldGlassState.effectiveGlassState
                glassState?.hasContent != true || playerExpansionFraction() <= 0.001f
            }
        },
        updateState = appState.updateState,
        modifier = modifier
            .fillMaxSize()
            .then(if (isObscured) Modifier.clearAndSetSemantics {} else Modifier)
            .musicPlaySheetBackdropRecession(
                progressProvider = {
                    val playerProgress = if (disableAnimations) 0f else playerExpansionFraction().coerceIn(0f, 1f)
                    val menuProgress = if (disableAnimations) 0f else menuState.progressProvider().coerceIn(0f, 1f)
                    val popupProgress =
                        if (disableAnimations) 0f else (popupSheetHost?.progressProvider?.invoke() ?: 0f).coerceIn(0f, 1f)
                    val recapProgress = if (disableAnimations) 0f else RecapTransitionState.backdropProgress.coerceIn(0f, 1f)
                    maxOf(playerProgress, menuProgress, popupProgress, recapProgress)
                },
                alphaProvider = {
                    val playerProgress = if (disableAnimations) 0f else playerExpansionFraction().coerceIn(0f, 1f)
                    homeBackdropFadeAlpha(playerProgress)
                },
                enabled = !disableAnimations,
                disableOffscreen = playerExpanded,
            ),
        homeScrollConnection = appState.scrollController.homeScrollBehavior.nestedScrollConnection,
        searchScrollConnection = appState.scrollController.searchScrollBehavior.nestedScrollConnection,
        onClearUpdateBadge = { appState.updateViewModel.dismissUpdate() },
        disableAnimations = disableAnimations,
        isTvDevice = appState.isTvDevice,
        contentAreaFocusRequester = appState.searchState.contentAreaFocusRequester,
        launchMusicRecognitionFromShortcut = appState.launchMusicRecognitionFromShortcut,
        tabOpenedFromShortcut = appState.tabOpenedFromShortcut,
        defaultOpenTab = appState.defaultOpenTab,
        navigationItems = appState.navigationItems,
        updateChannel = updateChannel,
    )
}
