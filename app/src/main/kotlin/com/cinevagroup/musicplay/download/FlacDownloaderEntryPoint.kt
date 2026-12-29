/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.download

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import com.cinevagroup.musicplay.db.MusicDatabase
import com.cinevagroup.musicplay.playback.resolvers.LosslessStreamResolver

@EntryPoint
@InstallIn(SingletonComponent::class)
interface FlacDownloaderEntryPoint {
    fun losslessStreamResolver(): LosslessStreamResolver

    fun database(): MusicDatabase

    fun okHttpClient(): OkHttpClient
}
