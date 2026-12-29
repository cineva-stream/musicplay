/*
 * MusicPlay (2026) | Original work by Cineva Group / GPL-3.0 License
 */

package com.cinevagroup.musicplay.audiodsp

interface DeckController {
    val activeDeck: AudioDeck
    val transitionDeck: AudioDeck?
    fun prepareNext(target: CrossfadeTarget): Boolean
    fun primeIncoming(cueMs: Long)
    fun stopIncoming()
    fun startCrossfade(plan: AutomixPlan)
    fun completeHandoff()
    fun cancel()
}
