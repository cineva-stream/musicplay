/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.scaffold

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.cinevagroup.musicplay.LocalAnimationsDisabled
import com.cinevagroup.musicplay.constants.InnerTubeCookieKey
import com.cinevagroup.musicplay.constants.SpotifyAccountAvatarUrlKey
import com.cinevagroup.musicplay.constants.SpotifyAccountNameKey
import com.cinevagroup.musicplay.constants.SpotifyConnectedKey
import com.cinevagroup.musicplay.constants.UseSpotifyHomeKey
import com.cinevagroup.musicplay.innertube.utils.hasYouTubeLoginCookie
import com.cinevagroup.musicplay.ui.component.glass.GlassState
import com.cinevagroup.musicplay.ui.screens.Screens
import com.cinevagroup.musicplay.ui.screens.news.NewsViewModel
import com.cinevagroup.musicplay.ui.screens.search.OnlineSearchResultRoutePrefix
import com.cinevagroup.musicplay.ui.screens.search.SearchMorphingTopBar
import com.cinevagroup.musicplay.ui.state.UpdateState
import com.cinevagroup.musicplay.utils.rememberPreference

@Composable
internal fun ScaffoldNavigationRailChrome(
    appState: ScaffoldAppState,
    modifier: Modifier = Modifier,
    glassState: GlassState? = null,
    disableAnimations: Boolean = LocalAnimationsDisabled.current,
    pureBlack: Boolean = false,
) {
    ScaffoldNavigationRail(
        visible = appState.useRail && appState.shouldShowNavigationBar,
        isTvDevice = appState.isTvDevice,
        useRail = appState.useRail,
        active = appState.searchState.active,
        currentRoute = appState.currentRoute,
        navigationItems = appState.navigationItems,
        topLevelScreens = appState.topLevelScreens,
        navBackStackEntry = appState.navBackStackEntry,
        disableAnimations = disableAnimations,
        pureBlack = pureBlack,
        playerBottomSheetState = appState.playerBottomSheetState,
        tvRailFocusRequester = appState.searchState.tvRailFocusRequester,
        searchBarFocusRequester = appState.searchState.searchBarFocusRequester,
        contentAreaFocusRequester = appState.searchState.contentAreaFocusRequester,
        onPrimaryNavigationClick = appState.handlePrimaryNavigationClick,
        glassState = glassState,
        modifier = modifier,
    )
}

@Composable
internal fun ScaffoldTopBarChrome(
    appState: ScaffoldAppState,
    navController: NavHostController,
    scaffoldGlassState: ScaffoldGlassState,
    modifier: Modifier = Modifier,
    pureBlack: Boolean = false,
    splashDone: Boolean = true,
    disableAnimations: Boolean = LocalAnimationsDisabled.current,
) {
    val accountName by appState.homeViewModel.accountName.collectAsStateWithLifecycle()
    val accountImageUrl by appState.homeViewModel.accountImageUrl.collectAsStateWithLifecycle()
    val accountAccentColor by appState.homeViewModel.accountAccentColor.collectAsStateWithLifecycle()
    val innerTubeCookie by rememberPreference(InnerTubeCookieKey, "")
    val isYtmLoggedIn = remember(innerTubeCookie) { hasYouTubeLoginCookie(innerTubeCookie) }
    val spotifyConnected by rememberPreference(SpotifyConnectedKey, false)
    val spotifyAccountName by rememberPreference(SpotifyAccountNameKey, "")
    val spotifyAvatarUrl by rememberPreference(SpotifyAccountAvatarUrlKey, "")
    val useSpotifyHome by rememberPreference(UseSpotifyHomeKey, false)
    val showSpotifyProfile = spotifyConnected && (useSpotifyHome || !isYtmLoggedIn)
    val resolvedAvatarUrl = if (showSpotifyProfile) spotifyAvatarUrl.ifBlank { accountImageUrl } else accountImageUrl
    val resolvedAccountName = if (showSpotifyProfile) spotifyAccountName.ifBlank { accountName } else accountName

    val isSearchRoute = appState.currentRoute == Screens.Search.route
    val isSearchResultRoute = appState.currentRoute?.startsWith(OnlineSearchResultRoutePrefix) == true
    val isUnifiedSearchRoute = isSearchRoute || isSearchResultRoute

    Box(modifier = modifier.fillMaxWidth()) {
        if (isUnifiedSearchRoute || appState.searchState.active) {
            val newsViewModel: NewsViewModel = hiltViewModel()
            val hasUnreadNews by newsViewModel.hasUnreadNews.collectAsStateWithLifecycle()
            val hasUpdate =
                splashDone &&
                    (appState.updateState is UpdateState.SoftUpdate || appState.updateState is UpdateState.CriticalUpdate)
            val searchHeaderConnection =
                appState.scrollController.searchScrollBehavior.nestedScrollConnection as? HeaderScrollConnection
            val collapseProgress: () -> Float = remember(searchHeaderConnection, isSearchRoute) {
                {
                    if (isSearchRoute) {
                        if (searchHeaderConnection?.isBound == true) {
                            searchHeaderConnection.scrollProgress()
                        } else {
                            0f
                        }
                    } else {
                        1f
                    }
                }
            }
            SearchMorphingTopBar(
                searchState = appState.searchState,
                navController = navController,
                collapseProgress = collapseProgress,
                glassState = scaffoldGlassState.effectiveGlassState,
                isMiniPlayerVisible = appState.isMiniPlayerVisible,
                disableAnimations = disableAnimations,
                pureBlack = pureBlack,
                blurRadius = appState.blurRadius,
                blurNavBar = appState.blurNavBar,
                avatarUrl = resolvedAvatarUrl,
                accountName = resolvedAccountName,
                accentColor = accountAccentColor,
                hasUnreadNews = hasUnreadNews,
                hasUpdate = hasUpdate,
                isSearchResultRoute = isSearchResultRoute,
                isSearchTab = isSearchRoute,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        } else {
            ScaffoldTopAppBar(
                visible = appState.shouldShowTopBar,
                navController = navController,
                navBackStackEntry = appState.navBackStackEntry,
                scrollController = appState.scrollController,
                useRail = appState.useRail,
                pureBlack = pureBlack,
                splashDone = splashDone,
                updateState = appState.updateState,
                avatarUrl = resolvedAvatarUrl,
                accountName = resolvedAccountName,
                accentColor = accountAccentColor,
                glassState = scaffoldGlassState.effectiveGlassState,
                blurRadius = appState.blurRadius,
                blurNavBar = appState.blurNavBar,
            )
        }
    }
}

@Composable
internal fun ScaffoldChrome(
    appState: ScaffoldAppState,
    navController: NavHostController,
    scaffoldGlassState: ScaffoldGlassState,
    modifier: Modifier = Modifier,
    pureBlack: Boolean = false,
    splashDone: Boolean = true,
    disableAnimations: Boolean = LocalAnimationsDisabled.current,
    content: @Composable () -> Unit,
) {
    @Suppress("UnusedMaterial3ScaffoldPaddingParameter")
    Scaffold(
        topBar = {
            ScaffoldTopBarChrome(
                appState = appState,
                navController = navController,
                scaffoldGlassState = scaffoldGlassState,
                pureBlack = pureBlack,
                splashDone = splashDone,
                disableAnimations = disableAnimations,
            )
        },
        bottomBar = {},
        containerColor = Color.Transparent,
        modifier = modifier.fillMaxSize(),
    ) { _ ->
        content()
    }
}
