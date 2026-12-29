/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * Mochy-Music (2026) | Original work by © Mochy
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.flaccore.monochrome

interface MonochromeConfig {
    suspend fun monochromeEnabled(): Boolean
    suspend fun customServers(): List<String>
    suspend fun providerOrder(): List<String>
}
