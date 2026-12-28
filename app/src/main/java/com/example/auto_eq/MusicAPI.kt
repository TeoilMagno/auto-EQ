package com.example.auto_eq

import android.util.Log
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.net.URLEncoder

class MusicAPI {
    private val client = OkHttpClient()
    private var lastRequestTimeMs = 0L

    fun search(title: String? = null, artist: String? = null) {
        if (title == null || artist == null) {
            Log.d("AutoEQ", "Missing information to execute the API request")
            return
        }

        val now = System.currentTimeMillis()
        if (now - lastRequestTimeMs < 1100L) {
            Log.d("AutoEQ", "Richiesta saltata (rate limit 1 req/s)")
            return
        }
        lastRequestTimeMs = now

        // Codifica spazi e caratteri speciali per renderli sicuri nell'URL
        val encodedTitle = URLEncoder.encode("\"$title\"", "UTF-8")
        val encodedArtist = URLEncoder.encode("\"$artist\"", "UTF-8")
        val url = "https://musicbrainz.org/ws/2/recording/?query=recording:$encodedTitle%20AND%20artist:$encodedArtist&fmt=json"

        val request = Request.Builder()
            .url(url)
            // Unico requisito per le richieste in lettura su MusicBrainz
            .header("User-Agent", "AutoEQ/1.0 (https://github.com/TeoilMagno)")
            .build()

        Log.d("AutoEQ", "Invio richiesta HTTP -> $url")

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("AutoEQ", "Errore di rete MusicBrainz", e)
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    val body = it.body?.string()
                    if (!it.isSuccessful) {
                        Log.e("AutoEQ", "Errore HTTP ${it.code}: $body")
                        return@use
                    }

                    if (body == null) {
                        Log.e("AutoEQ", "Risposta vuota da MusicBrainz")
                        return@use
                    }

                    // Qui body è garantito di tipo `String` (non nullable)
                    val genre = PresetManager.extractBestGenreFromJson(body)
                    val (presetName, levels) = PresetManager.getPresetForGenre(genre)

                    Log.d("AutoEQ", "Genere estratto: $genre -> Preset: $presetName $levels")
                    EqManager.applyPresetDb(levels)
                }
            }

        })
    }
}
