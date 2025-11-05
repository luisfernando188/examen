package com.example.examen
// SongAdapter.kt
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// --- CORRECCIÓN 1: Añadir 'onItemClick' al constructor ---
// El adaptador ahora recibe una lista de canciones Y una función de clic
class SongAdapter(
    private val songList: List<Song>,
    private val onItemClick: (Int) -> Unit // Esta línea es la que faltaba
) :
    RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

    // 1. "ViewHolder": Una clase que almacena las vistas (ImageView, TextView) de una sola fila.
    // Esto evita tener que buscarlas (findViewById) cada vez, lo cual es muy eficiente.
    class SongViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon: ImageView = itemView.findViewById(R.id.ivIcon)
        val title: TextView = itemView.findViewById(R.id.tvTitle)
        val duration: TextView = itemView.findViewById(R.id.tvDuration)
    }

    // 2. "onCreateViewHolder": Se llama cuando el RecyclerView necesita crear una nueva fila.
    // Aquí "inflamos" (creamos) el layout XML de la fila.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_song, parent, false)
        return SongViewHolder(view)
    }

    // 3. "onBindViewHolder": Se llama para *conectar* los datos de una canción específica
    // con una fila (ViewHolder) en particular.
    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        val song = songList[position] // Obtenemos la canción en esta posición

        // Asignamos los datos a las vistas
        holder.icon.setImageResource(song.iconResId)
        holder.title.text = song.title
        holder.duration.text = song.duration

        // --- CORRECCIÓN 2 (EL CÓDIGO QUE TE FALTABA) ---
        // Le dice a la fila (itemView) que ejecute la función 'onItemClick'
        // cuando el usuario la toque, pasando la posición (position)
        holder.itemView.setOnClickListener {
            onItemClick(position)
        }
        // --- FIN DE LA CORRECCIÓN 2 ---
    } // <-- ¡Esta llave de cierre es crucial!

    // 4. "getItemCount": Simplemente le dice al RecyclerView cuántos items hay en total.
    // Esta función también es obligatoria
    override fun getItemCount(): Int {
        return songList.size
    }
}