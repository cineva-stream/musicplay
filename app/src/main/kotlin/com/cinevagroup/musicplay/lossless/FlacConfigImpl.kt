/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.lossless

import android.content.Context
import com.cinevagroup.musicplay.constants.EnableLosslessKey
import com.cinevagroup.musicplay.constants.EnableQobuzKey
import com.cinevagroup.musicplay.constants.QobuzAppIdKey
import com.cinevagroup.musicplay.constants.QobuzAppSecretKey
import com.cinevagroup.musicplay.constants.QobuzUserAuthTokenKey
import com.cinevagroup.musicplay.flaccore.FlacConfig
import com.cinevagroup.musicplay.utils.dataStore
import com.cinevagroup.musicplay.utils.getAsync

class FlacConfigImpl(private val context: Context) : FlacConfig {
    override suspend fun qbdlxEnabled(): Boolean {
        return context.dataStore.getAsync(EnableLosslessKey, true)
    }

    override suspend fun qobuzEnabled(): Boolean {
        return context.dataStore.getAsync(EnableQobuzKey, true)
    }

    override suspend fun qbdlxAppId(): String {
        return context.dataStore.getAsync(QobuzAppIdKey, "")
    }

    override suspend fun qbdlxAppSecret(): String {
        return context.dataStore.getAsync(QobuzAppSecretKey, "")
    }

    override suspend fun qbdlxTokenPool(): String {
        return context.dataStore.getAsync(QobuzUserAuthTokenKey, "")
    }
}
