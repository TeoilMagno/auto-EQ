# Auto-EQ (Auto-Equalizer)
Listening to music is an amazing activity, and it's even better when you have a proper headset, or speaker to do so.
Something that can make music even better i properly change the equalizer values depending on the genre you're listening, but as someone that switches very often, it becomes annoying to change the equalizer values every time
## How it works
This is where this app comes in handy, it reads the song your listening to with the notificationListener provided by android itself (it listens only for the Spotify notifications), it extracts title and artist, then it fetches an API request to MusicBrainz to determine the genre of the song, lasty it changes the equalizer values to adapt to such genre
## Notes
This app was fully written first by Gemini, then fixed by Claude, I'm starting to study Kotlin and android studio but it's not in my capabilities to develop such app this quicly by hand
