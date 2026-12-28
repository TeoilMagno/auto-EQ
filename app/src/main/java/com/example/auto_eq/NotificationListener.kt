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

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.spotify.music") return

        val extras = sbn.notification.extras

        // reads the metadata from the token MediaSession
        val token = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelable(Notification.EXTRA_MEDIA_SESSION, MediaSession.Token::class.java)
        } else {
            @Suppress("DEPRECATION")
            extras.getParcelable(Notification.EXTRA_MEDIA_SESSION)
        }

        if (token != null) {
            val controller = MediaController(this, token)
            val metadata = controller.metadata
            val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)

            if (title != null || artist != null) {
                Log.d("AutoEQ", "Spotify (MediaSession) -> Titolo: $title | Artista: $artist")
                NowPlayingState.update(title, artist)
                return
            }
        }

        // fallback: tries to read title and artist from the notifications
        val fallbackTitle = extras.getCharSequence(Notification.EXTRA_TITLE)
        val fallbackArtist = extras.getCharSequence(Notification.EXTRA_TEXT)
        if (fallbackTitle != null || fallbackArtist != null) {
            Log.d("AutoEQ", "Spotify (Extras) -> Titolo: $fallbackTitle | Artista: $fallbackArtist")
            NowPlayingState.update(fallbackTitle?.toString(), fallbackArtist?.toString())
        }
    }
}