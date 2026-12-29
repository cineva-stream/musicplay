/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.cinevagroup.musicplay.constants.SpotifyConnectedKey
import com.cinevagroup.musicplay.constants.UseSpotifyHomeKey
import com.cinevagroup.musicplay.musicrecognition.MusicRecognitionRoute
import com.cinevagroup.musicplay.ui.screens.Screens
import com.cinevagroup.musicplay.ui.screens.account.AccountScreen
import com.cinevagroup.musicplay.ui.screens.browse.BrowseScreen
import com.cinevagroup.musicplay.ui.screens.charts.ChartsScreen
import com.cinevagroup.musicplay.ui.screens.history.HistoryScreen
import com.cinevagroup.musicplay.ui.screens.home.HomeScreen
import com.cinevagroup.musicplay.ui.screens.library.LibraryScreen
import com.cinevagroup.musicplay.ui.screens.library.LocalSongScreen
import com.cinevagroup.musicplay.ui.screens.moodandgenres.MoodAndGenresScreen
import com.cinevagroup.musicplay.ui.screens.musicrecognition.MusicRecognitionScreen
import com.cinevagroup.musicplay.ui.screens.newrelease.NewReleaseScreen
import com.cinevagroup.musicplay.ui.screens.news.NewsScreen
import com.cinevagroup.musicplay.ui.screens.news.ViewNewsScreen
import com.cinevagroup.musicplay.ui.screens.search.OnlineSearchResult
import com.cinevagroup.musicplay.ui.screens.search.OnlineSearchResultArgument
import com.cinevagroup.musicplay.ui.screens.search.OnlineSearchResultRoute
import com.cinevagroup.musicplay.ui.screens.search.SearchScreen
import com.cinevagroup.musicplay.ui.screens.spotifyhome.SpotifyHomeScreen
import com.cinevagroup.musicplay.ui.screens.stats.route.StatsScreen
import com.cinevagroup.musicplay.ui.screens.recap.RecapRoute
import com.cinevagroup.musicplay.ui.state.UpdateState
import com.cinevagroup.musicplay.utils.rememberPreference


@OptIn(ExperimentalMaterial3Api::class)
fun NavGraphBuilder.navigationBuilder(
    navController: NavHostController,
    scrollBehavior: TopAppBarScrollBehavior,
    updateState: UpdateState,
    disableAnimations: Boolean = false,
    homeScrollConnection: NestedScrollConnection? = null,
    searchScrollConnection: NestedScrollConnection? = null,
) {
    musicPlayComposable(Screens.Home.route) {
        var useSpotify by rememberPreference(UseSpotifyHomeKey, defaultValue = false)
        val spotifyConnected by rememberPreference(SpotifyConnectedKey, defaultValue = false)
        if (useSpotify && spotifyConnected) {
            SpotifyHomeScreen(
                navController = navController,
                headerScrollConnection = homeScrollConnection,
                onSwitchToYoutube = { useSpotify = false },
            )
        } else {
            HomeScreen(navController, headerScrollConnection = homeScrollConnection)
        }
    }

    musicPlayComposable(Screens.Library.route) {
        LibraryScreen(navController, scrollBehavior = scrollBehavior)
    }
    musicPlayComposable(Screens.Search.route) {
        SearchScreen(
            navController = navController,
            headerScrollConnection = searchScrollConnection,
        )
    }
    musicPlayComposable("local_songs") {
        LocalSongScreen(navController)
    }
    musicPlayComposable("history") {
        HistoryScreen(navController)
    }
    musicPlayComposable("stats") {
        StatsScreen(navController)
    }
    musicPlayComposable("news") {
        NewsScreen(navController)
    }
    musicPlayComposable(
        route = "view_news/{newsId}",
        arguments =
            listOf(
                navArgument("newsId") { type = NavType.StringType },
            ),
    ) {
        ViewNewsScreen(navController)
    }
    musicPlayComposable(
        route = "year_in_music?year={year}",
        arguments =
            listOf(
                navArgument("year") {
                    type = NavType.IntType
                    defaultValue = -1
                },
            ),
    ) { backStackEntry ->
        val selectedYear = backStackEntry.arguments?.getInt("year")?.takeIf { it > 0 }
        RecapRoute(
            navController = navController,
            initialYear = selectedYear,
        )
    }
    musicPlayComposable(MusicRecognitionRoute) {
        MusicRecognitionScreen(navController)
    }
    musicPlayComposable(Screens.MoodAndGenres.route) {
        MoodAndGenresScreen(navController)
    }
    musicPlayComposable("account") {
        AccountScreen(navController, scrollBehavior)
    }
    musicPlayComposable("new_release") {
        NewReleaseScreen(navController)
    }
    musicPlayComposable("charts_screen") {
        ChartsScreen(navController)
    }
    musicPlayComposable(
        route = "browse/{browseId}?params={params}",
        arguments =
            listOf(
                navArgument("browseId") {
                    type = NavType.StringType
                },
                navArgument("params") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) {
        BrowseScreen(
            navController,
            scrollBehavior,
            it.arguments?.getString("browseId"),
        )
    }
    musicPlayComposable(
        route = OnlineSearchResultRoute,
        arguments =
            listOf(
                navArgument(OnlineSearchResultArgument) {
                    type = NavType.StringType
                },
            ),
    ) {
        OnlineSearchResult(navController)
    }

    mediaNavigationRoutes(navController, scrollBehavior)
    settingsNavigationRoutes(navController, updateState)
}
