package com.example.examen

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.media3.common.MediaItem // Solo este import es necesario

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var songAdapter: SongAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val songs = createSampleSongs()

        // Carga la lista de canciones en el servicio
        prepareAndStartService(songs)

        recyclerView = findViewById(R.id.recyclerViewSongs)

        // Lógica de clic
        songAdapter = SongAdapter(songs) { position ->
            startService(Intent(this, PlaybackService::class.java))
            val intent = Intent(this, PlayerActivity::class.java)
            intent.putExtra("SONG_POSITION", position)
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = songAdapter
    }

    // --- FUNCIÓN REVERTIDA (simple) ---
    private fun prepareAndStartService(songs: List<Song>) {
        // 1. Convertir 'Song' a 'MediaItem' (versión simple)
        val mediaItems = songs.map { song ->
            MediaItem.fromUri(Uri.parse(song.mediaUri))
        }

        // 2. Poner esta lista en la variable estática del servicio
        PlaybackService.mediaItems.clear()
        PlaybackService.mediaItems.addAll(mediaItems)

        // 3. Iniciar el servicio
        val serviceIntent = Intent(this, PlaybackService::class.java)
        startService(serviceIntent)
    }

    // --- FUNCIÓN 'createSampleSongs' (Corregida) ---
    private fun createSampleSongs(): List<Song> {
        val sampleList = mutableListOf<Song>()
        val localUri = "android.resource://$packageName/${R.raw.audio1}"

        sampleList.add(Song(
            title = "Canción Local 1",
            duration = "3:30",
            iconResId = R.mipmap.ic_launcher, // Nombre correcto
            mediaUri = localUri
        ))
        sampleList.add(Song(
            title = "Canción de Internet",
            duration = "4:15",
            iconResId = R.mipmap.ic_launcher, // Nombre correcto
            mediaUri = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"
        ))
        sampleList.add(Song(
            title = "Otra Canción",
            duration = "2:55",
            iconResId = R.mipmap.ic_launcher, // Nombre correcto
            mediaUri = localUri
        ))
        return sampleList
    }
}