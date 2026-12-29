package com.example.auto_eq

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SongInfo (
    val title: String? = null,
    val artist: String? = null,
    val genre: String? = null
)

object NowPlayingState {
    private val _currentSong = MutableStateFlow(SongInfo())
    val currentSong: StateFlow<SongInfo> = _currentSong.asStateFlow()

    fun update(title: String?, artist: String?) {
        val c = _currentSong.value
        if (c.title != title || c.artist != artist)
            _currentSong.value = SongInfo(title, artist)
    }

    fun setGenre(genre: String?) {
        val (preset, levels) = PresetManager.getPresetForGenre(genre)
        _currentSong.value = _currentSong.value.copy(genre = genre ?: "non trovato")
        EqManager.applyPresetDb(levels, if (preset == "default") "flat" else preset)
    }
}