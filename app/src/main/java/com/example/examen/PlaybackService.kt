package com.example.examen

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private lateinit var player: ExoPlayer

    companion object {
        val mediaItems = mutableListOf<MediaItem>()
    }

    // --- CÓDIGO PARA SERVICIO EN PRIMER PLANO ---
    private val CHANNEL_ID = "PlaybackServiceChannel"
    private val NOTIFICATION_ID = 1

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID, "Canal de Reproducción",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    private fun createNotification(): Notification {
        // Versión simple sin título de canción
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Reproduciendo música")
            .setContentText("Tu música está sonando")
            .setSmallIcon(R.mipmap.ic_launcher)
            .build()
    }

    // --- playerListener REVERTIDO (simple) ---
    // Solo maneja el Servicio en Primer Plano
    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) {
                createNotificationChannel()
                val notification = createNotification()
                startForeground(NOTIFICATION_ID, notification)
            } else {
                stopForeground(STOP_FOREGROUND_REMOVE)
            }
        }
    }
    // --- FIN DEL CÓDIGO REVERTIDO ---

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "ACTION_PLAY_PAUSE" -> {
                if (player.isPlaying) player.pause() else player.play()
            }
            "ACTION_STOP" -> {
                player.stop()
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onCreate() {
        super.onCreate()

        player = ExoPlayer.Builder(this).build()
        mediaSession = MediaSession.Builder(this, player).build()

        // Activa el listener simple
        player.addListener(playerListener)

        if (mediaItems.isNotEmpty()) {
            player.setMediaItems(mediaItems)
            player.prepare()
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onDestroy() {
        mediaSession?.release()
        player.release()
        super.onDestroy()
    }
}