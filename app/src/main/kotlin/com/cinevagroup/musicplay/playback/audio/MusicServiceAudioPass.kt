// MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License

package com.cinevagroup.musicplay.playback.audio

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.cinevagroup.musicplay.constants.AudioOffload
import com.cinevagroup.musicplay.constants.AudioPassFixedVolumeKey
import com.cinevagroup.musicplay.constants.AudioPassMode
import com.cinevagroup.musicplay.constants.AudioPassModeKey
import com.cinevagroup.musicplay.constants.AudioPassRestoreKey
import com.cinevagroup.musicplay.constants.HiFiResamplerKey
import com.cinevagroup.musicplay.constants.PreferUsbDacKey
import com.cinevagroup.musicplay.constants.UsbPassthroughKey
import com.cinevagroup.musicplay.extensions.collect
import com.cinevagroup.musicplay.extensions.toEnum
import com.cinevagroup.musicplay.playback.audio.pass.AudioPass
import com.cinevagroup.musicplay.playback.audio.pass.LabSound
import com.cinevagroup.musicplay.playback.audio.pass.PassBlocker
import com.cinevagroup.musicplay.playback.audio.pass.PassBlockersBefore
import com.cinevagroup.musicplay.playback.audio.pass.clearPassBlockers
import com.cinevagroup.musicplay.playback.audio.pass.passBlockersOf
import com.cinevagroup.musicplay.playback.audio.pass.restorePassBlockers
import com.cinevagroup.musicplay.utils.get

internal class MusicServiceAudioPass(
    private val scope: CoroutineScope,
    private val dataStore: DataStore<Preferences>,
    private val audioLabStore: AudioLabStore,
    private val audioOutputs: AudioOutputs,
    private val audioPass: AudioPass,
    private val playerVolume: MutableStateFlow<Float>,
    private val onUpdateAudioOffload: (Boolean) -> Unit,
    private val onReapplyEq: () -> Unit,
) {
    private val _passBlockers = MutableStateFlow<Set<PassBlocker>>(emptySet())
    val passBlockers: StateFlow<Set<PassBlocker>> = _passBlockers.asStateFlow()

    val canRestorePassBlockers: Flow<Boolean> by lazy {
        dataStore.data.map { it[AudioPassRestoreKey] != null }.distinctUntilChanged()
    }

    fun clearPassBlockers() {
        val lab = audioLabStore
        val volume = playerVolume.value
        scope.launch {
            dataStore.edit { prefs ->
                prefs[AudioPassRestoreKey] = passJson.encodeToString(PassBlockersBefore.of(prefs, lab, volume))
                prefs.clearPassBlockers()
            }
        }
        audioLabStore.clearPassBlockers()
        playerVolume.value = 1f
    }

    fun restorePassBlockers() {
        scope.launch {
            var before: PassBlockersBefore? = null
            dataStore.edit { prefs ->
                before = prefs[AudioPassRestoreKey]?.let { runCatching { passJson.decodeFromString<PassBlockersBefore>(it) }.getOrNull() }
                before?.let(prefs::restorePassBlockers)
                prefs.remove(AudioPassRestoreKey)
            }
            before?.let {
                audioLabStore.restorePassBlockers(it)
                playerVolume.value = it.playerVolume
            }
        }
    }

    fun observeAudioPassSettings() {
        val labSound = audioLabStore.state.map { LabSound.of(it) }
        combine(dataStore.data, labSound, playerVolume) { prefs, lab, volume ->
            passBlockersOf(prefs, lab, volume)
        }.distinctUntilChanged()
            .collect(scope) { blockers ->
                _passBlockers.value = blockers
                audioOutputs.floatAllowed = PassBlocker.EQUALIZER !in blockers && PassBlocker.AUDIO_FX !in blockers
            }

        combine(dataStore.data, passBlockers) { prefs, blockers ->
            PassSettings(
                enabled = prefs[UsbPassthroughKey] ?: false,
                mode = prefs[AudioPassModeKey].toEnum(AudioPassMode.Default),
                blocked = blockers.isNotEmpty(),
                fixedVolume = prefs[AudioPassFixedVolumeKey] ?: false,
            )
        }.distinctUntilChanged().collect(scope) {
            audioPass.update(it.enabled, it.mode, it.blocked, it.fixedVolume)
            onUpdateAudioOffload(dataStore.get(AudioOffload, false))
            onReapplyEq()
        }

        scope.launch {
            dataStore.data.map { it[PreferUsbDacKey] ?: false }.distinctUntilChanged().collect {
                audioOutputs.preferUsb = it
            }
        }
        scope.launch {
            dataStore.data.map { it[UsbPassthroughKey] ?: false }.distinctUntilChanged().collect {
                audioOutputs.passthrough = it
            }
        }
        scope.launch {
            dataStore.data.map { it[HiFiResamplerKey] ?: false }.distinctUntilChanged().collect {
                audioOutputs.resampler = it
            }
        }
    }
}

private data class PassSettings(val enabled: Boolean, val mode: AudioPassMode, val blocked: Boolean, val fixedVolume: Boolean)
private val passJson = Json { ignoreUnknownKeys = true }
