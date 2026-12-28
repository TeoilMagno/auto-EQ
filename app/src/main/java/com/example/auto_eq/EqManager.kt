package com.example.auto_eq

import android.media.audiofx.DynamicsProcessing
import android.util.Log

object EqManager {
    private var dp: DynamicsProcessing? = null

    // Frequenze di taglio superiori per le 5 bande (in Hz)
    // Coprono: Bassi, Medio-bassi, Medi, Medio-alti, Alti
    private val bandCutoffs = floatArrayOf(120f, 460f, 1800f, 7000f, 20000f)

    fun attachToSession(sessionId: Int) {
        if (sessionId == 0) return

        release()

        try {
            val config = DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                2,                  // canali stereo (L/R)
                true,               // usa Pre-EQ
                bandCutoffs.size,   // 5 bande
                false, 0,           // compressore multi-banda disattivo
                false, 0,           // Post-EQ disattivo
                false               // limiter disattivo
            ).build()

            dp = DynamicsProcessing(0, sessionId, config).apply {
                for (i in bandCutoffs.indices) {
                    val band = DynamicsProcessing.EqBand(true, bandCutoffs[i], 0f)
                    setPreEqBandAllChannelsTo(i, band)
                }
                enabled = true
            }

            Log.d("AutoEQ", "DynamicsProcessing agganciato! Sessione=$sessionId")
        } catch (e: Exception) {
            Log.e("AutoEQ", "Errore inizializzazione DynamicsProcessing", e)
        }
    }

    /**
     * Applica i livelli direttamente in dB (es. listOf(4f, 2f, 0f, -1f, 3f)).
     */
    fun applyPresetDb(levelsDb: List<Float>) {
        val processor = dp ?: run {
            Log.w("AutoEQ", "EQ non ancora agganciato a nessuna sessione audio")
            return
        }

        try {
            processor.enabled = true
            for (i in bandCutoffs.indices) {
                val gain = levelsDb.getOrElse(i) { 0f }.coerceIn(-15f, 15f)
                val band = DynamicsProcessing.EqBand(true, bandCutoffs[i], gain)
                processor.setPreEqBandAllChannelsTo(i, band)
            }
            Log.d("AutoEQ", "Preset applicato: $levelsDb dB")
        } catch (e: Exception) {
            Log.e("AutoEQ", "Errore applicazione preset", e)
        }
    }

    fun reset() {
        applyPresetDb(List(bandCutoffs.size) { 0f })
    }

    fun release() {
        dp?.release()
        dp = null
    }
}
