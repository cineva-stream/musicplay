/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * Spotui / ArchiveTune (2026) | Original work by © Spotui & Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.spotify.sync

import android.content.Context
import com.cinevagroup.musicplay.spotify.auth.SpotifyAuthManager

object SpotifyTokenManager {
    suspend fun ensureToken(context: Context): Boolean =
        SpotifyAuthManager.get(context).ensureAuthenticated()

    suspend fun refreshToken(context: Context): Boolean =
        SpotifyAuthManager.get(context).refreshAccessToken().isSuccess
}
