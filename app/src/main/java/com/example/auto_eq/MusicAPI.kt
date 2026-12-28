package com.example.auto_eq

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import okhttp3.*
import java.io.IOException
import java.net.URLEncoder

class MusicAPI {
    private val client = OkHttpClient()
    private val main = Handler(Looper.getMainLooper())
    private var lastRequestMs = 0L
    private var requestId = 0
    private var currentCall: Call? = null

    /** Annulla richieste in attesa o in corso. */
    fun cancel() {
        requestId++
        main.removeCallbacksAndMessages(null)
        currentCall?.cancel()
    }

    fun search(title: String, artist: String, onError: () -> Unit) {
        cancel()
        val id = requestId

        // "Song - 2011 Remaster" e "Song (feat. X)" spesso non danno risultati
        val cleanTitle = title
            .replace(Regex("(?i)\\s+-\\s+.*(remaster|version|edit|live).*$"), "")
            .replace(Regex("(?i)\\s*[(\\[](feat|with)\\b.*?[)\\]]"), "")
        val mainArtist = artist.substringBefore(",")

        val recordingQuery = "recording:${quote(cleanTitle)} AND artist:${quote(mainArtist)}"

        fetch(id, "recording", recordingQuery, onError) { body ->
            val genre = PresetManager.extractBestGenreFromJson(body, "recordings")
            if (genre != null) {
                apply(title, artist, genre)
            } else {
                fetch(id, "artist", "artist:${quote(mainArtist)}", onError) { artistBody ->
                    apply(title, artist, PresetManager.extractBestGenreFromJson(artistBody, "artists"))
                }
            }
        }
    }

    private fun quote(s: String) =
        "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

    private fun apply(title: String, artist: String, genre: String?) {
        if (genre != null) GenreCache.put(title, artist, genre)
        val (preset, levels) = PresetManager.getPresetForGenre(genre)
        Log.d("AutoEQ", "Genere: $genre -> Preset: $preset $levels")
        EqManager.applyPresetDb(levels)
    }

    private fun fetch(
        id: Int, entity: String, query: String,
        onError: () -> Unit, onBody: (String) -> Unit
    ) {
        // Aspetta il proprio turno invece di saltare la richiesta
        val wait = (lastRequestMs + 1100 - SystemClock.elapsedRealtime()).coerceAtLeast(0)

        main.postDelayed({
            lastRequestMs = SystemClock.elapsedRealtime()
            val limit = if (entity == "artist") "&limit=1" else ""
            val request = Request.Builder()
                .url("https://musicbrainz.org/ws/2/$entity/?query=${URLEncoder.encode(query, "UTF-8")}&fmt=json$limit")
                .header("User-Agent", "AutoEQ/1.0 (https://github.com/TeoilMagno)")
                .build()

            currentCall = client.newCall(request).also { call ->
                call.enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) = deliver(null)

                    override fun onResponse(call: Call, response: Response) {
                        val body = try {
                            response.use { if (it.isSuccessful) it.body?.string() else null }
                        } catch (e: IOException) {
                            null
                        }
                        deliver(body)
                    }

                    // Torna sul main thread e scarta le risposte vecchie
                    private fun deliver(body: String?) {
                        main.post {
                            if (id != requestId) return@post
                            if (body != null) onBody(body) else onError()
                        }
                    }
                })
            }
        }, wait)
    }
}