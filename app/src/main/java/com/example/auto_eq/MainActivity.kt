package com.example.auto_eq

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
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
                    Greeting(
                        songTitle = song.title,
                        songAuthor = song.artist,
                        modifier = Modifier.padding(innerPadding)
                    )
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
        Greeting(songTitle = "Titolo di esempio", songAuthor = "Artista di esempio")
    }
}
