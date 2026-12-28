package com.example.auto_eq

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SongInfo(
    val title: String? = null,
    val artist: String? = null
)

object NowPlayingState {
    private val _currentSong = MutableStateFlow(SongInfo())
    val currentSong: StateFlow<SongInfo> = _currentSong.asStateFlow()

    fun update(title: String?, artist: String?) {
        _currentSong.value = SongInfo(title = title, artist = artist)
    }
}