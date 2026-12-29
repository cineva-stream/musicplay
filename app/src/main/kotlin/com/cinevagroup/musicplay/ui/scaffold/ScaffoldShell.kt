/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.scaffold

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.navigation.NavHostController
import com.valentinilk.shimmer.LocalShimmerTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import com.cinevagroup.musicplay.AnimationLevel
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.LocalAnimationLevel
import com.cinevagroup.musicplay.LocalAnimationsDisabled
import com.cinevagroup.musicplay.LocalBlurDisabled
import com.cinevagroup.musicplay.LocalMarqueeEnabled
import com.cinevagroup.musicplay.LocalPlayerAwareWindowInsets
import com.cinevagroup.musicplay.LocalSettingsLayout
import com.cinevagroup.musicplay.LocalTransitionBlurEnabled
import com.cinevagroup.musicplay.SettingsLayout
import com.cinevagroup.musicplay.constants.CropThumbnailToSquareKey
import com.cinevagroup.musicplay.constants.DisableBlurKey
import com.cinevagroup.musicplay.constants.HomeBackgroundStyle
import com.cinevagroup.musicplay.constants.PixelMascotOverlayEnabledKey
import com.cinevagroup.musicplay.constants.SearchSource
import com.cinevagroup.musicplay.constants.SplashParticleTierCeilingKey
import com.cinevagroup.musicplay.constants.SplashParticleTierKey
import com.cinevagroup.musicplay.constants.SplashShapePreference
import com.cinevagroup.musicplay.constants.SplashShapePreferenceKey
import com.cinevagroup.musicplay.constants.SwipeToSongKey
import com.cinevagroup.musicplay.constants.TransitionBlurKey
import com.cinevagroup.musicplay.constants.UpdateChannel
import com.cinevagroup.musicplay.db.MusicDatabase
import com.cinevagroup.musicplay.download.DownloadUtil
import com.cinevagroup.musicplay.home.effects.HomeBackgroundSettings
import com.cinevagroup.musicplay.home.effects.LocalHomeBackgroundStyle
import com.cinevagroup.musicplay.home.effects.ScreenBackground
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.playback.video.YouTubeVideoModeState
import com.cinevagroup.musicplay.ui.PlayerViewModel
import com.cinevagroup.musicplay.ui.component.LocalMenuState
import com.cinevagroup.musicplay.ui.component.LocalMusicPlayPopupSheetHost
import com.cinevagroup.musicplay.ui.component.MenuState
import com.cinevagroup.musicplay.ui.component.MusicPlayPopupSheetHost
import com.cinevagroup.musicplay.ui.component.MusicPlayPopupSheetHostState
import com.cinevagroup.musicplay.ui.component.glass.GlassConfig
import com.cinevagroup.musicplay.ui.component.glass.LocalGlassConfig
import com.cinevagroup.musicplay.ui.component.glass.LocalGlassState
import com.cinevagroup.musicplay.ui.component.mascot.MusicPlayGlobalMascotOverlay
import com.cinevagroup.musicplay.ui.component.mascot.MusicPlayMascotDismissStore
import com.cinevagroup.musicplay.ui.component.sheet.musicPlaySheetBackdropRecession
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.utils.rememberEnumPreference
import com.cinevagroup.musicplay.utils.rememberPreference
import com.cinevagroup.musicplay.ui.component.shimmer.ShimmerTheme
import com.cinevagroup.musicplay.ui.component.splash.ParticleEngine
import com.cinevagroup.musicplay.ui.component.splash.ParticleTier
import com.cinevagroup.musicplay.ui.component.splash.SplashOverlay
import com.cinevagroup.musicplay.ui.component.splash.SplashRevealRiseDp
import com.cinevagroup.musicplay.ui.component.splash.particleRipples
import com.cinevagroup.musicplay.ui.haptics.LocalMusicPlayHaptics
import com.cinevagroup.musicplay.ui.main.LocalCropThumbnailToSquare
import com.cinevagroup.musicplay.ui.main.LocalDatabase
import com.cinevagroup.musicplay.ui.main.LocalDownloadUtil
import com.cinevagroup.musicplay.ui.main.LocalPlayerConnection
import com.cinevagroup.musicplay.ui.main.LocalPureBlack
import com.cinevagroup.musicplay.ui.main.LocalSnackbarHostState
import com.cinevagroup.musicplay.ui.main.LocalSwipeToSong
import com.cinevagroup.musicplay.ui.main.LocalSyncUtils
import com.cinevagroup.musicplay.ui.navigation.isArtworkDetailRoute
import com.cinevagroup.musicplay.ui.player.host.PlayerOverlayHost
import com.cinevagroup.musicplay.ui.player.video.LocalResolvedTrackVideo
import com.cinevagroup.musicplay.ui.player.video.VideoModeOverlay
import com.cinevagroup.musicplay.ui.player.video.rememberResolvedTrackVideo
import com.cinevagroup.musicplay.ui.system.SystemBarController
import com.cinevagroup.musicplay.ui.system.rememberBarScrollVisibility
import com.cinevagroup.musicplay.ui.theme.LocalScrollCurveSpec
import com.cinevagroup.musicplay.ui.theme.LocalScrollCurveViewport
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.ScrollCurveSpec
import com.cinevagroup.musicplay.ui.theme.rememberScrollCurveViewport
import com.cinevagroup.musicplay.ui.theme.scrollCurveViewport
import com.cinevagroup.musicplay.ui.utils.LocalAppContentObscured
import com.cinevagroup.musicplay.ui.utils.LocalGlobalVisibility
import com.cinevagroup.musicplay.ui.utils.LocalPlayerBackdropAlpha
import com.cinevagroup.musicplay.ui.utils.LocalPlayerIsExpanded
import com.cinevagroup.musicplay.ui.utils.homeBackdropFadeAlpha
import com.cinevagroup.musicplay.utils.SyncUtils

@Composable
fun ScaffoldShell(
    activity: ComponentActivity,
    navController: NavHostController,
    database: MusicDatabase,
    downloadUtil: DownloadUtil,
    syncUtils: SyncUtils,
    playerConnection: PlayerConnection?,
    systemBarController: SystemBarController,
    playerViewModel: PlayerViewModel,
    menuState: MenuState,
    updateChannel: UpdateChannel,
    isHomeScreenVisible: Boolean,
    playerExpansionFraction: () -> Float = { 0f },
    onExpansionFraction: (() -> Float) -> Unit,
    disableAnimations: Boolean,
    animationLevel: AnimationLevel = AnimationLevel.FULL,
    settingsLayout: SettingsLayout = SettingsLayout.LIST,
    marqueeEnabled: Boolean = true,
    scrollCurveEnabled: Boolean = true,
    splashEnabled: Boolean,
    useDarkTheme: Boolean,
    pureBlack: Boolean,
    homeBackgroundStyle: HomeBackgroundStyle,
    homeBackgroundParallaxEnabled: Boolean,
    homeBackgroundParallaxStrength: Float,
    homeBackgroundBrightness: Float,
    homeBackgroundDotGridWave: Boolean = false,
    contentAlpha: () -> Float,
    contentMounted: Boolean,
    contentVisible: Boolean,
    onPrewarmStart: () -> Unit,
    onBurstStart: () -> Unit,
    splashDone: Boolean,
    onSplashDismiss: () -> Unit,
    pendingIntent: Intent?,
    onClearPendingIntent: () -> Unit,
    pendingBackupRestoreUri: Uri?,
    onClearPendingBackupRestoreUri: () -> Unit,
    aodModeLaunchRequestCount: Int,
    onResetAodLaunchRequestCount: () -> Unit,
    onHandleIntent: (Intent?, NavHostController) -> Unit,
) {
    val rootBackgroundColor = if (pureBlack) Color.Black else MaterialTheme.colorScheme.surface
    val isParticlesBg = homeBackgroundStyle == HomeBackgroundStyle.PARTICLES
    var savedParticleTier by rememberEnumPreference(SplashParticleTierKey, defaultValue = ParticleTier.MEDIUM)
    var savedParticleCeiling by rememberEnumPreference(SplashParticleTierCeilingKey, defaultValue = ParticleTier.HIGH)
    val sharedParticleEngine = remember(isParticlesBg) {
        if (isParticlesBg) {
            ParticleEngine(
                initialTier = savedParticleTier,
                savedCeiling = savedParticleCeiling,
                onSaveTier = { tier, ceiling ->
                    savedParticleTier = tier
                    if (ceiling != null) savedParticleCeiling = ceiling
                },
                includeFloaters = true,
            )
        } else {
            null
        }
    }
    val shouldPlayParticlesIntro = remember(isParticlesBg) {
        isParticlesBg && splashEnabled && !splashDone
    }
    var previousSplashEnabled by remember { mutableStateOf(splashEnabled) }
    val splashShapePreference by rememberEnumPreference(
        SplashShapePreferenceKey,
        defaultValue = SplashShapePreference.LOGO,
    )
    var previousSplashShape by remember { mutableStateOf(splashShapePreference) }
    var previewReplayTrigger by remember { mutableIntStateOf(0) }
    var showPreviewOverlay by remember { mutableStateOf(false) }
    LaunchedEffect(splashEnabled) {
        if (splashEnabled && !previousSplashEnabled) {
            previewReplayTrigger++
            if (homeBackgroundStyle != HomeBackgroundStyle.PARTICLES) {
                showPreviewOverlay = true
            }
        }
        previousSplashEnabled = splashEnabled
    }
    LaunchedEffect(splashShapePreference) {
        if (splashShapePreference != previousSplashShape) {
            previousSplashShape = splashShapePreference
            if (splashEnabled) {
                previewReplayTrigger++
                if (homeBackgroundStyle != HomeBackgroundStyle.PARTICLES) {
                    showPreviewOverlay = true
                }
            }
        }
    }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(rootBackgroundColor)
            .let { if (sharedParticleEngine != null) it.particleRipples(sharedParticleEngine) else it },
    ) {
        val appState = rememberScaffoldAppState(
            activity = activity,
            navController = navController,
            playerViewModel = playerViewModel,
            updateChannel = updateChannel,
            maxHeight = maxHeight,
            pendingIntent = pendingIntent,
            onClearPendingIntent = onClearPendingIntent,
            onHandleIntent = onHandleIntent,
        )

        val isAppContentObscuredState = remember(playerExpansionFraction) {
            derivedStateOf { playerExpansionFraction() >= 0.99f }
        }
        val homeBackdropAlphaProvider: () -> Float = remember(playerExpansionFraction, disableAnimations) {
            {
                val playerProgress = if (disableAnimations) 0f else playerExpansionFraction().coerceIn(0f, 1f)
                homeBackdropFadeAlpha(playerProgress)
            }
        }

        val scaffoldGlassState = rememberScaffoldGlassState(blurNavBar = appState.blurNavBar)
        val (disableBlur) = rememberPreference(DisableBlurKey, false)
        val (transitionBlur) = rememberPreference(TransitionBlurKey, true)
        val (swipeToSongEnabled) = rememberPreference(SwipeToSongKey, false)
        val (cropThumbnailToSquare) = rememberPreference(CropThumbnailToSquareKey, false)
        val (pixelMascotOverlayEnabled) = rememberPreference(PixelMascotOverlayEnabledKey, defaultValue = true)
        val glassConfig = remember(disableBlur, appState.blurRadius, disableAnimations) {
            GlassConfig(
                disableBlur = disableBlur,
                blurStrengthPx = (appState.blurRadius / SettingsDimensions.BlurRadiusDefault) * 25f,
                enableProgressiveBlur = !disableAnimations,
            )
        }

        val snackbarHostState = remember { SnackbarHostState() }
        val popupSheetHost = remember { MusicPlayPopupSheetHostState() }
        val scrollCurveSpec = remember(scrollCurveEnabled) { ScrollCurveSpec(enabled = scrollCurveEnabled) }
        val scrollCurveViewport = rememberScrollCurveViewport()

        val tokens = LocalMusicPlayDesignTokens.current
        CompositionLocalProvider(
            LocalMusicPlayHaptics provides appState.musicPlayHaptics,
            LocalHapticFeedback provides appState.customHaptic,
            LocalAnimationsDisabled provides disableAnimations,
            LocalAnimationLevel provides animationLevel,
            LocalSettingsLayout provides settingsLayout,
            LocalPureBlack provides pureBlack,
            LocalSwipeToSong provides swipeToSongEnabled,
            LocalCropThumbnailToSquare provides cropThumbnailToSquare,
            LocalBlurDisabled provides (scaffoldGlassState.effectiveGlassState == null),
            LocalTransitionBlurEnabled provides (transitionBlur && !disableBlur && !disableAnimations && !tokens.pixelCornersEnabled),
            LocalGlassConfig provides glassConfig,
            LocalMarqueeEnabled provides marqueeEnabled,
            LocalScrollCurveSpec provides scrollCurveSpec,
            LocalScrollCurveViewport provides scrollCurveViewport,
            LocalHomeBackgroundStyle provides HomeBackgroundSettings(
                style = homeBackgroundStyle,
                parallaxEnabled = homeBackgroundParallaxEnabled,
                parallaxSensitivity = homeBackgroundParallaxStrength,
                brightness = homeBackgroundBrightness,
                dotGridWave = homeBackgroundDotGridWave,
            ),
            LocalDatabase provides database,
            LocalContentColor provides if (pureBlack) Color.White else contentColorFor(MaterialTheme.colorScheme.surface),
            LocalPlayerConnection provides playerConnection,
            LocalPlayerAwareWindowInsets provides appState.playerAwareWindowInsets,
            LocalDownloadUtil provides downloadUtil,
            LocalShimmerTheme provides ShimmerTheme,
            LocalSyncUtils provides syncUtils,
            LocalSnackbarHostState provides snackbarHostState,
            LocalMenuState provides menuState,
            LocalMusicPlayPopupSheetHost provides popupSheetHost,
            LocalGlobalVisibility provides isHomeScreenVisible,
            LocalPlayerIsExpanded provides appState.playerBottomSheetState.isExpanded,
            LocalAppContentObscured provides isAppContentObscuredState,
            LocalPlayerBackdropAlpha provides homeBackdropAlphaProvider,
        ) {
            val currentRoute = appState.navBackStackEntry?.destination?.route
            val isOpaqueDetailRoute = isArtworkDetailRoute(currentRoute) ||
                currentRoute == "spotify_liked_songs" ||
                currentRoute?.startsWith("year_in_music") == true
            val isBgVisible = LocalGlobalVisibility.current &&
                contentVisible &&
                !LocalAppContentObscured.current.value &&
                !isOpaqueDetailRoute
            if (sharedParticleEngine != null) {
                SplashOverlay(
                    isDark = useDarkTheme,
                    onBurstStart = onBurstStart,
                    onPrewarmStart = onPrewarmStart,
                    onDismiss = onSplashDismiss,
                    persistAsBackground = true,
                    externalEngine = sharedParticleEngine,
                    playIntro = shouldPlayParticlesIntro,
                    isBackgroundVisible = isBgVisible,
                    backgroundBrightness = homeBackgroundBrightness,
                    replayTrigger = previewReplayTrigger,
                )
            } else {
                ScreenBackground(
                    isVisible = isBgVisible,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (contentMounted || !splashEnabled) {
                Row(
                    modifier = Modifier
                        .graphicsLayer {
                            val alphaValue = contentAlpha()
                            alpha = alphaValue
                            translationY = (1f - alphaValue) * SplashRevealRiseDp.dp.toPx()
                            compositingStrategy = CompositingStrategy.ModulateAlpha
                        }
                        .pointerInput(contentVisible) {
                            if (!contentVisible) {
                                awaitPointerEventScope {
                                    while (true) awaitPointerEvent().changes.forEach { it.consume() }
                                }
                            }
                        },
                ) {
                    val barScrollVisibility = rememberBarScrollVisibility()

                    ScaffoldNavigationRailChrome(
                        appState = appState,
                        glassState = scaffoldGlassState.effectiveGlassState,
                        disableAnimations = disableAnimations,
                        pureBlack = pureBlack,
                    )

                    Box(
                        modifier = Modifier.fillMaxSize().nestedScroll(barScrollVisibility.nestedScrollConnection),
                    ) {
                        ScaffoldChrome(
                            appState = appState,
                            navController = navController,
                            scaffoldGlassState = scaffoldGlassState,
                            pureBlack = pureBlack,
                            splashDone = splashDone,
                            disableAnimations = disableAnimations,
                        ) {
        CompositionLocalProvider(LocalGlassState provides scaffoldGlassState.effectiveGlassState) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .scrollCurveViewport(scrollCurveViewport),
                                ) {
                                    ScaffoldBody(
                                        navController = navController,
                                        appState = appState,
                                        scaffoldGlassState = scaffoldGlassState,
                                        updateChannel = updateChannel,
                                        playerExpansionFraction = playerExpansionFraction,
                                    )
                                }
                            }
                        }

                        val isPlayerSheetBackdropActive by remember(menuState, popupSheetHost, disableAnimations) {
                            derivedStateOf {
                                if (disableAnimations) {
                                    false
                                } else {
                                    val menuProgress = menuState.progressProvider().coerceIn(0f, 1f)
                                    val popupProgress =
                                        (popupSheetHost.progressProvider?.invoke() ?: 0f).coerceIn(0f, 1f)
                                    maxOf(menuProgress, popupProgress) > 0.001f
                                }
                            }
                        }

                        // Note: scaffoldGlassState.effectiveGlassState is shared across
                        // ScaffoldBody, PlayerOverlayHost, MusicPlayPopupSheetHost, and MusicPlaySnackbarPillHost,
                        // so discard() is intentionally skipped here to avoid flashing overlays to foundationColor.
                        PlayerOverlayScope(
                            playerViewModel = playerViewModel,
                            navController = navController,
                            appState = appState,
                            scaffoldGlassState = scaffoldGlassState,
                            menuState = menuState,
                            popupSheetHost = popupSheetHost,
                            isPlayerSheetBackdropActive = isPlayerSheetBackdropActive,
                            systemBarController = systemBarController,
                            activity = activity,
                            aodModeLaunchRequestCount = aodModeLaunchRequestCount,
                            onResetAodLaunchRequestCount = onResetAodLaunchRequestCount,
                            useDarkTheme = useDarkTheme,
                            pureBlack = pureBlack,
                            disableAnimations = disableAnimations,
                            onExpansionFraction = onExpansionFraction,
                            scrollVisibilityFactor = barScrollVisibility.scrollVisibilityFactor,
                            modifier = Modifier.fillMaxSize(),
                        )

                        MascotOverlayScope(
                            playerViewModel = playerViewModel,
                            playerConnection = playerConnection,
                            pixelMascotOverlayEnabled = pixelMascotOverlayEnabled,
                            appState = appState,
                            snackbarHostState = snackbarHostState,
                            modifier = Modifier.fillMaxSize(),
                        )

                        CompositionLocalProvider(LocalGlassState provides scaffoldGlassState.effectiveGlassState) {
                            MusicPlayPopupSheetHost(state = popupSheetHost, modifier = Modifier.fillMaxSize())
                        }

                        GlobalDialogsHost(
                            navController = navController,
                            networkBannerState = appState.networkBannerState,
                            pendingBackupRestoreUri = pendingBackupRestoreUri,
                            onDismissBackupRestore = onClearPendingBackupRestoreUri,
                            splashDone = splashDone,
                            shouldShowTopBar = appState.shouldShowTopBar,
                            topInset = appState.topInset,
                            updateChannel = updateChannel,
                            coroutineScope = appState.coroutineScope,
                        )

                        MusicPlaySnackbarPillHost(
                            hostState = snackbarHostState,
                            glassState = scaffoldGlassState.effectiveGlassState,
                            blurRadius = appState.blurRadius,
                            pureBlack = pureBlack,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .statusBarsPadding()
                                .padding(top = 36.dp, start = 16.dp, end = 16.dp),
                        )
                    }
                }
            }
            if (sharedParticleEngine == null && splashEnabled && (!splashDone || showPreviewOverlay)) {
                key(previewReplayTrigger) {
                    SplashOverlay(
                        isDark = useDarkTheme,
                        onBurstStart = onBurstStart,
                        onPrewarmStart = onPrewarmStart,
                        onDismiss = {
                            showPreviewOverlay = false
                            if (!splashDone) onSplashDismiss()
                        },
                        persistAsBackground = false,
                        includeFloaters = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerOverlayScope(
    playerViewModel: PlayerViewModel,
    navController: NavHostController,
    appState: ScaffoldAppState,
    scaffoldGlassState: ScaffoldGlassState,
    menuState: MenuState,
    popupSheetHost: MusicPlayPopupSheetHostState,
    isPlayerSheetBackdropActive: Boolean,
    systemBarController: SystemBarController,
    activity: ComponentActivity,
    aodModeLaunchRequestCount: Int,
    onResetAodLaunchRequestCount: () -> Unit,
    useDarkTheme: Boolean,
    pureBlack: Boolean,
    disableAnimations: Boolean,
    onExpansionFraction: (() -> Float) -> Unit,
    scrollVisibilityFactor: Float,
    modifier: Modifier = Modifier,
) {
    val trackVideoKey by playerViewModel.trackVideoKey.collectAsStateWithLifecycle()
    val resolvedVideo = rememberResolvedTrackVideo(
        key = trackVideoKey,
        forceTrackEnabled = YouTubeVideoModeState.isFullscreen,
    )
    CompositionLocalProvider(LocalResolvedTrackVideo provides resolvedVideo) {
        PlayerOverlayHost(
            modifier = modifier
                .musicPlaySheetBackdropRecession(
                    progressProvider = {
                        val menuProgress =
                            if (disableAnimations) 0f else menuState.progressProvider().coerceIn(0f, 1f)
                        val popupProgress =
                            if (disableAnimations) {
                                0f
                            } else {
                                (popupSheetHost.progressProvider?.invoke() ?: 0f).coerceIn(0f, 1f)
                            }
                        maxOf(menuProgress, popupProgress)
                    },
                    alphaProvider = { 1f },
                    enabled = !disableAnimations,
                    disableOffscreen = !isPlayerSheetBackdropActive,
                ),
            navController = navController,
            sheetState = appState.playerBottomSheetState,
            shouldShowNav = appState.shouldShowNavigationBar,
            isYearInMusic = appState.isYearInMusicScreen,
            useRail = appState.useRail,
            glassState = scaffoldGlassState.effectiveGlassState,
            blurRadius = appState.blurRadius,
            pureBlack = pureBlack,
            playerViewModel = playerViewModel,
            blurNavBar = appState.blurNavBar,
            homeViewModel = appState.homeViewModel,
            systemBarController = systemBarController,
            window = activity.window,
            aodModeLaunchRequestCount = aodModeLaunchRequestCount,
            onResetAodLaunchRequestCount = onResetAodLaunchRequestCount,
            useDarkTheme = useDarkTheme,
            shouldShowHomeShuffleButton = appState.shouldShowHomeShuffleButton,
            navigationItems = appState.navigationItems,
            navBackStackEntry = appState.navBackStackEntry,
            handlePrimaryNavigationClick = appState.handlePrimaryNavigationClick,
            onSearchItemDoubleClick = {
                appState.searchState.onSearchSourceChange(SearchSource.ONLINE)
                appState.searchState.openSearch()
            },
            disableAnimations = disableAnimations,
            navVisibleHeight = appState.navVisibleHeight,
            floatingToolbarBottomPadding = appState.floatingToolbarBottomPadding,
            onExpansionFraction = onExpansionFraction,
            scrollVisibilityFactor = scrollVisibilityFactor,
        )

        if (YouTubeVideoModeState.isFullscreen) {
            VideoModeOverlay(
                playerViewModel = playerViewModel,
                onExitFullscreen = { YouTubeVideoModeState.exitFullscreen() },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun MascotOverlayScope(
    playerViewModel: PlayerViewModel,
    playerConnection: PlayerConnection?,
    pixelMascotOverlayEnabled: Boolean,
    appState: ScaffoldAppState,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val playerUiState by playerViewModel.uiState.collectAsStateWithLifecycle()
    val pixelMascotHiddenToast = stringResource(R.string.pixel_mascot_hidden_toast)
    val pixelMascotRestoreAction = stringResource(R.string.pixel_mascot_restore_action)
    val emptyErrorFlow = remember { MutableStateFlow<PlaybackException?>(null) }
    val idlePlaybackStateFlow = remember { MutableStateFlow(Player.STATE_IDLE) }
    val falsePlayingFlow = remember { MutableStateFlow(false) }
    val playerError by (playerConnection?.error ?: emptyErrorFlow).collectAsStateWithLifecycle()
    val playerPlaybackState by (playerConnection?.playbackState ?: idlePlaybackStateFlow).collectAsStateWithLifecycle()
    val playerIsPlaying by (playerConnection?.isPlaying ?: falsePlayingFlow).collectAsStateWithLifecycle()
    val isMascotActuallyPlaying =
        playerError == null &&
            playerIsPlaying &&
            playerPlaybackState != Player.STATE_IDLE &&
            playerPlaybackState != Player.STATE_ENDED
    MusicPlayGlobalMascotOverlay(
        isPlaying = isMascotActuallyPlaying,
        isMixing = playerUiState.isMixing,
        isFullscreenVideo = YouTubeVideoModeState.isFullscreen,
        overlayEnabled = pixelMascotOverlayEnabled,
        isLiked = playerUiState.isLiked,
        currentTrackId = playerUiState.trackUrl.ifEmpty { null },
        bottomClearanceDp = if (appState.shouldShowNavigationBar) appState.navVisibleHeight + 80.dp else 96.dp,
        onDismissedForFiveMinutes = {
            appState.coroutineScope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = pixelMascotHiddenToast,
                    actionLabel = pixelMascotRestoreAction,
                    duration = SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) {
                    MusicPlayMascotDismissStore.restoreNow()
                }
            }
        },
        modifier = modifier,
    )
}
