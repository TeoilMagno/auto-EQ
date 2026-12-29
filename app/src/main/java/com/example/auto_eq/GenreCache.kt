package com.example.auto_eq

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.io.File

object GenreCache {
    private const val FILE_NAME = "genre_cache.json"
    private var cacheFile: File? = null
    private val cache = mutableMapOf<String, String>()
    private var initialized = false

    @Synchronized
    fun getAll(): Map<String, String> = cache.toMap()

    @Synchronized
    fun remove(key: String) { cache.remove(key); saveToDisk() }

    @Synchronized
    fun removeNightcore(artist: String) {
        val suffix = "|${artist.trim().lowercase()}"
        cache.entries.removeAll { it.key.endsWith(suffix) && it.value == "nightcore" }
        saveToDisk()
    }
    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        cacheFile = File(context.applicationContext.filesDir, FILE_NAME)
        loadFromDisk()
        initialized = true
    }

    @Synchronized
    fun get(title: String, artist: String): String? {
        return cache[makeKey(title, artist)]
    }

    @Synchronized
    fun put(title: String, artist: String, genre: String) {
        val key = makeKey(title, artist)
        if (cache[key] == genre) return
        cache[key] = genre
        saveToDisk()
        Log.d("AutoEQ", "Salvato in cache: $key -> $genre")
    }

    @Synchronized
    fun clear() {
        cache.clear()
        saveToDisk()
        Log.d("AutoEQ", "Cache generi svuotata")
    }

    private fun makeKey(title: String, artist: String): String {
        return "${title.trim().lowercase()}|${artist.trim().lowercase()}"
    }

    private fun loadFromDisk() {
        val file = cacheFile ?: return
        if (!file.exists()) return

        try {
            val json = JSONObject(file.readText())
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                cache[key] = json.getString(key)
            }
            Log.d("AutoEQ", "Cache caricata: ${cache.size} brani")
        } catch (e: Exception) {
            Log.e("AutoEQ", "Errore lettura cache", e)
        }
    }

    private fun saveToDisk() {
        val file = cacheFile ?: return
        try {
            val json = JSONObject()
            for ((key, value) in cache) {
                json.put(key, value)
            }
            file.writeText(json.toString())
        } catch (e: Exception) {
            Log.e("AutoEQ", "Errore scrittura cache", e)
        }
    }
}