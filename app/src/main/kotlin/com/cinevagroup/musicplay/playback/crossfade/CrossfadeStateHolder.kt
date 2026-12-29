// MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License

package com.cinevagroup.musicplay.playback.crossfade

import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import com.cinevagroup.musicplay.audiodsp.AutomixPlan
import com.cinevagroup.musicplay.audiodsp.CrossfadeConfig
import com.cinevagroup.musicplay.audiodsp.CrossfadeTarget

internal class CrossfadeStateHolder {
    var crossfadeEnabled = false
    var automixEnabled = false
    var automixTransitionPreset = "auto"
    var activeAutomixPlan: AutomixPlan? = null
    var crossfadeDurationMs = 0L
    var crossfadeGapless = false
    var crossfadeTriggerJob: Job? = null
    var upcomingAnalysisDebounceJob: Job? = null
    var currentTrackAnalysisJob: Job? = null
    var activeCrossfadeScheduledKey: Pair<String, CrossfadeTarget>? = null
    var crossfadeJob: Job? = null
    var crossfadeConfig: CrossfadeConfig = CrossfadeConfig()
    var secondaryPreparationFailedMediaId: String? = null
    var hasPreparedSecondaryPlayer: Boolean = false
    private val isCrossfadingFlow = MutableStateFlow(false)
    var isCrossfading = false
        set(value) {
            field = value
            isCrossfadingFlow.value = value
        }
    var crossfadeHandoffInProgress = false
    var crossfadeBaseVolume = 1f
    var crossfadeIncomingBaseVolume = 1f
    var crossfadeProgress = 0f
    var crossfadePlaybackRequested = false
}
