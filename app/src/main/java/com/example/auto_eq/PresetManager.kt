package com.example.auto_eq

import org.json.JSONObject

object PresetManager {

    // Preset neutro di fallback (in dB)
    val FLAT = listOf(0f, 0f, 0f, 0f, 0f)

    // Valori indicativi in dB per le 5 bande standard Android:
    // [Bassi ~60Hz, Medio-bassi ~230Hz, Medi ~910Hz, Medio-alti ~3.6kHz, Alti ~14kHz]
    private val genrePresets: Map<String, List<Float>> = mapOf(
        "rock" to listOf(4f, 2f, -1f, 2f, 4f),
        "metal" to listOf(5f, 1f, -2f, 3f, 5f),
        "punk" to listOf(4f, 2f, 0f, 2f, 3f),
        "pop" to listOf(-1f, 2f, 4f, 2f, -1f),
        "hip hop" to listOf(5f, 3f, 0f, 1f, 2f),
        "rap" to listOf(5f, 3f, 0f, 2f, 2f),
        "trap" to listOf(6f, 3f, -1f, 2f, 3f),
        "electronic" to listOf(5f, 2f, -1f, 2f, 4f),
        "techno" to listOf(6f, 3f, -2f, 2f, 4f),
        "house" to listOf(5f, 2f, 0f, 2f, 3f),
        "jazz" to listOf(3f, 1f, 2f, 1f, 3f),
        "blues" to listOf(3f, 2f, 1f, 2f, 3f),
        "classical" to listOf(4f, 2f, -1f, 2f, 4f),
        "acoustic" to listOf(2f, 1f, 2f, 3f, 2f),
        "indie" to listOf(2f, 1f, 0f, 2f, 3f),
        "r&b" to listOf(4f, 2f, 0f, 1f, 2f),
        "reggae" to listOf(5f, 2f, -1f, 2f, 2f),
        "latin" to listOf(4f, 2f, 0f, 2f, 3f)
    )

    /**
     * Cerca il preset più adatto partendo da un genere/tag (es. "italian trap" -> "trap").
     * Restituisce una coppia (genereRiconosciuto, listaValoriDb).
     */
    fun getPresetForGenre(rawGenre: String?): Pair<String, List<Float>> {
        if (rawGenre.isNullOrBlank()) return "default" to FLAT

        val normalized = rawGenre.trim().lowercase()

        // 1. Corrispondenza esatta
        genrePresets[normalized]?.let { return normalized to it }

        // 2. Corrispondenza parziale (es. "alt rock" contiene "rock")
        val matched = genrePresets.entries.firstOrNull { (key, _) ->
            normalized.contains(key)
        }

        return if (matched != null) {
            matched.key to matched.value
        } else {
            "default" to FLAT
        }
    }

    /**
     * Estrae il tag/genere con il punteggio ("count") più alto
     * dal JSON restituito dall'endpoint /ws/2/recording/ di MusicBrainz.
     */
    fun extractBestGenreFromJson(jsonString: String): String? {
        return try {
            val root = JSONObject(jsonString)
            val recordings = root.optJSONArray("recordings") ?: return null
            if (recordings.length() == 0) return null

            val firstRecording = recordings.getJSONObject(0)
            val tags = firstRecording.optJSONArray("tags") ?: return null
            if (tags.length() == 0) return null

            var bestName: String? = null
            var bestCount = Int.MIN_VALUE

            for (c in 0 until tags.length()) {
                val tag = tags.getJSONObject(c)
                val count = tag.optInt("count", 0)
                val name = tag.optString("name", "")
                if (name.isNotBlank() && count > bestCount) {
                    bestCount = count
                    bestName = name
                }
            }

            bestName
        } catch (e: Exception) {
            null
        }
    }
}