/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.utils

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import java.util.Locale

fun Context.isLowRamDevice(): Boolean {
    val activityManager = applicationContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    return activityManager?.isLowRamDevice == true
}

fun Context.isLowEndHardware(): Boolean {
    if (isLowRamDevice()) return true
    val soc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Build.SOC_MODEL.lowercase(Locale.ROOT) else ""
    if (soc.contains("mt6789") || soc.contains("helio") || soc.contains("g99")) return true

    val activityManager = applicationContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val memoryInfo = ActivityManager.MemoryInfo()
    activityManager?.getMemoryInfo(memoryInfo)
    val totalMemInGb = (memoryInfo?.totalMem ?: 0L).toDouble() / (1024.0 * 1024.0 * 1024.0)

    return totalMemInGb < 4.5
}
