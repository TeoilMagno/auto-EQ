package com.example.auto_eq

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
fun NotificationPermissionButton() {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(true) }

    // Ricontrolla quando torni dalle impostazioni
    LifecycleResumeEffect(Unit) {
        granted = context.packageName in
                NotificationManagerCompat.getEnabledListenerPackages(context)
        onPauseOrDispose { }
    }

    if (!granted) {
        Button(onClick = {
            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }) { Text("Consenti accesso alle notifiche") }
    }
}

@Composable
fun CacheScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    var songs by remember { mutableStateOf(GenreCache.getAll().toList()) }
    BackHandler(onBack = onBack)

    Column(modifier.padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onBack) { Text("Indietro") }
            OutlinedButton(onClick = { GenreCache.clear(); songs = emptyList() }) {
                Text("Svuota")
            }
        }
        LazyColumn {
            items(songs, key = { it.first }) { (key, genre) ->
                ListItem(
                    headlineContent = { Text(key.substringBefore("|")) },
                    supportingContent = { Text("${key.substringAfter("|")} • $genre") },
                    trailingContent = {
                        TextButton(onClick = {
                            GenreCache.remove(key)
                            songs = GenreCache.getAll().toList()
                        }) { Text("Elimina") }
                    }
                )
            }
        }
    }
}