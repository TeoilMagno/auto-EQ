package com.example.auto_eq

import android.app.Notification
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSession
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class NotificationListener : NotificationListenerService() {

    // Memorizza l'ultimo brano già inviato all'API
    private var lastTrackKey: String? = null
    // Un'unica istanza riusata (non crearne una nuova ogni volta)
    private val musicApi = MusicAPI()

    override fun onCreate() {
        super.onCreate()
        GenreCache.init(this)
        NightcoreDetector.init(this)
    }

    override fun onListenerConnected() {
        Log.d("AutoEQ", "Listener notifiche connesso")
    }
    private fun handleTrack(title: String?, artist: String?) {
        if (title == null || artist == null) return

        // Aggiorna comunque la UI
        NowPlayingState.update(title, artist)

        // Chiama MusicBrainz SOLO se il brano è diverso dall'ultimo
        val currentKey = "${title.trim()}|${artist.trim()}"
        if (currentKey == lastTrackKey) return

        lastTrackKey = currentKey

        musicApi.cancel()  // anche in caso di cache hit

        if (NightcoreDetector.matches(title, artist)) {
            GenreCache.put(title, artist, "nightcore")
            NowPlayingState.setGenre("nightcore")
            return
        }

        val cachedGenre = GenreCache.get(title, artist)
        if (cachedGenre != null) {
            Log.d("AutoEQ", "Cache HIT: $cachedGenre")
            NowPlayingState.setGenre(cachedGenre)
            return
        }

        // In caso di errore, la prossima notifica riproverà
        musicApi.search(title, artist) {
            Log.w("AutoEQ", "Genere non recuperato per $title")
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.spotify.music") return
        val extras = sbn.notification.extras

        val token = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelable(Notification.EXTRA_MEDIA_SESSION, MediaSession.Token::class.java)
        } else {
            @Suppress("DEPRECATION")
            extras.getParcelable(Notification.EXTRA_MEDIA_SESSION)
        }

        if (token != null) {
            val metadata = MediaController(this, token).metadata
            val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)

            if (title != null || artist != null) {
                Log.d("AutoEQ", "Spotify (MediaSession) -> Titolo: $title | Artista: $artist")
                handleTrack(title, artist)
                return
            }
        }

        val fallbackTitle = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val fallbackArtist = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        if (fallbackTitle != null && fallbackArtist != null) {
            Log.d("AutoEQ", "Spotify (Extras) -> Titolo: $fallbackTitle | Artista: $fallbackArtist")
            handleTrack(fallbackTitle, fallbackArtist)
        }
    }
}