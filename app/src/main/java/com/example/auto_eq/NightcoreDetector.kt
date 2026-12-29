package com.example.auto_eq

import android.content.Context
import android.content.SharedPreferences

object NightcoreDetector {
    private lateinit var prefs: SharedPreferences
    private val keywords = Regex("(?i)\\b(nightcore|sped[ -]?up|speed up)\\b")

    fun init(context: Context) {
        prefs = context.applicationContext
            .getSharedPreferences("nightcore_artists", Context.MODE_PRIVATE)
    }

    private fun key(artist: String) = artist.trim().lowercase()

    fun isMarked(artist: String) = prefs.getBoolean(key(artist), false)

    fun setMarked(artist: String, marked: Boolean) {
        prefs.edit().putBoolean(key(artist), marked).apply()
    }

    fun matches(title: String, artist: String) =
        isMarked(artist) || keywords.containsMatchIn("$title $artist")
}