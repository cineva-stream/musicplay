/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay

import android.app.UiModeManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.datastore.preferences.core.edit
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.first
import com.cinevagroup.musicplay.app.init.rememberAppSplashState
import com.cinevagroup.musicplay.constants.AnimationLevelKey
import com.cinevagroup.musicplay.constants.AppFontPreference
import com.cinevagroup.musicplay.constants.CustomFontUriKey
import com.cinevagroup.musicplay.constants.CustomThemeColorKey
import com.cinevagroup.musicplay.constants.DarkModeKey
import com.cinevagroup.musicplay.constants.DisableAnimationsKey
import com.cinevagroup.musicplay.constants.DotGridWaveKey
import com.cinevagroup.musicplay.constants.DotMatrixAccentsKey
import com.cinevagroup.musicplay.constants.DynamicThemeKey
import com.cinevagroup.musicplay.constants.FontPreferenceKey
import com.cinevagroup.musicplay.constants.HomeBackgroundBrightnessKey
import com.cinevagroup.musicplay.constants.HomeBackgroundParallaxEnabledKey
import com.cinevagroup.musicplay.constants.HomeBackgroundParallaxStrengthKey
import com.cinevagroup.musicplay.constants.HomeBackgroundStyle
import com.cinevagroup.musicplay.constants.HomeBackgroundStyleKey
import com.cinevagroup.musicplay.constants.MarqueeEnabledKey
import com.cinevagroup.musicplay.constants.PureBlackKey
import com.cinevagroup.musicplay.constants.RandomHomeBackgroundOnStartupKey
import com.cinevagroup.musicplay.constants.ScrollCurveEnabledKey
import com.cinevagroup.musicplay.constants.SettingsLayoutKey
import com.cinevagroup.musicplay.constants.UiDesignTokensKey
import com.cinevagroup.musicplay.constants.UpdateChannelKey
import com.cinevagroup.musicplay.constants.UseSystemFontKey
import com.cinevagroup.musicplay.db.MusicDatabase
import com.cinevagroup.musicplay.onboarding.OnboardingViewModel
import com.cinevagroup.musicplay.download.DownloadUtil
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.ui.PlayerViewModel
import com.cinevagroup.musicplay.ui.component.LocalMusicPlayPopupSheetHost
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.MusicPlayPopupSheetHost
import com.cinevagroup.musicplay.ui.component.MusicPlayPopupSheetHostState
import com.cinevagroup.musicplay.ui.rememberDynamicThemeColor
import com.cinevagroup.musicplay.ui.scaffold.ScaffoldShell
import com.cinevagroup.musicplay.ui.screens.onboarding.OnboardingRoute
import com.cinevagroup.musicplay.ui.screens.settings.DarkMode
import com.cinevagroup.musicplay.ui.system.SystemBarController
import com.cinevagroup.musicplay.ui.theme.ArchiveTuneTheme
import com.cinevagroup.musicplay.ui.theme.MusicPlayDesignTokensCodec
import com.cinevagroup.musicplay.utils.SyncUtils
import com.cinevagroup.musicplay.utils.dataStore
import com.cinevagroup.musicplay.utils.isLowRamDevice
import com.cinevagroup.musicplay.utils.rememberEnumPreference
import com.cinevagroup.musicplay.utils.rememberPreference

@Composable
fun MusicPlayApp(
    activity: ComponentActivity,
    database: MusicDatabase,
    downloadUtil: DownloadUtil,
    syncUtils: SyncUtils,
    playerConnection: PlayerConnection?,
    systemBarController: SystemBarController,
    playerViewModel: PlayerViewModel,
    onboardingViewModel: OnboardingViewModel,
    pendingIntent: Intent?,
    onClearPendingIntent: () -> Unit,
    pendingBackupRestoreUri: Uri?,
    onClearPendingBackupRestoreUri: () -> Unit,
    aodModeLaunchRequestCount: Int,
    onResetAodLaunchRequestCount: () -> Unit,
    onNavControllerCreated: (NavHostController) -> Unit,
    onHandleIntent: (Intent?, NavHostController) -> Unit,
    isOnboardingCompleted: Boolean?,
    isReady: Boolean,
    onReadyChange: (Boolean) -> Unit,
) {
    val navController = rememberNavController()
    DisposableEffect(navController) {
        onNavControllerCreated(navController)
        onDispose {}
    }

    var playerExpansionFractionProvider by remember { mutableStateOf<() -> Float>({ 0f }) }
    val isHomeScreenVisible by remember {
        derivedStateOf { playerExpansionFractionProvider() < 0.99f }
    }

    val updateChannel by rememberEnumPreference(UpdateChannelKey, defaultValue = defaultUpdateChannel)

    val menuState = remember { MenuState() }

    val enableDynamicTheme by rememberPreference(DynamicThemeKey, defaultValue = true)
    val customThemeColorValue by rememberPreference(CustomThemeColorKey, defaultValue = "default")
    val darkTheme by rememberEnumPreference(DarkModeKey, defaultValue = DarkMode.AUTO)
    val defaultDisableAnimations = remember(activity) { activity.applicationContext.isLowRamDevice() }
    val legacyDisableAnimations by rememberPreference(
        DisableAnimationsKey,
        defaultValue = defaultDisableAnimations,
    )
    val defaultAnimationLevel = if (legacyDisableAnimations) AnimationLevel.OFF else AnimationLevel.FULL
    val animationLevel by rememberEnumPreference(
        AnimationLevelKey,
        defaultValue = defaultAnimationLevel,
    )
    val disableAnimations = animationLevel == AnimationLevel.OFF
    val settingsLayout by rememberEnumPreference(
        SettingsLayoutKey,
        defaultValue = SettingsLayout.BENTO,
    )
    val marqueeEnabled by rememberPreference(
        MarqueeEnabledKey,
        defaultValue = true,
    )
    val scrollCurveEnabled by rememberPreference(
        ScrollCurveEnabledKey,
        defaultValue = true,
    )
    val splashState =
        rememberAppSplashState(
            activity = activity,
            isReady = isReady,
            disableAnimations = disableAnimations,
            onReadyChange = onReadyChange,
        )
    val homeBackgroundStyle by
    rememberEnumPreference(
        HomeBackgroundStyleKey,
        HomeBackgroundStyle.PARTICLES,
    )

    val randomHomeBackgroundOnStartup by
    rememberPreference(
        RandomHomeBackgroundOnStartupKey,
        defaultValue = false,
    )

    val randomStartupStyle =
        remember(randomHomeBackgroundOnStartup) {
            HomeBackgroundStyle.entries.filterNot { it == HomeBackgroundStyle.OFF }.random()
        }

    val effectiveHomeBackgroundStyle =
        if (randomHomeBackgroundOnStartup) {
            randomStartupStyle
        } else {
            homeBackgroundStyle
        }

    val homeBackgroundParallaxEnabled by
    rememberPreference(
        HomeBackgroundParallaxEnabledKey,
        defaultValue = true,
    )
    val homeBackgroundParallaxStrength by rememberPreference(HomeBackgroundParallaxStrengthKey, defaultValue = 0.6f)
    val homeBackgroundBrightness by rememberPreference(HomeBackgroundBrightnessKey, defaultValue = 0.5f)
    val homeBackgroundDotGridWave by rememberPreference(DotGridWaveKey, defaultValue = false)
    val fontPreference by rememberEnumPreference(FontPreferenceKey, defaultValue = AppFontPreference.DEFAULT)
    val customFontUri by rememberPreference(CustomFontUriKey, defaultValue = "")
    val dotMatrixAccents by rememberPreference(DotMatrixAccentsKey, defaultValue = true)
    val rawDesignTokens by rememberPreference(UiDesignTokensKey, defaultValue = "")
    val designTokens = remember(rawDesignTokens) { MusicPlayDesignTokensCodec.decodeOrDefault(rawDesignTokens) }
    val legacyUseSystemFont by rememberPreference(UseSystemFontKey, defaultValue = false)
    val isSystemInDarkTheme = isSystemInDarkTheme()
    val useDarkTheme =
        remember(darkTheme, isSystemInDarkTheme) {
            if (darkTheme == DarkMode.AUTO) isSystemInDarkTheme else darkTheme == DarkMode.ON
        }
    val pureBlackEnabled by rememberPreference(PureBlackKey, defaultValue = false)
    val pureBlack = pureBlackEnabled && useDarkTheme

    val dynamicThemeColorState =
        rememberDynamicThemeColor(
            activity = activity,
            playerConnection = playerConnection,
            enableDynamicTheme = enableDynamicTheme,
            customThemeColorValue = customThemeColorValue,
            isSystemInDarkTheme = isSystemInDarkTheme,
        )

    LaunchedEffect(legacyUseSystemFont) {
        if (!legacyUseSystemFont) return@LaunchedEffect
        val preferences = activity.dataStore.data.first()
        if (preferences[FontPreferenceKey] == null) {
            activity.dataStore.edit { it[FontPreferenceKey] = AppFontPreference.SYSTEM.name }
        }
    }

    LaunchedEffect(isReady, darkTheme) {
        if (!isReady) return@LaunchedEffect
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            activity.getSystemService(UiModeManager::class.java)?.setApplicationNightMode(
                when (darkTheme) {
                    DarkMode.ON -> UiModeManager.MODE_NIGHT_YES
                    DarkMode.OFF -> UiModeManager.MODE_NIGHT_NO
                    DarkMode.AUTO -> UiModeManager.MODE_NIGHT_AUTO
                },
            )
        } else {
            AppCompatDelegate.setDefaultNightMode(
                when (darkTheme) {
                    DarkMode.ON -> AppCompatDelegate.MODE_NIGHT_YES
                    DarkMode.OFF -> AppCompatDelegate.MODE_NIGHT_NO
                    DarkMode.AUTO -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                },
            )
        }
    }

    ArchiveTuneTheme(
        darkTheme = useDarkTheme,
        pureBlack = pureBlack,
        themeColor = dynamicThemeColorState.themeColor,
        seedPalette = if (!enableDynamicTheme) dynamicThemeColorState.seedPalette else null,
        useSystemDynamicColor = dynamicThemeColorState.useSystemDynamicColor,
        disableAnimations = disableAnimations,
        fontPreference = fontPreference,
        customFontUri = customFontUri,
        dotMatrixAccents = dotMatrixAccents,
        designTokens = designTokens,
    ) {
        LaunchedEffect(useDarkTheme) {
            systemBarController.setSystemBarAppearance(useDarkTheme)
        }

        if (isOnboardingCompleted == null || !isReady) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                LoadingIndicator()
            }
            return@ArchiveTuneTheme
        }

        if (isOnboardingCompleted == false || activity.intent.getBooleanExtra("force_onboarding", false)) {
            val onboardingPopupSheetHost = remember { MusicPlayPopupSheetHostState() }
            Box(modifier = Modifier.fillMaxSize()) {
                CompositionLocalProvider(LocalMusicPlayPopupSheetHost provides onboardingPopupSheetHost) {
                    OnboardingRoute(viewModel = onboardingViewModel)
                }
                MusicPlayPopupSheetHost(state = onboardingPopupSheetHost, modifier = Modifier.fillMaxSize())
            }
            return@ArchiveTuneTheme
        }

        Box(modifier = Modifier.fillMaxSize()) {
            ScaffoldShell(
                activity = activity,
                navController = navController,
                database = database,
                downloadUtil = downloadUtil,
                syncUtils = syncUtils,
                playerConnection = playerConnection,
                systemBarController = systemBarController,
                playerViewModel = playerViewModel,
                menuState = menuState,
                updateChannel = updateChannel,
                isHomeScreenVisible = isHomeScreenVisible,
                playerExpansionFraction = { playerExpansionFractionProvider() },
                onExpansionFraction = { playerExpansionFractionProvider = it },
                disableAnimations = disableAnimations,
                animationLevel = animationLevel,
                settingsLayout = settingsLayout,
                marqueeEnabled = marqueeEnabled,
                scrollCurveEnabled = scrollCurveEnabled,
                splashEnabled = splashState.splashEnabled,
                useDarkTheme = useDarkTheme,
                pureBlack = pureBlack,
                homeBackgroundStyle = effectiveHomeBackgroundStyle,
                homeBackgroundParallaxEnabled = homeBackgroundParallaxEnabled,
                homeBackgroundParallaxStrength = homeBackgroundParallaxStrength,
                homeBackgroundBrightness = homeBackgroundBrightness,
                homeBackgroundDotGridWave = homeBackgroundDotGridWave,
                contentAlpha = splashState.contentAlpha,
                contentMounted = splashState.contentMounted,
                contentVisible = splashState.contentVisible,
                onPrewarmStart = splashState.onPrewarmStart,
                onBurstStart = splashState.onBurstStart,
                splashDone = splashState.splashDone,
                onSplashDismiss = splashState.onSplashDismiss,
                pendingIntent = pendingIntent,
                onClearPendingIntent = onClearPendingIntent,
                pendingBackupRestoreUri = pendingBackupRestoreUri,
                onClearPendingBackupRestoreUri = onClearPendingBackupRestoreUri,
                aodModeLaunchRequestCount = aodModeLaunchRequestCount,
                onResetAodLaunchRequestCount = onResetAodLaunchRequestCount,
                onHandleIntent = onHandleIntent,
            )
        }
    }
}
