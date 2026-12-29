/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.cinevagroup.musicplay.constants.AccountChannelHandleKey
import com.cinevagroup.musicplay.constants.AccountEmailKey
import com.cinevagroup.musicplay.constants.AccountNameKey
import com.cinevagroup.musicplay.constants.DataSyncIdKey
import com.cinevagroup.musicplay.constants.InnerTubeCookieKey
import com.cinevagroup.musicplay.constants.SavedAccountsKey
import com.cinevagroup.musicplay.innertube.utils.hasYouTubeLoginCookie
import com.cinevagroup.musicplay.utils.PreferenceStore
import com.cinevagroup.musicplay.utils.SavedAccountCollection
import com.cinevagroup.musicplay.utils.clearPlaybackAuthSession
import com.cinevagroup.musicplay.utils.dataStore
import com.cinevagroup.musicplay.utils.decodeSavedAccounts
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : AccountRepository {
    private val dataStore: DataStore<Preferences> = context.dataStore

    override fun getAccountInfo(): Flow<UserAccountInfo> {
        return dataStore.data.map { preferences ->
            val cookie = preferences[InnerTubeCookieKey].orEmpty()
            val isLoggedIn = hasYouTubeLoginCookie(cookie)
            val savedJson = preferences[SavedAccountsKey].orEmpty()
            val savedAccounts = SavedAccountCollection(decodeSavedAccounts(savedJson))

            UserAccountInfo(
                name = preferences[AccountNameKey].orEmpty(),
                email = preferences[AccountEmailKey].orEmpty(),
                handle = preferences[AccountChannelHandleKey].orEmpty(),
                avatarUrl = null,
                savedAccounts = savedAccounts,
                activeInnerTubeCookie = cookie,
                activeDataSyncId = preferences[DataSyncIdKey].orEmpty(),
                isLoggedIn = isLoggedIn
            )
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            PreferenceStore.launchEdit(context.dataStore) {
                clearPlaybackAuthSession(clearAccountIdentity = true)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
