package audiobook.reader.pro.service.audio

import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private lateinit var ttsPlayer: TtsPlayer

    override fun onCreate() {
        super.onCreate()
        
        ttsPlayer = TtsPlayer(
            context = this,
            onInit = { success ->
                // Handle initialization
            },
            onProgress = { utteranceId, start, end ->
                // Update session position if needed
            }
        )

        // For MVP, we use a simple ForwardingPlayer or just manual session updates
        // Since TtsPlayer isn't a full Media3 Player, we'll use a dummy player for the session
        val dummyPlayer = androidx.media3.exoplayer.ExoPlayer.Builder(this).build()
        
        mediaSession = MediaSession.Builder(this, dummyPlayer).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onDestroy() {
        ttsPlayer.release()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}
