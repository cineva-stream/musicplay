// MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License

package com.cinevagroup.musicplay.ui.screens.settings

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cinevagroup.musicplay.R
import com.cinevagroup.musicplay.constants.AppFontPreference
import com.cinevagroup.musicplay.constants.CustomFontNameKey
import com.cinevagroup.musicplay.constants.CustomFontUriKey
import com.cinevagroup.musicplay.constants.CustomThemeColorKey
import com.cinevagroup.musicplay.constants.DotMatrixAccentsKey
import com.cinevagroup.musicplay.constants.DynamicThemeKey
import com.cinevagroup.musicplay.constants.FontPreferenceKey
import com.cinevagroup.musicplay.constants.SliderStyle
import com.cinevagroup.musicplay.constants.SliderStyleKey
import com.cinevagroup.musicplay.constants.UiDesignTokensKey
import com.cinevagroup.musicplay.ui.component.PreferenceGroup
import com.cinevagroup.musicplay.ui.component.SwitchPreference
import com.cinevagroup.musicplay.ui.component.MusicPlayButton
import com.cinevagroup.musicplay.ui.component.MusicPlayButtonVariant
import com.cinevagroup.musicplay.ui.component.MusicPlayChip
import com.cinevagroup.musicplay.ui.component.MusicPlayElasticSlider
import com.cinevagroup.musicplay.ui.component.MusicPlayGooSwitch
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.LocalMusicPlaySurfaceColor
import com.cinevagroup.musicplay.ui.theme.MusicPlayDesignPreset
import com.cinevagroup.musicplay.ui.theme.MusicPlayDesignTokens
import com.cinevagroup.musicplay.ui.theme.MusicPlayDesignTokensCodec
import com.cinevagroup.musicplay.ui.theme.rememberMusicPlayCardShape
import com.cinevagroup.musicplay.ui.theme.musicPlayClickable
import com.cinevagroup.musicplay.ui.theme.musicPlayGlassCard
import com.cinevagroup.musicplay.ui.theme.musicPlayHardShadow
import com.cinevagroup.musicplay.ui.theme.musicPlayPixelSurface
import com.cinevagroup.musicplay.utils.PreferenceStore
import com.cinevagroup.musicplay.utils.dataStore

internal fun applyMusicPlayDesignPreset(
    context: Context,
    preset: MusicPlayDesignPreset,
): MusicPlayDesignTokens {
    val updated = preset.tokens.sanitized()
    PreferenceStore.launchEdit(context.dataStore) {
        this[UiDesignTokensKey] = MusicPlayDesignTokensCodec.encode(updated)
        this[DotMatrixAccentsKey] = updated.dotMatrixAccentsEnabled
        if (updated.customAccentHex != null) {
            this[DynamicThemeKey] = false
            this[CustomThemeColorKey] = "#${updated.customAccentHex}"
        } else {
            this[DynamicThemeKey] = true
            this.remove(CustomThemeColorKey)
        }
        when (updated.fontId) {
            "default", null -> {
                this[FontPreferenceKey] = AppFontPreference.DEFAULT.name
                this[CustomFontUriKey] = ""
                this[CustomFontNameKey] = ""
            }
            "system" -> this[FontPreferenceKey] = AppFontPreference.SYSTEM.name
        }
        this[SliderStyleKey] =
            when (preset) {
                MusicPlayDesignPreset.DEFAULT -> SliderStyle.Stardust.name
                MusicPlayDesignPreset.STRICT_MONOCHROME -> SliderStyle.Standard.name
                MusicPlayDesignPreset.PASTEL_PIXEL -> SliderStyle.Pixel.name
            }
    }
    return updated
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PresetChipRow(
    selectedTokens: MusicPlayDesignTokens,
    onApplyPreset: (MusicPlayDesignPreset) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PresetChip(
            label = stringResource(R.string.ui_customizer_preset_default),
            selected = selectedTokens == MusicPlayDesignPreset.DEFAULT.tokens,
            onClick = { onApplyPreset(MusicPlayDesignPreset.DEFAULT) },
        )
        PresetChip(
            label = stringResource(R.string.ui_customizer_preset_monochrome),
            selected = selectedTokens == MusicPlayDesignPreset.STRICT_MONOCHROME.tokens,
            onClick = { onApplyPreset(MusicPlayDesignPreset.STRICT_MONOCHROME) },
        )
        PresetChip(
            label = stringResource(R.string.ui_customizer_preset_pastel_pixel),
            selected = selectedTokens == MusicPlayDesignPreset.PASTEL_PIXEL.tokens,
            onClick = { onApplyPreset(MusicPlayDesignPreset.PASTEL_PIXEL) },
        )
    }
}

@Composable
internal fun CustomizerPresetsSection(
    draftTokens: MusicPlayDesignTokens,
    onApplyPreset: (MusicPlayDesignPreset) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.ui_customizer_section_presets),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            MusicPlayButton(
                onClick = { onApplyPreset(MusicPlayDesignPreset.DEFAULT) },
                variant = MusicPlayButtonVariant.Ghost,
            ) {
                Icon(
                    painter = painterResource(R.drawable.restore),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Text(stringResource(R.string.ui_customizer_reset))
            }
        }
        PresetChipRow(
            selectedTokens = draftTokens,
            onApplyPreset = onApplyPreset,
        )
    }
}

@Composable
internal fun CustomizerStyleSection(
    draftTokens: MusicPlayDesignTokens,
    onDraftChange: (MusicPlayDesignTokens) -> Unit,
    onPersistTokens: (MusicPlayDesignTokens) -> Unit,
    onDotMatrixAccentsChange: (Boolean) -> Unit,
    pixelMascotOverlayEnabled: Boolean,
    onPixelMascotOverlayEnabledChange: (Boolean) -> Unit,
    isMascotDismissed: Boolean,
    onRestoreMascotNow: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.ui_customizer_section_style),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        PreferenceGroup(horizontalPadding = 0.dp) {
            item {
                SwitchPreference(
                    title = { Text(stringResource(R.string.ui_customizer_hard_shadow)) },
                    checked = draftTokens.hardShadowEnabled,
                    onCheckedChange = { enabled ->
                        val updated = draftTokens.copy(hardShadowEnabled = enabled).sanitized()
                        onDraftChange(updated)
                        onPersistTokens(updated)
                    },
                )
            }
            item {
                SwitchPreference(
                    title = { Text(stringResource(R.string.dot_matrix_accents)) },
                    description = stringResource(R.string.dot_matrix_accents_desc),
                    checked = draftTokens.dotMatrixAccentsEnabled,
                    onCheckedChange = { enabled ->
                        val updated = draftTokens.copy(dotMatrixAccentsEnabled = enabled).sanitized()
                        onDraftChange(updated)
                        onDotMatrixAccentsChange(enabled)
                    },
                )
            }
            item {
                SwitchPreference(
                    title = { Text(stringResource(R.string.pixel_mascot_overlay_title)) },
                    description = stringResource(R.string.pixel_mascot_overlay_subtitle),
                    checked = pixelMascotOverlayEnabled,
                    onCheckedChange = onPixelMascotOverlayEnabledChange,
                )
            }
        }
        if (isMascotDismissed) {
            MusicPlayButton(
                onClick = onRestoreMascotNow,
                variant = MusicPlayButtonVariant.Secondary,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    painter = painterResource(R.drawable.auto_awesome),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(stringResource(R.string.pixel_mascot_restore_now))
            }
        }
    }
}

@Composable
internal fun CustomizerSection(
    title: String,
    tokens: MusicPlayDesignTokens = LocalMusicPlayDesignTokens.current,
    content: @Composable () -> Unit,
) {
    val cardShape = rememberMusicPlayCardShape(tokens = tokens)
    val isPixel = tokens.pixelCornersEnabled
    val hasBorder = tokens.borderWidthDp > 0.01f && tokens.surfaceBorderAlpha > 0.01f
    val borderColor = MaterialTheme.colorScheme.outline.copy(alpha = tokens.surfaceBorderAlpha)
    val surfaceBg = LocalMusicPlaySurfaceColor.current
        .takeOrElse { MaterialTheme.colorScheme.surfaceContainer }
        .copy(alpha = 1f)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 2.dp, bottom = 2.dp)
                .musicPlayHardShadow(shape = cardShape, enabled = tokens.hardShadowEnabled)
                .then(
                    if (isPixel) {
                        Modifier.musicPlayPixelSurface(
                            backgroundColor = surfaceBg,
                            borderColor = if (hasBorder) borderColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0f),
                            borderWidth = tokens.borderWidthDp.dp,
                            cornerRadiusDp = tokens.cornerRadiusDp,
                            tokens = tokens,
                        )
                    } else {
                        Modifier.musicPlayGlassCard(shape = cardShape)
                    },
                )
                .padding(tokens.cardPaddingDp.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            content()
        }
    }
}

@Composable
internal fun PresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    MusicPlayChip(
        label = label,
        selected = selected,
        onClick = onClick,
    )
}

@Composable
internal fun CustomizerSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    valueText: String,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        MusicPlayElasticSlider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            onValueChangeFinished = onValueChangeFinished,
        )
    }
}

@Composable
internal fun CustomizerToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .musicPlayClickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        MusicPlayGooSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
