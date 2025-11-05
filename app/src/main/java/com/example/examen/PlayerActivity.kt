package com.example.examen

import android.content.ComponentName
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.media3.ui.PlayerView
import com.google.common.util.concurrent.MoreExecutors

class PlayerActivity : AppCompatActivity() {

    private lateinit var playerView: PlayerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        // 1. Encontrar el PlayerView del layout [cite: 39]
        playerView = findViewById(R.id.playerView)
    }

    // 2. onStart() se llama cuando la actividad se vuelve visible
    override fun onStart() {
        super.onStart()
        // 3. Conectarse al PlaybackService
        initializeController()
    }

    private fun initializeController() {
        // El SessionToken nos dice "a qué servicio nos queremos conectar"
        val sessionToken = SessionToken(this, ComponentName(this, PlaybackService::class.java))

        // Creamos un MediaController (control remoto) para hablar con el servicio
        val controllerFuture = MediaController.Builder(this, sessionToken).buildAsync()

        // 4. Cuando el "control remoto" esté listo...
        controllerFuture.addListener({
            // ...lo conectamos a nuestra vista (PlayerView)
            // Esto hace que los botones y la barra de progreso funcionen solos.
            playerView.player = controllerFuture.get()
        }, MoreExecutors.directExecutor())
    }
}