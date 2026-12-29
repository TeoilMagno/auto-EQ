package com.example.auto_eq

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.auto_eq.ui.theme.AutoEQTheme
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GenreCache.init(this)
        NightcoreDetector.init(this)
        enableEdgeToEdge()
        setContent {
            AutoEQTheme {
                val song by NowPlayingState.currentSong.collectAsState()
                var showCache by rememberSaveable { mutableStateOf(false) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (showCache) {
                        CacheScreen(
                            onBack = { showCache = false },
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .padding(innerPadding)
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NotificationPermissionButton()
                            Greeting(title = song.title, artist = song.artist)
                            song.genre?.let { Text("Genere: $it") }

                            val title = song.title
                            val artist = song.artist
                            if (title != null && artist != null) {
                                var marked by remember(artist) { mutableStateOf(NightcoreDetector.isMarked(artist)) }

                                OutlinedButton(onClick = {
                                    marked = !marked
                                    NightcoreDetector.setMarked(artist, marked)
                                    if (!marked) GenreCache.removeNightcore(artist)

                                    if (NightcoreDetector.matches(title, artist)) {
                                        GenreCache.put(title, artist, "nightcore")
                                        NowPlayingState.setGenre("nightcore")
                                    } else {
                                        NowPlayingState.setGenre(GenreCache.get(title, artist))
                                    }
                                }) {
                                    Text(if (marked) "Rimuovi artista nightcore" else "Questo artista fa nightcore")
                                }
                            }

                            EqualizerView()
                            Button(onClick = { showCache = true }) { Text("Brani in cache") }

                            // Pulsanti di test
                            BoostBasses(
                                onClick = { EqManager.applyPresetDb(listOf(6f, 3f, 0f, -2f, -2f)) }
                            )
                            BoostHighs(
                                onClick = { EqManager.applyPresetDb(listOf(-4f, -2f, 0f, 3f, 6f)) }
                            )
                            ResetEQ(onClick = { EqManager.reset() })
                            TestGenereFromPreset(
                                onClick = {
                                    val (name, levels) = PresetManager.getPresetForGenre("italian trap")
                                    EqManager.applyPresetDb(levels, name)
                                }
                            )
                            ClearGenreCache(onClick = { GenreCache.clear() })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(title: String? = null, artist: String? = null) {
    if (title == null || artist == null) {
        Text(
            text = "Non stai ascoltando nulla"
        )
    } else {
        Text(
            text = "Stai ascoltando\ntitolo: $title\ndi $artist"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AutoEQTheme {
        val song by NowPlayingState.currentSong.collectAsState()
        var showCache by rememberSaveable { mutableStateOf(false) }
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            if (showCache) {
                CacheScreen(
                    onBack = { showCache = false },
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NotificationPermissionButton()
                    Greeting(title = song.title, artist = song.artist)
                    song.genre?.let { Text("Genere: $it") }

                    val title = song.title
                    val artist = song.artist
                    if (title != null && artist != null) {
                        var marked by remember(artist) { mutableStateOf(NightcoreDetector.isMarked(artist)) }

                        OutlinedButton( onClick = {} ) {
                            Text(if (marked) "Rimuovi artista nightcore" else "Questo artista fa nightcore")
                        }
                    }

                    EqualizerView()
                    Button( onClick = {} ) {
                        Text("Brani in cache")
                    }

                    // Pulsanti di test
                    BoostBasses( onClick = {} )
                    BoostHighs( onClick = {} )
                    ResetEQ( onClick = {} )
                    TestGenereFromPreset( onClick = {} )
                    ClearGenreCache(onClick = {})
                }
            }
        }
    }
}

@Composable
fun BoostBasses(onClick: () -> Unit) {
    Button(onClick = { onClick() }) {
        Text("Boost Basses")
    }
}

@Composable
fun BoostHighs(onClick: () -> Unit) {
    Button(onClick = { onClick() }) {
        Text("Boost Highs")
    }
}

@Composable
fun ResetEQ(onClick: () -> Unit) {
    Button( onClick = { onClick() }) {
        Text("Reset (Piatto)")
    }
}

@Composable
fun TestGenereFromPreset(onClick: () -> Unit) {
    Button( onClick = { onClick() }) {
        Text("Test Genere")
    }
}

@Composable
fun ClearGenreCache(onClick: () -> Unit) {
    Button( onClick = { onClick() }) {
        Text("Clear Genre Cache")
    }
}