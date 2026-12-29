/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.playback.service

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.cinevagroup.musicplay.MainActivity
import com.cinevagroup.musicplay.constants.StopMusicOnTaskClearKey
import com.cinevagroup.musicplay.playback.MusicService
import com.cinevagroup.musicplay.playback.MusicService.MusicBinder
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.ui.navigation.MainIntentRouter
import com.cinevagroup.musicplay.utils.dataStore
import com.cinevagroup.musicplay.utils.get
import com.cinevagroup.musicplay.utils.reportException

class MusicServiceBinding(
    private val activity: MainActivity,
) {
    var playerConnection by mutableStateOf<PlayerConnection?>(null)
        internal set

    var isMusicServiceBound: Boolean = false
        private set

    var intentRouter: MainIntentRouter? = null

    private val serviceConnection =
        object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                if (com.cinevagroup.musicplay.BuildConfig.DEBUG) {
                    com.cinevagroup.musicplay.playback.PlaybackTiming.log("BINDER_CONNECTED")
                }
                isMusicServiceBound = true
                if (service is MusicBinder) {
                    val conn = PlayerConnection(activity, service, activity.database, activity.lifecycleScope)
                    playerConnection = conn
                    activity.playerConnectionHolder.connection.value = conn

                    intentRouter?.onServiceConnected(conn)
                    conn.service.onAppForegrounded()
                }
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                isMusicServiceBound = false
                intentRouter?.onServiceDisconnected()
                playerConnection?.dispose()
                playerConnection = null
                activity.playerConnectionHolder.connection.value = null
            }
        }

    fun onStart() {
        isMusicServiceBound =
            activity.bindService(
                Intent(activity, MusicService::class.java),
                serviceConnection,
                Context.BIND_AUTO_CREATE,
            )
        intentRouter?.onStart()
        playerConnection?.service?.onAppForegrounded()
    }

    fun safeUnbindMusicService() {
        if (!isMusicServiceBound) return
        try {
            activity.unbindService(serviceConnection)
        } catch (e: IllegalArgumentException) {
        } catch (e: Exception) {
            reportException(e)
        } finally {
            isMusicServiceBound = false
        }
    }

    fun onStop() {
        safeUnbindMusicService()
    }

    fun onDestroy() {
        val conn = playerConnection
        conn?.dispose()
        playerConnection = null
        if (activity.playerConnectionHolder.connection.value === conn) {
            activity.playerConnectionHolder.connection.value = null
        }

        val shouldStopOnTaskClear =
            if (!activity.isFinishing) {
                false
            } else {
                activity.dataStore.get(StopMusicOnTaskClearKey, false)
            }

        if (shouldStopOnTaskClear) {
            val service = conn?.service
            service?.player?.pause()
            service?.player?.stop()
            safeUnbindMusicService()
            activity.stopService(Intent(activity, MusicService::class.java))
        }
    }
}
