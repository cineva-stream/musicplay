/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.ai

import androidx.compose.runtime.Immutable
import com.cinevagroup.musicplay.constants.AiProvider

@Immutable
data class AiModelOption(
    val id: String,
    val displayName: String,
)

@Immutable
data class AiServiceConfig(
    val provider: AiProvider,
    val apiKey: String,
    val customEndpoint: String,
    val model: String,
) {
    val canCallApi: Boolean
        get() =
            provider != AiProvider.NONE &&
                when (provider) {
                    AiProvider.CUSTOM -> customEndpoint.isNotBlank()
                    else -> apiKey.isNotBlank()
                }
}
