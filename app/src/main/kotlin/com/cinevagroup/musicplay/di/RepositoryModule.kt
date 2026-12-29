/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.di

import com.cinevagroup.musicplay.data.repository.AccountRepository
import com.cinevagroup.musicplay.data.repository.AccountRepositoryImpl
import com.cinevagroup.musicplay.data.repository.SettingsRepository
import com.cinevagroup.musicplay.data.repository.SettingsRepositoryImpl
import com.cinevagroup.musicplay.downloads.DownloadRepository
import com.cinevagroup.musicplay.downloads.Media3DownloadRepository
import com.cinevagroup.musicplay.lyrics.language.LyricsTranslationUseCase
import com.cinevagroup.musicplay.lyrics.language.LyricsTranslationUseCaseImpl
import com.cinevagroup.musicplay.repository.LyricsRepository
import com.cinevagroup.musicplay.repository.LyricsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        impl: SettingsRepositoryImpl
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindAccountRepository(
        impl: AccountRepositoryImpl
    ): AccountRepository

    @Binds
    @Singleton
    abstract fun bindLyricsRepository(
        impl: LyricsRepositoryImpl
    ): LyricsRepository

    @Binds
    @Singleton
    abstract fun bindLyricsTranslationUseCase(
        impl: LyricsTranslationUseCaseImpl
    ): LyricsTranslationUseCase

    @Binds
    @Singleton
    abstract fun bindDownloadRepository(
        impl: Media3DownloadRepository
    ): DownloadRepository
}