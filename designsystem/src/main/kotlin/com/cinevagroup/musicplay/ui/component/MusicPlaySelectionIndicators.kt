/* MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License */

package com.cinevagroup.musicplay.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.designsystem.R
import com.cinevagroup.musicplay.ui.settings.SettingsDimensions
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayColors
import com.cinevagroup.musicplay.ui.theme.MusicPlayMotion
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.yumaToggleable

private val IndicatorSize = 22.dp
private val CheckboxCornerRadius = 7.dp
private val IndicatorBorderWidth = 1.5.dp
private val CheckIconSize = 14.dp
private val RadioInnerDotSize = 10.dp

@Composable
fun MusicPlayCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val musicPlayColors = LocalMusicPlayColors.current
    val shape = RoundedCornerShape(CheckboxCornerRadius)
    val targetContainer = if (checked) MaterialTheme.colorScheme.primary else Color.Transparent
    val targetBorder = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val containerColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = MusicPlayMotion.snappySpec(),
        label = "MusicPlayCheckboxContainer",
    )
    val borderColor by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = MusicPlayMotion.snappySpec(),
        label = "MusicPlayCheckboxBorder",
    )

    val interactiveModifier = if (onCheckedChange != null) {
        Modifier.yumaToggleable(
            value = checked,
            enabled = enabled,
            role = Role.Checkbox,
            onValueChange = onCheckedChange,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(interactiveModifier)
            .alpha(if (enabled) 1f else SettingsDimensions.AlphaDisabled)
            .size(IndicatorSize)
            .clip(shape)
            .background(containerColor, shape)
            .border(IndicatorBorderWidth, borderColor, shape),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = checked,
            enter = fadeIn(MusicPlayMotion.snappySpec()) + scaleIn(MusicPlayMotion.snappySpec(), initialScale = 0.6f),
            exit = fadeOut(MusicPlayMotion.snappySpec()) + scaleOut(MusicPlayMotion.snappySpec(), targetScale = 0.6f),
        ) {
            Icon(
                painter = painterResource(R.drawable.check),
                contentDescription = null,
                tint = musicPlayColors.chipSelectedContent,
                modifier = Modifier.size(CheckIconSize),
            )
        }
    }
}

@Composable
fun MusicPlayRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val targetBorder = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val borderColor by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = MusicPlayMotion.snappySpec(),
        label = "MusicPlayRadioBorder",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = MusicPlayMotion.snappySpec(),
        label = "MusicPlayRadioDotScale",
    )

    val interactiveModifier = if (onClick != null) {
        Modifier
            .semantics {
                this.role = Role.RadioButton
                this.selected = selected
            }
            .musicPlayClickable(
                enabled = enabled,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(interactiveModifier)
            .alpha(if (enabled) 1f else SettingsDimensions.AlphaDisabled)
            .size(IndicatorSize)
            .clip(CircleShape)
            .border(IndicatorBorderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (dotScale > 0.01f) {
            Box(
                modifier = Modifier
                    .size(RadioInnerDotSize * dotScale)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
            )
        }
    }
}
