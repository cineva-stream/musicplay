/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * Mochy-Music (2026) | Original work by © Mochy
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.playback.audio

import com.cinevagroup.musicplay.audiodsp.AudioFxConfigProvider
import com.cinevagroup.musicplay.audiodsp.EightDParams
import com.cinevagroup.musicplay.audiodsp.LoudnessParams
import com.cinevagroup.musicplay.audiodsp.ReverbParams
import com.cinevagroup.musicplay.audiodsp.SpatialParams
import com.cinevagroup.musicplay.audiodsp.StageParams
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioFxService @Inject constructor() : AudioFxConfigProvider {
    @Volatile
    override var reverb: ReverbParams = ReverbParams()

    @Volatile
    override var loudness: LoudnessParams = LoudnessParams()

    @Volatile
    override var spatial: SpatialParams = SpatialParams()

    @Volatile
    override var eightD: EightDParams = EightDParams()

    @Volatile
    override var stage: StageParams = StageParams.Off

    override val stageLevels: FloatArray = FloatArray(6)

    @Volatile
    override var loudnessReductionDb: Float = 0f
}
