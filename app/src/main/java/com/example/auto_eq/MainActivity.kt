package com.example.auto_eq

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AutoEQTheme {
                // Osserva automaticamente i cambiamenti del brano
                val song by NowPlayingState.currentSong.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Greeting(
                            songTitle = song.title,
                            songAuthor = song.artist,
                            modifier = Modifier.padding(innerPadding)
                        )
                        BoostBasses(
                            onClick = { EqManager.applyPresetDb(listOf(6f, 3f, 0f, -2f, -2f)) }
                        )
                        BoostHighs(
                            onClick = { EqManager.applyPresetDb(listOf(-4f, -2f, 0f, 3f, 6f)) }
                        )
                        ResetEQ (
                            onClick = { EqManager.reset() }
                        )
                        TestGenereFromPreset(
                            onClick = {
                                val (matchedGenre, levels) = PresetManager.getPresetForGenre("italian trap")
                                EqManager.applyPresetDb(levels)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(songTitle: String? = null, songAuthor: String? = null, modifier: Modifier = Modifier) {
    if (songTitle == null || songAuthor == null) {
        Text(
            text = "Non stai ascoltando nulla",
            modifier = modifier
        )
    } else {
        Text(
            text = "Stai ascoltando\ntitolo: $songTitle\ndi $songAuthor",
            modifier = modifier
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AutoEQTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Greeting(songTitle = "Titolo di esempio", songAuthor = "Artista di esempio")
            BoostBasses(onClick = {})
            BoostHighs(onClick = {})
            ResetEQ(onClick = {})
            TestGenereFromPreset(onClick = {})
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