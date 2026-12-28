package com.example.auto_eq

import android.media.audiofx.Equalizer
import android.util.Log

object EqManager {
    private var equalizer: Equalizer? = null

    fun attachToSession(sessionId: Int) {
        if (sessionId == 0) return

        // Rilascia eventuale istanza precedente
        release()

        try {
            equalizer = Equalizer(0, sessionId).apply {
                enabled = true
                Log.d("AutoEQ", "EQ agganciato! Sessione=$sessionId, Bande=$numberOfBands, Range=${bandLevelRange.toList()}")
            }
        } catch (e: Exception) {
            Log.e("AutoEQ", "Errore inizializzazione Equalizer", e)
        }
    }

    /**
     * Applica i livelli in decibel (es. listOf(4f, 2f, 0f, -1f, 3f)).
     * Android accetta millibel (1 dB = 100 mB).
     */
    fun applyPresetDb(levelsDb: List<Float>) {
        val eq = equalizer ?: run {
            Log.w("AutoEQ", "EQ non ancora agganciato a nessuna sessione audio")
            return
        }

        val minMb = eq.bandLevelRange[0].toInt()
        val maxMb = eq.bandLevelRange[1].toInt()

        for (c in 0 until eq.numberOfBands) {
            val db = levelsDb.getOrElse(c) { 0f }
            val mb = (db * 100f).toInt().coerceIn(minMb, maxMb)
            eq.setBandLevel(c.toShort(), mb.toShort())
        }
        Log.d("AutoEQ", "Preset applicato: $levelsDb dB")
    }

    fun reset() {
        val eq = equalizer ?: run {
            Log.w("AutoEQ", "EQ non ancora agganciato a nessuna sessione audio")
            return
        }

        for (i in 0 until eq.numberOfBands) {
            eq.setBandLevel(i.toShort(), 0.toShort())
        }
        Log.d("AutoEQ", "EQ resettato a 0 dB su tutte le ${eq.numberOfBands} bande")
    }

    fun release() {
        equalizer?.release()
        equalizer = null
    }
}