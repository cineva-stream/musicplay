/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.os.Build
import androidx.datastore.preferences.core.edit
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import dagger.hilt.android.HiltAndroidApp
import com.cinevagroup.musicplay.app.init.createAppImageLoader
import com.cinevagroup.musicplay.app.init.initializeDeferredAsync
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.cinevagroup.musicplay.canvas.ArchiveTuneCanvas
import com.cinevagroup.musicplay.canvas.SpotifyCanvasProvider
import com.cinevagroup.musicplay.cipher.CipherBootstrap
import com.cinevagroup.musicplay.cipher.CipherEngineType
import com.cinevagroup.musicplay.constants.*
import com.cinevagroup.musicplay.innertube.YouTube
import com.cinevagroup.musicplay.innertube.models.YouTubeLocale
import com.cinevagroup.musicplay.kugou.KuGou
import com.cinevagroup.musicplay.lastfm.LastFM
import com.cinevagroup.musicplay.lyrics.language.Romanizer
import com.cinevagroup.musicplay.spotify.Spotify
import com.cinevagroup.musicplay.spotify.SpotifyGraphqlClient
import com.cinevagroup.musicplay.spotify.SpotifyHashDiscovery
import com.cinevagroup.musicplay.spotify.SpotifyHashRefresher
import com.cinevagroup.musicplay.spotify.sync.SpotifyTokenManager
import com.cinevagroup.musicplay.ui.player.CanvasArtworkPlaybackCache
import com.cinevagroup.musicplay.ui.screens.settings.graphics.DeviceGraphicsClassifier
import com.cinevagroup.musicplay.ui.theme.ArtworkPaletteRepository
import com.cinevagroup.musicplay.utils.PreferenceStore
import com.cinevagroup.musicplay.utils.ProxyAuth
import com.cinevagroup.musicplay.utils.SyncUtils
import com.cinevagroup.musicplay.utils.clearPlaybackAuthSession
import com.cinevagroup.musicplay.utils.clearPlaybackWebAuthSession
import com.cinevagroup.musicplay.utils.dataStore
import com.cinevagroup.musicplay.utils.potoken.BotGuardTokenGenerator
import timber.log.Timber
import java.io.File
import java.util.*
import java.util.concurrent.atomic.AtomicBoolean

@HiltAndroidApp
class App :
    Application(),
    SingletonImageLoader.Factory {
    @Inject internal lateinit var syncUtils: dagger.Lazy<SyncUtils>
    @Inject lateinit var deviceGraphicsClassifier: DeviceGraphicsClassifier

    internal val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    @Volatile internal var isInitialized = false
    internal val didRunImageCacheTrim = AtomicBoolean(false)

    private fun currentProcessName(): String? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            getProcessName()
        } else {
            val pid = android.os.Process.myPid()
            val activityManager = getSystemService(ACTIVITY_SERVICE) as? ActivityManager
            activityManager?.runningAppProcesses?.firstOrNull { it.pid == pid }?.processName
        }

    @OptIn(DelicateCoroutinesApi::class)
    override fun onCreate() {
        super.onCreate()
        val t0 = if (BuildConfig.DEBUG) com.cinevagroup.musicplay.playback.PlaybackTiming.markProcessStart() else 0L
        if (BuildConfig.DEBUG) {
            com.cinevagroup.musicplay.innertube.InnerTube.TimingHook.onRetry = { attempt, delayMs ->
                Timber.tag(com.cinevagroup.musicplay.playback.PlaybackTiming.TAG).d(
                    "HTTP_RETRY attempt=$attempt delayMs=$delayMs tNs=${com.cinevagroup.musicplay.playback.PlaybackTiming.nowNanos()}"
                )
            }
        }
        instance = this
        if (currentProcessName()?.endsWith(":crash") == true) {
            if (BuildConfig.DEBUG) {
                Timber.plant(Timber.DebugTree())
            }
            return
        }
        BotGuardTokenGenerator.initialize(this)
        PreferenceStore.start(this)
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            Timber.tag(com.cinevagroup.musicplay.playback.PlaybackTiming.TAG).d("PROCESS_START tNs=$t0")
        }
        try {
            Timber.plant(com.cinevagroup.musicplay.utils.GlobalLogTree())
        } catch (_: Exception) {
        }
        com.cinevagroup.musicplay.flaccore.FlacLogger.sink = { priority, tag, message ->
            com.cinevagroup.musicplay.utils.GlobalLog.append(priority, tag, message)
        }
        com.cinevagroup.musicplay.innertube.InnerTube.DiagnosticHook.onLog = { tag, message, isError ->
            if (isError) Timber.tag(tag).w(message) else Timber.tag(tag).d(message)
        }

        initializeCriticalSync()
        initializeDeferredAsync()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (currentProcessName()?.endsWith(":crash") == true) return
        ArtworkPaletteRepository.onTrimMemory(level)
        when (level) {
            TRIM_MEMORY_BACKGROUND,
            TRIM_MEMORY_UI_HIDDEN,
            TRIM_MEMORY_RUNNING_LOW,
            -> Romanizer.releaseKuromoji()
        }
        val memoryCache = SingletonImageLoader.get(this).memoryCache ?: return
        when (level) {
            TRIM_MEMORY_BACKGROUND -> memoryCache.clear()
            TRIM_MEMORY_UI_HIDDEN -> memoryCache.trimToSize(memoryCache.maxSize / 4)
            TRIM_MEMORY_RUNNING_LOW -> memoryCache.trimToSize(memoryCache.maxSize / 2)
        }
    }

    private fun initializeCriticalSync() {
        ProxyAuth.init()
        CanvasArtworkPlaybackCache.init(this)
        CipherBootstrap.init(this, CipherEngineType.QUICKJS)
        ArchiveTuneCanvas.initialize(
            bearerToken = BuildConfig.CANVAS_BEARER_TOKEN,
            tidalToken = BuildConfig.CANVAS_TIDAL_TOKEN,
        )
        SpotifyCanvasProvider.initialize(
            provider = {
                SpotifyTokenManager.ensureToken(this)
                Spotify.accessToken
            },
            logger = { Timber.tag("SpotifyCanvas").d(it) },
        )

        val locale = Locale.getDefault()
        val languageTag = locale.toLanguageTag().replace("-Hant", "")
        YouTube.locale = YouTubeLocale(
            gl = locale.country.takeIf { it in CountryCodeToName } ?: "US",
            hl = locale.language.takeIf { it in LanguageCodeToName }
                ?: languageTag.takeIf { it in LanguageCodeToName }
                ?: "en",
        )
        if (languageTag == "zh-TW") KuGou.useTraditionalChinese = true
        LastFM.initialize(apiKey = BuildConfig.LASTFM_API_KEY, secret = BuildConfig.LASTFM_SECRET)
        Spotify.logger = { level, message ->
            val (tag, msg) =
                if (message.startsWith("[SpotifySync] ")) {
                    "SpotifySync" to message.removePrefix("[SpotifySync] ")
                } else {
                    "SpotifyPipeline" to message
                }
            when (level) {
                "D" -> Timber.tag(tag).d(msg)
                "W" -> Timber.tag(tag).w(msg)
                "E" -> Timber.tag(tag).e(msg)
                else -> Timber.tag(tag).i(msg)
            }
        }
        installSpotifyHashRefresher()
        YouTube.traceLogger = { message ->
            Timber.tag("ArtistItemsTrace").d(message)
        }
    }

    private fun installSpotifyHashRefresher() {
        val refresher =
            SpotifyHashRefresher(
                discovery =
                    SpotifyHashDiscovery(
                        fetch = { url -> SpotifyGraphqlClient.gqlClient.get(url) { header(HttpHeaders.Accept, "*/*") }.bodyAsText() },
                    ),
                store = File(filesDir, "spotify_gql_hashes.json"),
            )
        Spotify.hashRefresher = refresher
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader = createAppImageLoader(context)

    companion object {
        lateinit var instance: App
            private set

        fun forgetAccount(
            context: Context,
            clearWebAuthSession: Boolean = true,
        ) {
            if (clearWebAuthSession) clearPlaybackWebAuthSession(context)
            CoroutineScope(Dispatchers.IO).launch {
                context.dataStore.edit { settings -> settings.clearPlaybackAuthSession() }
            }
        }
    }
}
