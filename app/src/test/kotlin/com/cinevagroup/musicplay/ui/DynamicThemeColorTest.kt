/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui

import androidx.compose.ui.graphics.Color
import com.cinevagroup.musicplay.ui.theme.DefaultThemeColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DynamicThemeColorTest {
    @Test
    fun resolveStaticThemeColorState_explicitHex_disablesSystemDynamicColor() {
        val explicitColor = Color(0xFFED5564)
        val result =
            resolveStaticThemeColorState(
                enableDynamicTheme = false,
                customThemeColorValue = "#ED5564",
                customThemeColor = explicitColor,
            )

        assertFalse(result.useSystemDynamicColor)
        assertEquals(explicitColor, result.themeColor)
    }

    @Test
    fun resolveStaticThemeColorState_default_enablesSystemDynamicColor() {
        val result =
            resolveStaticThemeColorState(
                enableDynamicTheme = false,
                customThemeColorValue = "default",
                customThemeColor = DefaultThemeColor,
            )

        assertTrue(result.useSystemDynamicColor)
        assertEquals(DefaultThemeColor, result.themeColor)
    }
}
