/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.ui.main

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import com.cinevagroup.musicplay.db.MusicDatabase
import com.cinevagroup.musicplay.download.DownloadUtil
import com.cinevagroup.musicplay.playback.PlayerConnection
import com.cinevagroup.musicplay.utils.SyncUtils

const val ACTION_SEARCH = "com.cinevagroup.musicplay.action.SEARCH"
const val ACTION_LIBRARY = "com.cinevagroup.musicplay.action.LIBRARY"

val LocalDatabase = staticCompositionLocalOf<MusicDatabase> { error("No database provided") }
val LocalPlayerConnection =
    staticCompositionLocalOf<PlayerConnection?> { error("No PlayerConnection provided") }
val LocalDownloadUtil = staticCompositionLocalOf<DownloadUtil> { error("No DownloadUtil provided") }
val LocalSyncUtils = staticCompositionLocalOf<SyncUtils> { error("No SyncUtils provided") }
val LocalSnackbarHostState = staticCompositionLocalOf<SnackbarHostState?> { null }
val LocalPureBlack = compositionLocalOf { false }
val LocalSwipeToSong = compositionLocalOf { false }
val LocalCropThumbnailToSquare = compositionLocalOf { false }
