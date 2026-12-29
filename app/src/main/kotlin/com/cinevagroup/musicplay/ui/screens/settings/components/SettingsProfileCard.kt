/* MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License */

package com.cinevagroup.musicplay.ui.screens.settings.components

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.cinevagroup.musicplay.LocalAnimationsDisabled
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.ui.navigation.ContainerBoundsTransform
import com.cinevagroup.musicplay.ui.navigation.LocalNavAnimatedContentScope
import com.cinevagroup.musicplay.ui.navigation.LocalSharedTransitionScope
import com.cinevagroup.musicplay.ui.navigation.UnclippedOverlayClip
import com.cinevagroup.musicplay.ui.navigation.containerTransformSource
import com.cinevagroup.musicplay.ui.navigation.rememberContainerSourceScopedKey
import com.cinevagroup.musicplay.ui.screens.settings.account.header.ActiveBackOrbitRing
import com.cinevagroup.musicplay.ui.screens.settings.account.header.ActiveFrontOrbitRing
import com.cinevagroup.musicplay.ui.screens.settings.account.header.AvatarBackdropConfig
import com.cinevagroup.musicplay.ui.screens.settings.account.header.AvatarBackdropGlow
import com.cinevagroup.musicplay.ui.screens.settings.account.header.ProfileHeroAvatar
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalAccentFontFamily
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.utils.LocalAppContentObscured

private val SettingsCardBackdropConfig =
    AvatarBackdropConfig.Default.copy(
        height = 148.dp,
        glowCenterX = 0.22f,
        glowCenterY = 0.45f,
    )

@Composable
fun SettingsProfileCard(
    accountName: String,
    accountHandle: String,
    accountEmail: String,
    avatarUrl: String?,
    @Suppress("UNUSED_PARAMETER") bannerUrl: String?,
    isLoggedIn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val musicPlayColors = LocalMusicPlayColors.current
    val disableAnimations = LocalAnimationsDisabled.current
    val isAppObscured by LocalAppContentObscured.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isLifecycleResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isLifecycleResumed = event.targetState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    val shouldPauseAnimation = disableAnimations || !isLifecycleResumed || isAppObscured

    var blurredAvatar by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(isLoggedIn, avatarUrl) {
        if (!isLoggedIn || avatarUrl.isNullOrBlank()) {
            blurredAvatar = null
        }
    }
    val tokens = LocalMusicPlayDesignTokens.current
    val cardShape = rememberMusicPlayCardShape(
        tokens = tokens,
        radiusOverrideDp = (tokens.cornerRadiusDp * (SettingsDimensions.SegmentedCornerLarge.value / 16f)).coerceAtMost(32f),
    )
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val navAnimatedContentScope = LocalNavAnimatedContentScope.current
    val avatarKey = rememberContainerSourceScopedKey("account-avatar")
    val nameKey = rememberContainerSourceScopedKey("account-name")
    val handleKey = rememberContainerSourceScopedKey("account-handle")
    val avatarSharedModifier =
        if (sharedTransitionScope != null && navAnimatedContentScope != null) {
            with(sharedTransitionScope) {
                Modifier.sharedElement(
                    sharedContentState = rememberSharedContentState(key = avatarKey),
                    animatedVisibilityScope = navAnimatedContentScope,
                    boundsTransform = ContainerBoundsTransform,
                    zIndexInOverlay = 2f,
                    clipInOverlayDuringTransition = UnclippedOverlayClip,
                )
            }
        } else {
            Modifier
        }
    val nameSharedModifier =
        if (sharedTransitionScope != null && navAnimatedContentScope != null) {
            with(sharedTransitionScope) {
                Modifier.sharedBounds(
                    sharedContentState = rememberSharedContentState(key = nameKey),
                    animatedVisibilityScope = navAnimatedContentScope,
                    boundsTransform = ContainerBoundsTransform,
                    zIndexInOverlay = 2f,
                )
            }
        } else {
            Modifier
        }
    val handleSharedModifier =
        if (sharedTransitionScope != null && navAnimatedContentScope != null) {
            with(sharedTransitionScope) {
                Modifier.sharedBounds(
                    sharedContentState = rememberSharedContentState(key = handleKey),
                    animatedVisibilityScope = navAnimatedContentScope,
                    boundsTransform = ContainerBoundsTransform,
                    zIndexInOverlay = 2f,
                )
            }
        } else {
            Modifier
        }

    val titleText =
        if (isLoggedIn) {
            accountName.ifBlank { stringResource(R.string.account) }
        } else {
            stringResource(R.string.account)
        }

    val secondaryText =
        if (isLoggedIn) {
            when {
                accountHandle.isNotBlank() ->
                    if (accountHandle.startsWith("@")) accountHandle else "@$accountHandle"
                accountEmail.isNotBlank() -> accountEmail
                else -> stringResource(R.string.settings_account_subtitle)
            }
        } else {
            stringResource(R.string.settings_sign_in_sync_library)
        }

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .containerTransformSource(
                    key = "settings-account",
                    cornerRadius = SettingsDimensions.SegmentedCornerLarge,
                )
                .musicPlayClickable(pressedScale = 0.98f, onClick = onClick)
                .musicPlayHardShadow(shape = cardShape, enabled = tokens.hardShadowEnabled)
                .musicPlayGlassCard(
                    shape = cardShape,
                    backgroundColor = musicPlayColors.glassBackground,
                    borderColor = musicPlayColors.glassBorder,
                    drawBorderOnTop = tokens.pixelCornersEnabled,
                )
                .then(if (tokens.pixelCornersEnabled) Modifier else Modifier.clip(cardShape)),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(148.dp),
            ) {
                AvatarBackdropGlow(
                    accentColor = MaterialTheme.colorScheme.primary,
                    avatarBitmap = blurredAvatar,
                    isPaused = shouldPauseAnimation,
                    config = SettingsCardBackdropConfig,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 2.dp, top = 2.dp)
                        .size(140.dp)
                        .then(avatarSharedModifier),
                contentAlignment = Alignment.Center,
            ) {
                ActiveBackOrbitRing(
                    isPaused = shouldPauseAnimation,
                )

                ProfileHeroAvatar(
                    avatarUrl = if (isLoggedIn) avatarUrl else null,
                    onAvatarBlurred = { blurredAvatar = it },
                )

                ActiveFrontOrbitRing(
                    isPaused = shouldPauseAnimation,
                )
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 128.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = LocalAccentFontFamily.current,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.then(nameSharedModifier),
                    )
                    Text(
                        text = secondaryText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.then(handleSharedModifier),
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
