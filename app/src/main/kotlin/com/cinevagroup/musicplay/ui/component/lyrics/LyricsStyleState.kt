/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ui.component.lyrics

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.cinevagroup.musicplay.constants.LyricsClickKey
import com.cinevagroup.musicplay.constants.LyricsLineBlurKey
import com.cinevagroup.musicplay.constants.LyricsLineSpacingKey
import com.cinevagroup.musicplay.constants.LyricsRomanizeChineseKey
import com.cinevagroup.musicplay.constants.LyricsRomanizeHindiKey
import com.cinevagroup.musicplay.constants.LyricsRomanizeJapaneseKey
import com.cinevagroup.musicplay.constants.LyricsRomanizeKoreanKey
import com.cinevagroup.musicplay.constants.LyricsRomanizeOtherLanguagesKey
import com.cinevagroup.musicplay.constants.LyricsScrollKey
import com.cinevagroup.musicplay.constants.LyricsTextSizeKey
import com.cinevagroup.musicplay.constants.PlayerBackgroundStyle
import com.cinevagroup.musicplay.constants.PlayerBackgroundStyleKey
import com.cinevagroup.musicplay.constants.ShowLyricsRomanizationKey
import com.cinevagroup.musicplay.constants.ShowLyricsTranslationKey
import com.cinevagroup.musicplay.lyrics.language.LyricsRomanizationPreferences
import com.cinevagroup.musicplay.ui.theme.rememberArchiveTuneLyricsFontFamily
import com.cinevagroup.musicplay.utils.rememberEnumPreference
import com.cinevagroup.musicplay.utils.rememberPreference

@Stable
internal class LyricsStyleState(
    val lyricsClick: Boolean,
    val lyricsScroll: Boolean,
    val lyricsTextSize: Float,
    val lyricsLineSpacing: Float,
    val lyricsLineBlur: Boolean,
    val showLyricsRomanization: Boolean,
    val showLyricsTranslation: Boolean,
    val lyricsFontFamily: FontFamily?,
    val romanizationPreferences: LyricsRomanizationPreferences,
    val textColor: Color,
    val normalTextStyle: TextStyle,
)

@Composable
internal fun rememberLyricsStyleState(
    textColorOverride: Color?,
    lyricsLineBlurOverride: Boolean?,
): LyricsStyleState {
    val (lyricsClick) = rememberPreference(LyricsClickKey, defaultValue = true)
    val (lyricsScroll) = rememberPreference(LyricsScrollKey, defaultValue = true)
    val (lyricsTextSize) = rememberPreference(LyricsTextSizeKey, defaultValue = 26f)
    val (lyricsLineSpacing) = rememberPreference(LyricsLineSpacingKey, defaultValue = 1.3f)
    val (lyricsLineBlurPreference) = rememberPreference(LyricsLineBlurKey, defaultValue = true)
    val (showLyricsRomanization) = rememberPreference(ShowLyricsRomanizationKey, defaultValue = true)
    val (showLyricsTranslation) = rememberPreference(ShowLyricsTranslationKey, defaultValue = true)
    val (romanizeChinese) = rememberPreference(LyricsRomanizeChineseKey, defaultValue = true)
    val (romanizeHindi) = rememberPreference(LyricsRomanizeHindiKey, defaultValue = true)
    val (romanizeJapanese) = rememberPreference(LyricsRomanizeJapaneseKey, defaultValue = true)
    val (romanizeKorean) = rememberPreference(LyricsRomanizeKoreanKey, defaultValue = true)
    val (romanizeOtherLanguages) = rememberPreference(LyricsRomanizeOtherLanguagesKey, defaultValue = true)

    val romanizationPreferences =
        remember(
            romanizeJapanese,
            romanizeKorean,
            romanizeChinese,
            romanizeHindi,
            romanizeOtherLanguages,
        ) {
            LyricsRomanizationPreferences(
                romanizeJapanese = romanizeJapanese,
                romanizeKorean = romanizeKorean,
                romanizeChinese = romanizeChinese,
                romanizeHindi = romanizeHindi,
                romanizeOther = romanizeOtherLanguages,
            )
        }

    val lyricsFontFamily = rememberArchiveTuneLyricsFontFamily()
    val playerBackground by rememberEnumPreference(PlayerBackgroundStyleKey, PlayerBackgroundStyle.DEFAULT)
    val textColor =
        textColorOverride ?: if (playerBackground == PlayerBackgroundStyle.DEFAULT) {
            MaterialTheme.colorScheme.onBackground
        } else {
            Color.White
        }
    val lyricsLineBlur = lyricsLineBlurOverride ?: lyricsLineBlurPreference

    val typography = MaterialTheme.typography
    val normalTextStyle =
        remember(lyricsTextSize, lyricsLineSpacing, lyricsFontFamily, typography) {
            typography.headlineMedium.copy(
                fontSize = lyricsTextSize.sp,
                lineHeight = (lyricsTextSize * lyricsLineSpacing).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = lyricsFontFamily,
            )
        }
    return remember(
        lyricsClick,
        lyricsScroll,
        lyricsTextSize,
        lyricsLineSpacing,
        lyricsLineBlur,
        showLyricsRomanization,
        showLyricsTranslation,
        lyricsFontFamily,
        romanizationPreferences,
        textColor,
        normalTextStyle,
    ) {
        LyricsStyleState(
            lyricsClick = lyricsClick,
            lyricsScroll = lyricsScroll,
            lyricsTextSize = lyricsTextSize,
            lyricsLineSpacing = lyricsLineSpacing,
            lyricsLineBlur = lyricsLineBlur,
            showLyricsRomanization = showLyricsRomanization,
            showLyricsTranslation = showLyricsTranslation,
            lyricsFontFamily = lyricsFontFamily,
            romanizationPreferences = romanizationPreferences,
            textColor = textColor,
            normalTextStyle = normalTextStyle,
        )
    }
}
