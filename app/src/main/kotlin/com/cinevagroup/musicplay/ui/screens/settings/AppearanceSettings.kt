/*
 * MusicPlay (2026) | Original work by Cineva Group
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.screens.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.constants.AppFontPreference
import com.cinevagroup.musicplay.constants.BlurRadiusKey
import com.cinevagroup.musicplay.constants.ChipSortTypeKey
import com.cinevagroup.musicplay.constants.CustomFontNameKey
import com.cinevagroup.musicplay.constants.CustomFontUriKey
import com.cinevagroup.musicplay.constants.DarkModeKey
import com.cinevagroup.musicplay.constants.DefaultOpenTabKey
import com.cinevagroup.musicplay.constants.DisableBlurKey
import com.cinevagroup.musicplay.constants.DotMatrixAccentsKey
import com.cinevagroup.musicplay.constants.DynamicThemeKey
import com.cinevagroup.musicplay.constants.FontPreferenceKey
import com.cinevagroup.musicplay.constants.HeroCarouselRichCardsKey
import com.cinevagroup.musicplay.constants.HomeBackgroundStyle
import com.cinevagroup.musicplay.constants.HomeBackgroundStyleKey
import com.cinevagroup.musicplay.constants.LibraryFilter
import com.cinevagroup.musicplay.constants.MarqueeEnabledKey
import com.cinevagroup.musicplay.constants.PlayerBackgroundStyle
import com.cinevagroup.musicplay.constants.PlayerBackgroundStyleKey
import com.cinevagroup.musicplay.constants.PlayerDesignStyle
import com.cinevagroup.musicplay.constants.PlayerDesignStyleKey
import com.cinevagroup.musicplay.constants.PureBlackKey
import com.cinevagroup.musicplay.constants.QuickPicksDisplayMode
import com.cinevagroup.musicplay.constants.QuickPicksDisplayModeKey
import com.cinevagroup.musicplay.constants.RandomThemeOnStartupKey
import com.cinevagroup.musicplay.constants.ScreenOrientation
import com.cinevagroup.musicplay.constants.ScreenOrientationKey
import com.cinevagroup.musicplay.constants.ScrollCurveEnabledKey
import com.cinevagroup.musicplay.constants.ShowHomeCategoryChipsKey
import com.cinevagroup.musicplay.constants.ShowTagsInLibraryKey
import com.cinevagroup.musicplay.constants.SplashOverlayEnabledKey
import com.cinevagroup.musicplay.constants.SplashShapePreference
import com.cinevagroup.musicplay.constants.SplashShapePreferenceKey
import com.cinevagroup.musicplay.constants.SwipeLeftActionKey
import com.cinevagroup.musicplay.constants.SwipeRightActionKey
import com.cinevagroup.musicplay.constants.SwipeToSongKey
import com.cinevagroup.musicplay.constants.ThumbnailCornerRadius
import com.cinevagroup.musicplay.constants.ThumbnailCornerRadiusKey
import com.cinevagroup.musicplay.ui.component.SongSwipeAction
import com.cinevagroup.musicplay.ui.screens.settings.components.MusicPlaySettingsScaffold
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.CustomFontLoader
import com.cinevagroup.musicplay.ui.theme.TestThemeWrapper
import com.cinevagroup.musicplay.ui.theme.ThemePreviews
import com.cinevagroup.musicplay.ui.utils.backToMain
import com.cinevagroup.musicplay.utils.rememberEnumPreference
import com.cinevagroup.musicplay.utils.rememberPreference

@Composable
fun AppearanceSettings(navController: NavController) {
    val context = LocalContext.current
    val (dynamicTheme, onDynamicThemeChange) =
        rememberPreference(
            DynamicThemeKey,
            defaultValue = true,
        )
    val (randomThemeOnStartup, onRandomThemeOnStartupChange) =
        rememberPreference(
            RandomThemeOnStartupKey,
            defaultValue = false,
        )
    val (darkMode, onDarkModeChange) =
        rememberEnumPreference(
            DarkModeKey,
            defaultValue = DarkMode.AUTO,
        )
    val (pureBlack, onPureBlackChange) = rememberPreference(PureBlackKey, defaultValue = false)
    val (splashOverlayEnabled, onSplashOverlayEnabledChange) =
        rememberPreference(
            SplashOverlayEnabledKey,
            defaultValue = true,
        )
    val (splashShapePreference, onSplashShapePreferenceChange) =
        rememberEnumPreference(
            SplashShapePreferenceKey,
            defaultValue = SplashShapePreference.LOGO,
        )
    val (fontPreference, onFontPreferenceChange) =
        rememberEnumPreference(
            FontPreferenceKey,
            defaultValue = AppFontPreference.DEFAULT,
        )
    val (customFontUri, onCustomFontUriChange) = rememberPreference(CustomFontUriKey, defaultValue = "")
    val (customFontName, onCustomFontNameChange) = rememberPreference(CustomFontNameKey, defaultValue = "")
    val (dotMatrixAccents, onDotMatrixAccentsChange) = rememberPreference(DotMatrixAccentsKey, defaultValue = true)
    val (defaultOpenTab, onDefaultOpenTabChange) =
        rememberEnumPreference(
            DefaultOpenTabKey,
            defaultValue = NavigationTab.HOME,
        )

    val (defaultChip, onDefaultChipChange) =
        rememberEnumPreference(
            key = ChipSortTypeKey,
            defaultValue = LibraryFilter.LIBRARY,
        )
    val (swipeToSong, onSwipeToSongChange) =
        rememberPreference(
            SwipeToSongKey,
            defaultValue = false,
        )
    val (swipeRightActionRaw, onSwipeRightActionRawChange) =
        rememberPreference(
            SwipeRightActionKey,
            defaultValue = SongSwipeAction.DefaultRight.name,
        )
    val (swipeLeftActionRaw, onSwipeLeftActionRawChange) =
        rememberPreference(
            SwipeLeftActionKey,
            defaultValue = SongSwipeAction.DefaultLeft.name,
        )
    val swipeRightAction = SongSwipeAction.parseOrDefault(swipeRightActionRaw, SongSwipeAction.DefaultRight)
    val swipeLeftAction = SongSwipeAction.parseOrDefault(swipeLeftActionRaw, SongSwipeAction.DefaultLeft)
    val (showTagsInLibrary, onShowTagsInLibraryChange) =
        rememberPreference(
            ShowTagsInLibraryKey,
            defaultValue = true,
        )
    val (showHomeCategoryChips, onShowHomeCategoryChipsChange) =
        rememberPreference(
            ShowHomeCategoryChipsKey,
            defaultValue = true,
        )
    val (quickPicksDisplayMode, onQuickPicksDisplayModeChange) =
        rememberEnumPreference(
            QuickPicksDisplayModeKey,
            defaultValue = QuickPicksDisplayMode.HERO,
        )
    val (heroCarouselRichCards, onHeroCarouselRichCardsChange) =
        rememberPreference(
            HeroCarouselRichCardsKey,
            defaultValue = true,
        )
    val (marqueeEnabled, onMarqueeEnabledChange) =
        rememberPreference(
            MarqueeEnabledKey,
            defaultValue = true,
        )
    val (scrollCurveEnabled, onScrollCurveEnabledChange) =
        rememberPreference(
            ScrollCurveEnabledKey,
            defaultValue = true,
        )
    val (screenOrientation, onScreenOrientationChange) =
        rememberEnumPreference(
            ScreenOrientationKey,
            defaultValue = ScreenOrientation.AUTO,
        )
    val (thumbnailCornerRadius) =
        rememberPreference(
            ThumbnailCornerRadiusKey,
            defaultValue = ThumbnailCornerRadius.value,
        )
    val (playerBackgroundStyle) =
        rememberEnumPreference(
            PlayerBackgroundStyleKey,
            defaultValue = PlayerBackgroundStyle.DEFAULT,
        )
    val (playerDesignStyle) =
        rememberEnumPreference(
            PlayerDesignStyleKey,
            defaultValue = PlayerDesignStyle.V4,
        )
    val (blurRadius) =
        rememberPreference(
            BlurRadiusKey,
            defaultValue = SettingsDimensions.BlurRadiusDefault,
        )
    val (disableBlur) =
        rememberPreference(
            DisableBlurKey,
            defaultValue = false,
        )
    val (homeBackgroundStyle) =
        rememberEnumPreference(
            HomeBackgroundStyleKey,
            defaultValue = HomeBackgroundStyle.PARTICLES,
        )

    val coroutineScope = rememberCoroutineScope()
    val fontPickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri: Uri? ->
            if (uri != null) {
                val fontName = CustomFontLoader.displayName(context, uri)
                coroutineScope.launch {
                    val importedFile = CustomFontLoader.importFontToPrivateDir(context, uri)
                    if (importedFile != null) {
                        onCustomFontUriChange(importedFile.absolutePath)
                        onCustomFontNameChange(fontName)
                        onFontPreferenceChange(AppFontPreference.CUSTOM)
                    }
                }
            }
        }

    val pickCustomFont = {
        try {
            fontPickerLauncher.launch(
                arrayOf(
                    "font/ttf",
                    "font/otf",
                    "font/opentype",
                    "application/x-font-ttf",
                    "application/x-font-otf",
                    "application/font-sfnt",
                    "application/octet-stream",
                ),
            )
        } catch (_: Exception) {
        }
    }

    val isSystemInDarkTheme = isSystemInDarkTheme()
    val useDarkTheme =
        remember(darkMode, isSystemInDarkTheme) {
            if (darkMode == DarkMode.AUTO) isSystemInDarkTheme else darkMode == DarkMode.ON
        }

    val state =
        AppearanceUiState(
            dynamicTheme = dynamicTheme,
            randomThemeOnStartup = randomThemeOnStartup,
            darkMode = darkMode,
            useDarkTheme = useDarkTheme,
            pureBlack = pureBlack,
            splashOverlayEnabled = splashOverlayEnabled,
            splashShapePreference = splashShapePreference,
            fontPreference = fontPreference,
            customFontUri = customFontUri,
            customFontName = customFontName,
            dotMatrixAccents = dotMatrixAccents,
            quickPicksDisplayMode = quickPicksDisplayMode,
            heroCarouselRichCards = heroCarouselRichCards,
            defaultOpenTab = defaultOpenTab,
            defaultChip = defaultChip,
            showHomeCategoryChips = showHomeCategoryChips,
            showTagsInLibrary = showTagsInLibrary,
            swipeToSong = swipeToSong,
            swipeRightAction = swipeRightAction,
            swipeLeftAction = swipeLeftAction,
            marqueeEnabled = marqueeEnabled,
            scrollCurveEnabled = scrollCurveEnabled,
            screenOrientation = screenOrientation,
            thumbnailCornerRadius = thumbnailCornerRadius,
            playerBackgroundStyle = playerBackgroundStyle,
            playerDesignStyle = playerDesignStyle,
            blurRadius = blurRadius,
            disableBlur = disableBlur,
            homeBackgroundStyle = homeBackgroundStyle,
        )

    val actions =
        remember(navController) {
            AppearanceUiActions(
                onNavigateUp = navController::navigateUp,
                onNavigateHome = navController::backToMain,
                onNavigateThemeCreator = { navController.navigate(AppearanceContract.THEME_CREATOR_ROUTE) },
                onNavigateGraphics = { navController.navigate(AppearanceContract.GRAPHICS_ROUTE) },
                onDynamicThemeChange = onDynamicThemeChange,
                onRandomThemeOnStartupChange = onRandomThemeOnStartupChange,
                onDarkModeChange = onDarkModeChange,
                onPureBlackChange = onPureBlackChange,
                onSplashOverlayEnabledChange = onSplashOverlayEnabledChange,
                onSplashShapePreferenceChange = onSplashShapePreferenceChange,
                onNavigateCanvas = { navController.navigate(AppearanceContract.CANVAS_ROUTE) },
                onFontPreferenceChange = onFontPreferenceChange,
                onPickCustomFont = pickCustomFont,
                onDotMatrixAccentsChange = onDotMatrixAccentsChange,
                onQuickPicksDisplayModeChange = onQuickPicksDisplayModeChange,
                onHeroCarouselRichCardsChange = onHeroCarouselRichCardsChange,
                onDefaultOpenTabChange = onDefaultOpenTabChange,
                onDefaultChipChange = onDefaultChipChange,
                onShowHomeCategoryChipsChange = onShowHomeCategoryChipsChange,
                onShowTagsInLibraryChange = onShowTagsInLibraryChange,
                onSwipeToSongChange = onSwipeToSongChange,
                onSwipeRightActionChange = { onSwipeRightActionRawChange(it.name) },
                onSwipeLeftActionChange = { onSwipeLeftActionRawChange(it.name) },
                onMarqueeEnabledChange = onMarqueeEnabledChange,
                onScrollCurveEnabledChange = onScrollCurveEnabledChange,
                onScreenOrientationChange = onScreenOrientationChange,
            )
        }

    AppearanceSettingsScreen(
        state = state,
        actions = actions,
    )
}

@Composable
internal fun AppearanceSettingsScreen(
    state: AppearanceSettingsUiState,
    actions: AppearanceSettingsUiActions,
    modifier: Modifier = Modifier,
) {
    MusicPlaySettingsScaffold(
        title = { Text(stringResource(R.string.appearance)) },
        onBackClick = actions.onNavigateUp,
        onBackLongClick = actions.onNavigateHome,
        modifier = modifier,
        scrollable = true,
    ) {
        AppearanceSettingsContent(
            state = state,
            actions = actions,
        )
    }
}

@ThemePreviews
@Composable
private fun AppearanceSettingsPreview() {
    TestThemeWrapper {
        AppearanceSettings(navController = rememberNavController())
    }
}
