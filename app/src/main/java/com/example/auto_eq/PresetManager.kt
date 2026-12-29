package com.example.auto_eq

import org.json.JSONObject

object PresetManager {

    // Preset neutro di fallback (in dB)
    val FLAT = listOf(0f, 0f, 0f, 0f, 0f)

    // Valori indicativi in dB per le 5 bande standard Android:
    // [Bassi ~60Hz, Medio-bassi ~230Hz, Medi ~910Hz, Medio-alti ~3.6kHz, Alti ~14kHz]
    // Bande: 60 Hz, 230 Hz, 910 Hz, 3.6 kHz, 14 kHz (valori in dB)
    private val genrePresets: Map<String, List<Float>> = mapOf(
        // Rock e derivati
        "rock" to listOf(4f, 2f, -1f, 2f, 3f),
        "hard rock" to listOf(4f, 2f, -1f, 3f, 3f),
        "metal" to listOf(4f, 1f, -2f, 2f, 3f),
        "punk" to listOf(3f, 2f, 0f, 3f, 2f),
        "grunge" to listOf(4f, 2f, 0f, 1f, 2f),
        "indie" to listOf(2f, 1f, 0f, 2f, 2f),
        "alternative" to listOf(3f, 1f, 0f, 2f, 2f),
        "nightcore" to listOf(4f, 2f, 0f, 1f, 1f),

        // Pop
        "pop" to listOf(1f, 1f, 2f, 2f, 1f),
        "k pop" to listOf(3f, 1f, 1f, 3f, 3f),
        "synth pop" to listOf(3f, 1f, 0f, 2f, 3f),
        "disco" to listOf(4f, 2f, 0f, 2f, 3f),
        "funk" to listOf(4f, 3f, -1f, 2f, 2f),

        // Urban
        "hip hop" to listOf(5f, 3f, -1f, 1f, 2f),
        "rap" to listOf(4f, 2f, 1f, 2f, 1f),
        "trap" to listOf(6f, 2f, -2f, 1f, 3f),
        "drill" to listOf(5f, 2f, -1f, 2f, 2f),
        "r&b" to listOf(4f, 2f, 0f, 1f, 2f),
        "soul" to listOf(2f, 2f, 1f, 2f, 1f),
        "reggae" to listOf(4f, 1f, -1f, 1f, 2f),
        "reggaeton" to listOf(5f, 3f, -1f, 1f, 2f),
        "latin" to listOf(3f, 1f, 0f, 2f, 3f),

        // Elettronica
        "electronic" to listOf(5f, 1f, -1f, 1f, 4f),
        "house" to listOf(5f, 2f, -1f, 1f, 3f),
        "techno" to listOf(5f, 2f, -2f, 1f, 3f),
        "trance" to listOf(4f, 1f, -1f, 2f, 4f),
        "dubstep" to listOf(6f, 2f, -2f, 2f, 3f),
        "drum and bass" to listOf(5f, 2f, -1f, 2f, 3f),
        "lofi" to listOf(3f, 2f, 0f, -1f, -2f),
        "ambient" to listOf(2f, 0f, 0f, 1f, 2f),

        // Acustica e tradizionale
        "jazz" to listOf(2f, 1f, 0f, 1f, 2f),
        "blues" to listOf(2f, 1f, 1f, 2f, 1f),
        "classical" to listOf(1f, 0f, 0f, 0f, 1f),
        "acoustic" to listOf(1f, 1f, 1f, 2f, 2f),
        "folk" to listOf(1f, 1f, 1f, 2f, 1f),
        "country" to listOf(2f, 1f, 1f, 3f, 2f),

        // Parlato
        "podcast" to listOf(-4f, -1f, 3f, 3f, -1f)
    )
    private val aliases = mapOf(
        "hiphop" to "hip hop", "rnb" to "r&b", "edm" to "electronic",
        "lo fi" to "lofi", "dnb" to "drum and bass", "classica" to "classical"
    )

    private fun matchKey(raw: String): String? {
        var g = raw.lowercase().replace('-', ' ').trim()
        for ((alias, key) in aliases) {
            g = g.replace(Regex("\\b$alias\\b"), key)
        }
        // Solo parole intere, preferendo la chiave più lunga
        return genrePresets.keys
            .filter { " $g ".contains(" $it ") }
            .maxByOrNull { it.length }
    }

    /**
     * Cerca il preset più adatto partendo da un genere/tag (es. "italian trap" -> "trap").
     * Restituisce una coppia (genereRiconosciuto, listaValoriDb).
     */
    fun getPresetForGenre(rawGenre: String?): Pair<String, List<Float>> {
        val key = rawGenre?.let(::matchKey) ?: return "default" to FLAT
        return key to genrePresets.getValue(key)
    }

    /**
     * Estrae il tag/genere con il punteggio ("count") più alto
     * dal JSON restituito dall'endpoint /ws/2/recording/ di MusicBrainz.
     */
    /** Il tag più votato che corrisponde a un preset. */
    fun extractBestGenreFromJson(jsonString: String, arrayName: String): String? {
        return try {
            val recordings = JSONObject(jsonString).optJSONArray(arrayName) ?: return null
            for (r in 0 until recordings.length()) {
                val tags = recordings.getJSONObject(r).optJSONArray("tags") ?: continue
                val best = (0 until tags.length())
                    .map { tags.getJSONObject(it) }
                    .sortedByDescending { it.optInt("count", 0) }
                    .map { it.optString("name", "") }
                    .firstOrNull { matchKey(it) != null }
                if (best != null) return best
            }
            null
        } catch (e: Exception) {
            null
        }
    }
}