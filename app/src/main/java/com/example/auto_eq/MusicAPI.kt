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
        onError: () -> Unit, attempt: Int = 0, onBody: (String) -> Unit
    ) {
        val rateWait = (lastRequestMs + 1100 - SystemClock.elapsedRealtime()).coerceAtLeast(0)
        val backoff = if (attempt == 0) 0L else 1000L shl attempt  // 2s, 4s, 8s

        main.postDelayed({
            lastRequestMs = SystemClock.elapsedRealtime()
            val limit = if (entity == "artist") "&limit=1" else ""
            val request = Request.Builder()
                .url("https://musicbrainz.org/ws/2/$entity/?query=${URLEncoder.encode(query, "UTF-8")}&fmt=json$limit")
                .header("User-Agent", "AutoEQ/1.0 (https://github.com/TeoilMagno)")
                .build()

            Log.d("AutoEQ", "Invio richiesta (tentativo ${attempt + 1}) -> ${request.url}")

            currentCall = client.newCall(request).also { call ->
                call.enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        Log.e("AutoEQ", "Richiesta fallita o annullata: ${e.message}")
                        deliver(null, retry = true)
                    }

                    override fun onResponse(call: Call, response: Response) {
                        Log.d("AutoEQ", "Risposta HTTP ${response.code}")
                        val retry = response.code == 503 || response.code == 429
                        try {
                            response.use {
                                deliver(if (it.isSuccessful) it.body?.string() else null, retry)
                            }
                        } catch (e: IOException) {
                            deliver(null, retry = true)
                        }
                    }

                    private fun deliver(body: String?, retry: Boolean) {
                        main.post {
                            if (id != requestId) return@post  // brano cambiato
                            when {
                                body != null -> onBody(body)
                                retry && attempt < 3 ->
                                    fetch(id, entity, query, onError, attempt + 1, onBody)
                                else -> onError()
                            }
                        }
                    }
                })
            }
        }, maxOf(rateWait, backoff))
    }
}