/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument
import com.cinevagroup.musicplay.BuildConfig
import com.cinevagroup.musicplay.constants.UpdateChannel
import com.cinevagroup.musicplay.defaultUpdateChannel
import com.cinevagroup.musicplay.musicrecognition.MusicRecognitionRoute
import com.cinevagroup.musicplay.ui.component.glass.GlassState
import com.cinevagroup.musicplay.ui.component.glass.glassRoot
import com.cinevagroup.musicplay.ui.navigation.navigationEnterTransition
import com.cinevagroup.musicplay.ui.navigation.navigationExitTransition
import com.cinevagroup.musicplay.ui.navigation.navigationPopEnterTransition
import com.cinevagroup.musicplay.ui.navigation.navigationPopExitTransition
import com.cinevagroup.musicplay.ui.screens.Screens
import com.cinevagroup.musicplay.ui.screens.settings.NavigationTab
import com.cinevagroup.musicplay.ui.screens.settings.SettingsScreen
import com.cinevagroup.musicplay.ui.screens.settings.UpdateScreen
import com.cinevagroup.musicplay.ui.state.UpdateState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun NavigationHost(
    navController: NavHostController,
    topAppBarScrollBehavior: TopAppBarScrollBehavior,
    glassState: GlassState? = null,
    isGlassActive: () -> Boolean = { true },
    updateState: UpdateState,
    modifier: Modifier = Modifier,
    homeScrollConnection: NestedScrollConnection? = null,
    searchScrollConnection: NestedScrollConnection? = null,
    onClearUpdateBadge: () -> Unit = {},
    disableAnimations: Boolean = false,
    isTvDevice: Boolean = false,
    contentAreaFocusRequester: FocusRequester = remember { FocusRequester() },
    launchMusicRecognitionFromShortcut: Boolean = false,
    tabOpenedFromShortcut: NavigationTab? = null,
    defaultOpenTab: NavigationTab = NavigationTab.HOME,
    navigationItems: List<Screens> = remember(isTvDevice) {
        if (isTvDevice) Screens.TvMainScreens else Screens.MainScreens
    },
    @Suppress("UNUSED_PARAMETER") updateChannel: UpdateChannel = defaultUpdateChannel,
) {
    val topLevelScreens = remember(navigationItems) {
        navigationItems.map(Screens::route)
    }

    SharedTransitionLayout {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            NavHost(
                navController = navController,
                startDestination =
                    if (launchMusicRecognitionFromShortcut) {
                        MusicRecognitionRoute
                    } else {
                        when (tabOpenedFromShortcut ?: defaultOpenTab) {
                            NavigationTab.HOME -> Screens.Home.route
                            NavigationTab.LIBRARY -> Screens.Library.route
                            else -> Screens.Home.route
                        }
                    },
                enterTransition = {
                    navigationEnterTransition(
                        disableAnimations = disableAnimations,
                        topLevelScreens = topLevelScreens,
                    )
                },
                exitTransition = {
                    navigationExitTransition(
                        disableAnimations = disableAnimations,
                        topLevelScreens = topLevelScreens,
                    )
                },
                popEnterTransition = {
                    navigationPopEnterTransition(
                        disableAnimations = disableAnimations,
                        topLevelScreens = topLevelScreens,
                    )
                },
                popExitTransition = {
                    navigationPopExitTransition(
                        disableAnimations = disableAnimations,
                        topLevelScreens = topLevelScreens,
                    )
                },
                modifier =
                    modifier
                        .then(if (glassState != null) Modifier.glassRoot(glassState, isGlassActive) else Modifier)
                        .then(
                            if (isTvDevice) {
                                Modifier
                                    .focusRequester(contentAreaFocusRequester)
                                    .focusGroup()
                                    .focusable()
                            } else {
                                Modifier
                            },
                        ).nestedScroll(
                            topAppBarScrollBehavior.nestedScrollConnection,
                        ),
            ) {
                if (BuildConfig.UPDATER_AVAILABLE) {
                    musicPlayComposable(
                        route = "settings/update?autostart={autostart}&download={download}",
                        arguments =
                            listOf(
                                navArgument("autostart") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                },
                                navArgument("download") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                },
                            ),
                    ) { backStackEntry ->
                        val autostart = backStackEntry.arguments?.let { args ->
                            val raw = args.getString("autostart") ?: args.getString("download")
                            raw == "1" || raw.equals("true", ignoreCase = true)
                        } ?: false

                        UpdateScreen(
                            navController = navController,
                            onUpToDate = onClearUpdateBadge,
                            autostart = autostart,
                        )
                    }
                }

                musicPlayComposable("settings") {
                    SettingsScreen(
                        navController = navController,
                        updateState = updateState,
                        onClearUpdateBadge = onClearUpdateBadge,
                    )
                }

                navigationBuilder(
                    navController,
                    topAppBarScrollBehavior,
                    updateState,
                    disableAnimations,
                    homeScrollConnection = homeScrollConnection,
                    searchScrollConnection = searchScrollConnection,
                )
            }
        }
    }
}