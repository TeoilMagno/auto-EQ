package com.example.auto_eq

import android.media.audiofx.DynamicsProcessing
import android.os.Handler
import android.os.Looper
import android.util.Log
import kotlinx.coroutines.flow.*

object EqManager {
    private var dp: DynamicsProcessing? = null
    private var currentSessionId: Int = -1

    // Frequenze di taglio superiori per le 5 bande (in Hz)
    // Coprono: Bassi, Medio-bassi, Medi, Medio-alti, Alti
    private val bandCutoffs = floatArrayOf(120f, 460f, 1800f, 7000f, 20000f)
    private val handler = Handler(Looper.getMainLooper())
    private val _levels = MutableStateFlow(List(5) { 0f })
    private val _presetName = MutableStateFlow<String?>(null)
    val presetName = _presetName.asStateFlow()
    val levels = _levels.asStateFlow()

    fun attachToSession(sessionId: Int, isRetry: Boolean = false) {
        if (sessionId <= 0) return

        if (sessionId == currentSessionId && dp != null) {
            Log.d("AutoEQ", "EQ già agganciato alla sessione $sessionId")
            return
        }

        release()

        try {
            val config = DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                2,
                true, bandCutoffs.size,
                false, 0,
                false, 0,
                false
            ).build()

            dp = DynamicsProcessing(0, sessionId, config).apply {
                for (i in bandCutoffs.indices) {
                    setPreEqBandAllChannelsTo(i, DynamicsProcessing.EqBand(true, bandCutoffs[i], 0f))
                }
                enabled = true
            }
            currentSessionId = sessionId
            applyPresetDb(_levels.value, _presetName.value)
            Log.d("AutoEQ", "DynamicsProcessing agganciato! Sessione=$sessionId")
        } catch (e: Exception) {
            currentSessionId = -1
            Log.e("AutoEQ", "Errore init DynamicsProcessing (sessionId=$sessionId, retry=$isRetry)", e)

            // Se fallisce al primo tentativo, riprova una sola volta dopo 300ms
            if (!isRetry) {
                handler.postDelayed({
                    attachToSession(sessionId, isRetry = true)
                }, 300L)
            }
        }
    }

    /**
     * Applica i livelli direttamente in dB (es. listOf(4f, 2f, 0f, -1f, 3f)).
     */
    fun applyPresetDb(levelsDb: List<Float>, name: String? = null) {
        _presetName.value = name   // null = modifica manuale
        _levels.value = levelsDb
        _levels.value = levelsDb  // salvato anche se l'EQ non è ancora pronto
        val processor = dp ?: return
        val headroom = (levelsDb.maxOrNull() ?: 0f).coerceAtLeast(0f)

        try {
            for (i in bandCutoffs.indices) {
                val gain = (levelsDb.getOrElse(i) { 0f } - headroom).coerceIn(-15f, 15f)
                processor.setPreEqBandAllChannelsTo(
                    i, DynamicsProcessing.EqBand(true, bandCutoffs[i], gain)
                )
            }
            processor.enabled = true
        } catch (e: Exception) {
            Log.e("AutoEQ", "Errore applicazione preset", e)
        }
    }

    fun reset() = applyPresetDb(List(bandCutoffs.size) { 0f }, "flat")

    fun release() {
        try {
            dp?.enabled = false
            dp?.release()
        } catch (e: Exception) {
            Log.w("AutoEQ", "Errore durante release EQ", e)
        } finally {
            dp = null
            currentSessionId = -1
        }
    }

    fun detach(sessionId: Int) {
        // Annulla l'eventuale retry di una sessione ormai chiusa
        handler.removeCallbacksAndMessages(null)
        if (sessionId == currentSessionId) release()
    }
}
