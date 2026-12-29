/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.models

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val updateUrl: String,
    val isCritical: Boolean,
    val changelog: String = "",
    val imageUrl: String? = null
)