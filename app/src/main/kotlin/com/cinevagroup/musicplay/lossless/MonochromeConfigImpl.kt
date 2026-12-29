/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * Mochy-Music (2026) | Original work by © Mochy
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.lossless

import android.content.Context
import com.cinevagroup.musicplay.constants.EnableMonochromeKey
import com.cinevagroup.musicplay.constants.LosslessProviderOrderKey
import com.cinevagroup.musicplay.constants.MonochromeServersKey
import com.cinevagroup.musicplay.flaccore.monochrome.MonochromeConfig
import com.cinevagroup.musicplay.utils.dataStore
import com.cinevagroup.musicplay.utils.getAsync

class MonochromeConfigImpl(private val context: Context) : MonochromeConfig {
    override suspend fun monochromeEnabled(): Boolean {
        return context.dataStore.getAsync(EnableMonochromeKey, true)
    }

    override suspend fun customServers(): List<String> {
        val raw = context.dataStore.getAsync(MonochromeServersKey, "")
        if (raw.isBlank()) return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    override suspend fun providerOrder(): List<String> {
        val raw = context.dataStore.getAsync(LosslessProviderOrderKey, "monochrome,qbdlx")
        if (raw.isBlank()) return listOf("monochrome", "qbdlx")
        return raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }
}
